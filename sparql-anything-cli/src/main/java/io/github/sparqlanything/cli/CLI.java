/*
 * Copyright (c) 2026 SPARQL Anything Contributors @ http://github.com/sparql-anything
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */



package io.github.sparqlanything.cli;

import org.apache.commons.cli.*;
import org.apache.commons.io.IOUtils;
import org.apache.jena.query.Query;
import org.apache.jena.riot.Lang;
import org.apache.jena.util.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.List;
import java.util.Locale;

public class CLI {
	private static final Logger logger = LoggerFactory.getLogger(CLI.class);
	public static final String QUERY = "q";
	public static final String QUERY_LONG = "query";

	public static final String CONFIGURATION = "c";
	public static final String CONFIGURATION_LONG = "configuration";

	public static final String OUTPUT = "o";
	public static final String OUTPUT_LONG = "output";

	public static final String OUTPUT_APPEND = "a";
	public static final String OUTPUT_APPEND_LONG = "append";

	public static final String FORMAT = "f";
	public static final String FORMAT_LONG = "format";

	public static final String HELP = "h";
	public static final String HELP_LONG = "help";

	public static final String LOAD = "l";
	public static final String LOAD_LONG = "load";

	public static final String STRATEGY = "s";
	public static final String STRATEGY_LONG = "strategy";

	public static final String OUTPUT_PATTERN = "p";
	public static final String OUTPUT_PATTERN_LONG = "output-pattern";

	public static final String VALUES = "v";
	public static final String VALUES_LONG = "values";

	public static final String EXPLAIN = "e";
	public static final String EXPLAIN_LONG = "explain";

	public static final String LOAD_JAR = "j";
	public static final String LOAD_JAR_LONG = "load-jar";

	public static final String NO_CLOBBER = "nc";
	public static final String NO_CLOBBER_LONG = "no-clobber";

	public static final String STREAM = "st";
	public static final String STREAM_LONG = "stream";

	public static final String PROFILE = "profile";

	public static final String BASE = "b";
	public static final String BASE_LONG = "base";
	public static final String NO_WRITE_BASE_LONG = "no-write-base";

	private Options options;
	private CommandLine commandLine = null;

	public CLI() {
		init();
	}

	public void parse(String[] args) throws ParseException {
		CommandLineParser cmdLineParser = new DefaultParser();
		this.commandLine = cmdLineParser.parse(options, args);
	}


	public String getQuery() throws IOException {
		String queryArgument = commandLine.getOptionValue(CLI.QUERY);
		logger.trace("Parsing query argument {}", queryArgument);
		try {
			logger.trace("Trying interpreting as a URL...");
			return IOUtils.toString(new URL(queryArgument).toURI(), Charset.defaultCharset());
		} catch (MalformedURLException | URISyntaxException e) {
			logger.trace("Trying interpreting as a file path...");
			if (new File(queryArgument).exists())
				return IOUtils.toString(new File(queryArgument).toURI(), Charset.defaultCharset());
		}
		// Every inline query contains whitespace or a group pattern: a bare token is a file name
		if (!queryArgument.contains("{") && queryArgument.chars().noneMatch(Character::isWhitespace)) {
			throw new FileNotFoundException("Query file not found: " + queryArgument);
		}
		logger.trace("Trying interpreting as a inline query...");
		return queryArgument;
	}

