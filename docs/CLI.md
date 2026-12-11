# Command Line Interface

## Download

Download the latest `sparql-anything-<version>.jar` from the [releases page](https://github.com/SPARQL-Anything/sparql.anything/releases). It requires Java 21 or later.

## Usage

```bash
java -jar sparql-anything-<version>.jar -q <query> [-f <output format>] [-v <filepath | name=value> ...] [-c <option=value>] [-l <path>] [-o <filepath>]
```

Run `java -jar sparql-anything-<version>.jar -h` to print the list of options.

### -h,--help
Prints the usage and the list of options, and exits with status `0`. No query is executed, and `-q` is not required.

### -q,--query <query>                    
The path to the file storing the query to execute or the query itself. A value that is neither a URL nor an existing file, and contains no whitespace and no `{`, is reported as a missing query file.

### -o,--output <file>
OPTIONAL - The path to the output file. [Default: STDOUT]

When the query is executed for more than one set of bindings (`-v`), one file is written per binding set, numbered in iteration order: `out.ttl` becomes `out-1.ttl`, `out-2.ttl`, … With a single binding set, the file name is used as given. To name files after the bound values, use `-p` instead.

### -a,--append
OPTIONAL - Should output to file be appended?

With multiple binding sets (`-v`), each numbered output file is appended to separately (see `-o`). Whether `-a` should instead collect all iterations into a single file is under discussion in [#676](https://github.com/SPARQL-Anything/sparql.anything/issues/676).

> [!WARNING]
> This option does not ensure that the whole file is valid -- that is up to the user to set up the conditions (such as using NQ serialization and not using blank nodes)

### -e,--explain                          
OPTIONAL - Explain query execution

### -l,--load <load>                      
OPTIONAL - The path to one RDF file or a folder including a set of files to be loaded. When present, the data is loaded in memory and the query executed against it. The RDF syntax is chosen from the file extension (e.g. `.ttl`, `.nt`, `.rdf`, `.jsonld`); `.json` files are loaded as JSON-LD.

> [!NOTE]  
> This is useful to combine existing RDF with newly incoming data to be converted, and build small workflows with subsequent queries. See examples in [IMMA # step-3-generate-the-list-of-artworks](https://github.com/SPARQL-Anything/showcase-imma#step-3-generate-the-list-of-artworks)

Each file (or URL) is loaded in a named graph named after its URI, and the default graph is the union of all the loaded graphs.

### -f,--format <string>                  
OPTIONAL -  Format of the output file, case-insensitive (`-f ttl` and `-f TURTLE` are the same).
Supported values: see below. [Default: guessed from the extension of the `-o` file, otherwise CSV or TTL]

| Query type               | Default |                                                                              Supported |
|:-------------------------|:-------:|---------------------------------------------------------------------------------------:|
| SELECT / ASK             |   CSV   |                                                                   JSON, XML, TEXT, CSV |
| CONSTRUCT / DESCRIBE     |   TTL   | JSON, JSONLD, JSONLD11, XML, TTL / TURTLE, NT / NTRIPLES, NQ / NQUADS, TRIG, TRIX, CSV |

For CONSTRUCT and DESCRIBE, `JSON` and `JSONLD` both produce JSON-LD (not RDF/JSON); `JSONLD11` produces JSON-LD 1.1. For SELECT and ASK, `JSON` produces SPARQL JSON results.

If the format given with `-f` is unknown or not supported for the query type, the query is not executed: the supported formats are printed on STDERR and the exit status is `2`. A format guessed from the `-o` extension that does not fit the query type (e.g. a SELECT with `-o out.ttl`) is ignored, and the default is used.

> [!NOTE]
> For CONSTRUCT, the line-based formats (NT, NQ, TTL, TriG) can be written incrementally with [`-st,--stream`](#-st--stream), keeping memory near-constant for large bulk conversions. The trade-off is that duplicate triples are no longer removed.

### -s,--strategy <strategy>              
OPTIONAL - Strategy for query evaluation. Possible values: '1' - triple filtering (default), '0' - triplify all data. The system fallbacks to '0' when the strategy is not implemented yet for the given resource type.

### -p,--output-pattern <outputPattern>
OPTIONAL - Output filename pattern, e.g. `my-file-?friendName.json`. Variables start with `?` (or `$`) and refer to the input bindings (`-v`), named without the `_` prefix and type suffix. A variable must be followed by a character that is not a letter, digit or `_` (e.g. the extension). The bound value is used as is, so values containing `/` produce subfolders. This option can only be used in combination with `-v` and is ignored otherwise. It overrides `-o`.

### -v,--values <values>

OPTIONAL - Values passed as input parameter to a query template. When present, the query is pre-processed by substituting variable names with the values provided. Variable names must start with `_` and follow the Basil convention, [see README for details](README.md#query-templates-and-variable-bindings-cli-only). You can pass IRIs if the var has suffix `_iri` (e.g. `?_my_iri` or `$_my_iri`) , and you can use relative IRIs if the query specifies `BASE`.
The argument can be used in two ways:

- (1) Provide a single SPARQL ResultSet file (in [CSV, TSV](https://www.w3.org/TR/2013/REC-sparql11-results-csv-tsv-20130321), [JSON](https://www.w3.org/TR/2013/REC-sparql11-results-json-20130321) or [XML](https://www.w3.org/TR/2013/REC-rdf-sparql-XMLres-20130321) format. In this case, the query is executed for each set of bindings in the input result set. Only 1 file is allowed. The format is chosen from the extension (`.csv`, `.tsv`, `.json` or `.srj`, `.xml` or `.srx`), or detected from the content for other extensions. The output of `-f JSON` or `-f XML` can be used directly.
- (2) Named variable bindings: the argument value must follow the syntax: `var_name=var_value`. The argument can be passed multiple times and the query repeated for each set of values. 

See also [parametrised queries](PARAMETRISED_QUERIES.md)

> [!WARNING] 
> The var name given on the command-line must not include the prefix and suffix. Eg to pass the IRI mentioned as example above, use `-v my=https://example.org/`

Numeric ranges can be given inline: `-v n=1...10` binds `n` to 1, 2, …, 10. Repeated values are counted once.

> [!NOTE]
> With inline values, the order of iterations is not the order given on the command line. With a result-set file, rows are processed in file order. To link outputs to values, use `-p`.

### -c,--configuration <option=value>     
OPTIONAL - Configuration to be passed to the SPARQL Anything engine (this is equivalent to define them in the SERVICE IRI). The argument can be passed multiple times (one for each option to be
set). Options passed in this way can be overwritten in the SERVICE IRI or in the Basic Graph Pattern.

### -j,--load-jar <filepath>
OPTIONAL - Path to a JAR file to load at startup, e.g. one providing additional triplifiers or functions. The argument can be passed multiple times (one for each JAR file).

### -b,--base <IRI>
OPTIONAL - Base IRI written in the RDF output (TTL, TriG, RDF/XML). It overrides the `BASE` declared in the query.

### --no-write-base
OPTIONAL - Do not write the query's `BASE` in the RDF output.

### -nc,--no-clobber
OPTIONAL - Do not execute if the specified output file already exists.

### -st,--stream
OPTIONAL - Streams the result triple-by-triple for the line-based formats (NT, NQ, TTL, TriG) instead of building the whole result graph in memory, giving near-constant memory for bulk conversions at the cost of the de-duplication guarantee. 
Keeps duplicate triples in CONSTRUCT output.

> [!NOTE]
> Only affects CONSTRUCT (and DESCRIBE over loaded data); other formats (RDF/XML, JSON-LD, TRIX, CSV) require the whole graph and are unaffected. See [#635](https://github.com/SPARQL-Anything/sparql.anything/issues/635).

### --profile [<filepath>]
OPTIONAL - Records the time of the main execution phases and writes them to `<filepath>` (default: `profile.tsv` in the working directory; an existing file is overwritten).

The output is a tab-separated file, with no header, one event per line, ordered by time:

| Column | Content |
|--------|---------|
| 1 | Event name |
| 2 | Timestamp (milliseconds since Unix epoch) |
| 3 | Milliseconds since `LOAD_MAIN_CLASS` |

Events:

| Event | When |
|-------|------|
| `LOAD_MAIN_CLASS` | The CLI class is loaded (reference point for column 3) |
| `PROCESS_STARTS` / `PROCESS_ENDS` | Start and end of the process |
| `BEFORE_INIT` / `AFTER_INIT` | Initialisation of the SPARQL Anything engine |
| `BEFORE_LOAD` / `AFTER_LOAD` | Loading of RDF data with `-l` (only when `-l` is used) |
| `BEFORE_QUERY_EXECUTION` / `AFTER_QUERY_EXECUTION` | Execution of the query and serialisation of the results |
| `BEFORE_TRIPLIFICATION` / `AFTER_TRIPLIFICATION` | Triplification of a source (not recorded when the result comes from the cache, or when `slice=true`) |

Example:

```bash
java -jar sparql-anything-<version>.jar -q query.sparql -o out.ttl --profile run1.tsv
```

```
LOAD_MAIN_CLASS          1759830000000  0
PROCESS_STARTS           1759830000012  12
BEFORE_INIT              1759830000140  140
AFTER_INIT               1759830000610  610
BEFORE_QUERY_EXECUTION   1759830000615  615
BEFORE_TRIPLIFICATION    1759830000702  702
AFTER_TRIPLIFICATION     1759830003950  3950
AFTER_QUERY_EXECUTION    1759830004420  4420
PROCESS_ENDS             1759830004425  4425
```

> [!NOTE]
> Each event is recorded once: if it happens more than once (e.g. several `SERVICE` clauses, or a query executed for each set of `-v` values), only the last occurrence is kept.

## Exit status

| Status | Meaning |
|--------|---------|
| `0` | Success (also when `-nc` skips an existing output file, and with `-h`) |
| `1` | Error: SPARQL syntax error, missing query or input file, or an error during execution (including a failed slice, unless the SERVICE is `SILENT`) |
| `2` | Invalid command line: unknown option or missing option argument (the usage is printed), or an output format given with `-f` that is not supported for the query type (the supported formats are printed) |