	void init() {
		this.options = new Options();

		options.addOption(Option.builder(QUERY).argName("query or URL or filepath").hasArg().required(true)
			.desc("The path or the URL to the file storing the query to execute or the query itself.").longOpt(QUERY_LONG)
			.build());

		options.addOption(Option.builder(OUTPUT).argName("filepath").hasArg()
			.desc("OPTIONAL - The path to the output file. With multiple binding sets (-v), files are numbered (file-1.ext, file-2.ext, ...). [Default: STDOUT]").longOpt(OUTPUT_LONG).build());

		options.addOption(Option.builder(OUTPUT_APPEND).hasArg(false)
			.desc("OPTIONAL - Should output to file be appended? WARNING: this option does not ensure that the whole file is valid -- that is up to the user to set up the conditions (such as using NQ serialization and not using blank nodes)").longOpt(OUTPUT_APPEND_LONG).build());

		options.addOption(Option.builder(EXPLAIN).argName("explain").hasArg(false)
			.desc("OPTIONAL - Explain query execution").longOpt(EXPLAIN_LONG).build());

		options.addOption(Option.builder(LOAD).argName("URL or filepath").hasArg().desc(
				"OPTIONAL - The path or the URL to one RDF file or a filepath to a folder including a set of files to be loaded. When present, the data is loaded in memory and the query executed against it.")
			.longOpt(LOAD_LONG).build());

		options.addOption(Option.builder(FORMAT).argName("string").hasArg().desc(
				"OPTIONAL - Format of the output, case-insensitive. SELECT and ASK: JSON, XML, CSV, TEXT. CONSTRUCT and DESCRIBE: JSON (JSON-LD), JSONLD, JSONLD11, XML (RDF/XML), TTL or TURTLE, NT or NTRIPLES, NQ or NQUADS, TRIG, TRIX, CSV. [Default: guessed from the extension of the output file, otherwise CSV (SELECT and ASK) or TTL (CONSTRUCT and DESCRIBE)]")
			.longOpt(FORMAT_LONG).build());

		options.addOption(Option.builder(STRATEGY).argName("strategy").hasArg().optionalArg(true).desc(
				"OPTIONAL - Strategy for query evaluation. Possible values: '1' - triple filtering (default), '0' - triplify all data. The system fallbacks to '0' when the strategy is not implemented yet for the given resource type.")
			.longOpt(STRATEGY_LONG).build());

		options.addOption(Option.builder(OUTPUT_PATTERN).argName("outputPattern").hasArg().desc(
				"OPTIONAL - Output filename pattern, e.g. 'my-file-?friendName.json'. Variables start with '?' and refer to the bindings given with -v (a result set file or var_name=var_value), named without the '_' prefix. This option is ignored without -v and overrides 'output'.")
			.longOpt(OUTPUT_PATTERN_LONG).build());

		options.addOption(Option.builder(VALUES).argName("values").hasArg(true).optionalArg(true).desc(
				"OPTIONAL - Values passed as input parameter to a query template. When present, the query is pre-processed by substituting variable names with the values provided. The argument can be used in two ways. (1) Providing a single SPARQL ResultSet file. In this case, the query is executed for each set of bindings in the input result set. Only 1 file is allowed. (2) Named variable bindings: the argument value must follow the syntax: var_name=var_value. The argument can be passed multiple times and the query repeated for each set of values. Query parameters are variables starting with '?_' (e.g. -v file=data.json binds ?_file, not ?file): see the README for the full convention.")
			.longOpt(VALUES_LONG).build());

		options.addOption(Option.builder(CONFIGURATION).argName("option=value").hasArg(true).optionalArg(true).desc(
				"OPTIONAL - Configuration to be passed to the SPARQL Anything engine (this is equivalent to define them in the SERVICE IRI). The argument can be passed multiple times (one for each option to be set).")
			.longOpt(CONFIGURATION_LONG).build());

		options.addOption(Option.builder(LOAD_JAR).argName("filepath").hasArg(true).optionalArg(true).desc(
				"OPTIONAL - Filepath to an executable JAR to be dynamically loaded. The argument can be passed multiple times (one for each JAR file to be loaded).")
			.longOpt(LOAD_JAR_LONG).build());

		options.addOption(Option.builder(NO_CLOBBER).argName("no clobber").hasArg(false).optionalArg(true).desc(
				"OPTIONAL - Do not execute if the specified output file already exists.")
			.longOpt(NO_CLOBBER_LONG).build());

		options.addOption(Option.builder(STREAM).hasArg(false).desc(
				"OPTIONAL - Allow duplicate triples in CONSTRUCT output. Streams the result triple-by-triple for line-based formats (NT, NQ, TTL, TriG) instead of building the whole result Model in memory, giving near-constant memory for bulk conversions at the cost of the de-duplication guarantee. Only affects CONSTRUCT queries with -f NT or NQ; ignored otherwise.")
			.longOpt(STREAM_LONG).build());

		options.addOption(Option.builder(BASE).argName("IRI").hasArg().desc(
				"OPTIONAL - Base IRI to write in RDF output (TTL, TriG, RDF/XML). Overrides BASE declared in the query.")
			.longOpt(BASE_LONG).build());

		options.addOption(Option.builder().longOpt(NO_WRITE_BASE_LONG).hasArg(false).desc(
			"OPTIONAL - Do not write the query's BASE in RDF output.").build());

		options.addOption(Option.builder().argName("filepath").hasArg(true).optionalArg(true).desc(
				"OPTIONAL - It runs the execution through a profiler. It saves the results to [filepath] (by default profile.tsv) in TSV format. The traced event is reported in the first column. The second column contains the timestamp in milliseconds from Unix epoch. The third column contains the amount of milliseconds from the first event (LOAD_MAIN_CLASS). Warning: This may increase execution time.")
			.longOpt(PROFILE).build());

		options.addOption(Option.builder(HELP).argName("display command line help").required(false)
			.desc("When present, display command line help (any other option is ignored).").longOpt(HELP_LONG)
			.build());

	}

	public void printHelp() {
		HelpFormatter formatter = new HelpFormatter();
		formatter.setOptionComparator(null); // XXX See issue #286
		String version = SPARQLAnything.class.getPackage().getImplementationVersion();
		if (version == null)
			version = "<version>";
		formatter.printHelp(
			"java -jar sparql.anything-" + version + "  -q query [-f <output format>] [-v <filepath | name=value> ... ] [-c option=value] [-l filepath] [-o filepath] [-j filepath]",
			options);
	}

	public Integer getStrategy() {
		return (commandLine.hasOption(CLI.STRATEGY) ? Integer.valueOf(commandLine.getOptionValue(CLI.STRATEGY))
			: null);
	}

	public String getLoad() {
		return commandLine.getOptionValue(CLI.LOAD);
	}

//	public String getInputFile() {
//		return commandLine.getOptionValue(CLI.INPUT);
//	}

	public String getBase(Query q) {
		if (commandLine.hasOption(NO_WRITE_BASE_LONG)) return null;
		if (commandLine.hasOption(BASE)) return commandLine.getOptionValue(BASE);
		// only if BASE was declared; otherwise Jena defaults to the CWD file: IRI
		return q.explicitlySetBaseURI() ? q.getBaseURI() : null;
	}

	public String getOutputFile() {
		return commandLine.getOptionValue(CLI.OUTPUT);
	}

	public boolean getOutputAppend() {
		return commandLine.hasOption(CLI.OUTPUT_APPEND);
	}

	public boolean getOutputNoClobber() {
		return commandLine.hasOption(CLI.NO_CLOBBER);
	}

	public String getProfile() {
		if (commandLine.hasOption(CLI.PROFILE)) {
			return commandLine.getOptionValue(CLI.PROFILE) == null ? "" : commandLine.getOptionValue(CLI.PROFILE);
		}
		return null;
	}

	public String getOutputPattern() {
		return commandLine.getOptionValue(CLI.OUTPUT_PATTERN);
	}

	public String[] getValues() {
		return commandLine.getOptionValues(CLI.VALUES);
	}

	public boolean getStream(){
		return commandLine.hasOption(CLI.STREAM);
	}

	public boolean getHelp(){
		return commandLine.hasOption(CLI.HELP);
	}

	public String[] getConfigurations() {
		return commandLine.getOptionValues(CLI.CONFIGURATION);
	}

	public String[] getLoadJar() {
		return commandLine.getOptionValues(CLI.LOAD_JAR);
	}

	public static String guessLang(String name) {
		String suffix = FileUtils.getFilenameExt(name).toLowerCase(Locale.ROOT);
		switch (suffix) {
			case "n3":
				return Lang.N3.getName();
			case "nq":
				return Lang.NQ.getName();
			case "json":
				return "JSON";
			case "csv":
				return "CSV";
			case "txt":
				return "TEXT";
			case "xml":
				return "xml";
			case "nt":
				return Lang.NTRIPLES.getName();
			case "ttl":
				return Lang.TTL.getName();
			case "rdf":
				return Lang.RDFXML.getName();
			default:
				return suffix.equals("owl") ? Lang.RDFXML.getName() : null;
		}
	}
	/**
	 * Maps an output format name (from -f, case-insensitive, or guessed from the -o extension) to
	 * the canonical name used by SPARQLAnything.executeQuery: JSON, XML, CSV, TEXT, TTL, NT, NQ,
	 * TRIG, TRIX, JSONLD, JSONLD11. Unknown names are returned upper-cased, so the error message
	 * shows what the user typed.
	 */
	public static String normaliseFormat(String format) {
		if (format == null) {
			return null;
		}
		String f = format.trim().toUpperCase(Locale.ROOT);
		switch (f) {
			case "TTL":
			case "TURTLE":
			case "N3": // N3 output is written as Turtle
				return "TTL";
			case "NT":
			case "NTRIPLES":
			case "N-TRIPLES":
				return "NT";
			case "NQ":
			case "NQUADS":
			case "N-QUADS":
				return "NQ";
			case "XML":
			case "RDF/XML":
			case "RDFXML":
				return "XML";
			case "JSONLD":
			case "JSON-LD":
				return "JSONLD";
			case "JSONLD11":
			case "JSON-LD-11":
			case "JSON-LD11":
				return "JSONLD11";
			default:
				return f;
		}
	}

	public String getFormat(Query q) {
		return normaliseFormat(getFormatName(q));
	}

	/** #655 Canonical output formats supported for SELECT and ASK queries. */
	public static final List<String> RESULT_SET_FORMATS = List.of("JSON", "XML", "CSV", "TEXT");
	/** #655 Canonical output formats supported for CONSTRUCT and DESCRIBE queries. */
	public static final List<String> RDF_FORMATS = List.of("JSON", "JSONLD", "JSONLD11", "XML", "TTL", "NT", "NQ", "TRIG", "TRIX", "CSV");

	/** #655 The canonical output formats supported for the type of the query. */
	public static List<String> supportedFormats(Query q) {
		return (q.isSelectType() || q.isAskType()) ? RESULT_SET_FORMATS : RDF_FORMATS;
	}

	/**
	 * #655 Checks, before the query is executed, that the output format given with -f is supported
	 * for the type of the query. A format guessed from the -o extension is not checked: if it does
	 * not fit the query type, the default for the query type is used (see getFormatName).
	 *
	 * @throws UnsupportedFormatException naming the format and listing the supported ones
	 */
	public void checkFormat(Query q) throws UnsupportedFormatException {
		if (!commandLine.hasOption(CLI.FORMAT)) {
			return;
		}
		String format = getFormat(q);
		List<String> supported = supportedFormats(q);
		if (!supported.contains(format)) {
			String type = (q.isSelectType() || q.isAskType()) ? "SELECT and ASK" : "CONSTRUCT and DESCRIBE";
			throw new UnsupportedFormatException("Unsupported output format '" + getFormatName(q) + "' (-f) for "
				+ type + " queries. Supported formats: " + String.join(", ", supported)
				+ (supported == RDF_FORMATS ? " (aliases: TURTLE, NTRIPLES, NQUADS, RDF/XML, JSON-LD)" : ""));
		}
	}

	private String getFormatName(Query q) {
		if (commandLine.hasOption(CLI.FORMAT)) {
			return commandLine.getOptionValue(CLI.FORMAT);
		}
		String format = null;

		// Set default format for query type and STDOUT or FILE
		if (commandLine.getOptionValue(CLI.OUTPUT) != null) {
			// Guess the format from the extension
			format = guessLang(commandLine.getOptionValue(CLI.OUTPUT));
			// #655 A guessed format that does not fit the query type (e.g. SELECT with -o out.ttl)
			// falls back to the default for the query type
			if (format != null && !supportedFormats(q).contains(normaliseFormat(format))) {
				format = null;
			}
		}

		if (format == null) {
			if (q.isAskType() || q.isSelectType()) {
				return Lang.CSV.getName();
			} else if (q.isConstructType() || q.isDescribeType()) {
				return Lang.TTL.getName();
			} else if (q.isDescribeType() || q.isConstructType()) {
				return Lang.TTL.getName();
			}
		}
		return format;
	}

	public boolean isExplain() {
		return commandLine.hasOption(CLI.EXPLAIN);
	}
}
