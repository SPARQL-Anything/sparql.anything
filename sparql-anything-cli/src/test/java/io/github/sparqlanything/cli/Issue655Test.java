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

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * #655 -f fails (exit status 2) if the format is unknown or not supported for the query type,
 * listing the supported formats on STDERR, before the query is executed. A format guessed from
 * the -o extension that does not fit the query type falls back to the default.
 */
public class Issue655Test {

	private static final String CONSTRUCT =
		"CONSTRUCT { ?s ?p ?o } WHERE { SERVICE <x-sparql-anything:content=abc> { ?s ?p ?o } }";
	private static final String SELECT =
		"SELECT * WHERE { SERVICE <x-sparql-anything:content=abc> { ?s ?p ?o } }";
	private static final String SELECT_TEMPLATE =
		"SELECT * WHERE { SERVICE <x-sparql-anything:content=abc> { ?s ?p ?_value } }";

	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	/** Runs in-process, returning the exit status and checking nothing is written to STDOUT. */
	private static int runNoOutput(String... args) throws Exception {
		PrintStream old = System.out;
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		System.setOut(new PrintStream(baos, true));
		int status;
		try {
			status = SPARQLAnything.run(args);
		} finally {
			System.out.flush();
			System.setOut(old);
		}
		Assert.assertEquals("", baos.toString());
		return status;
	}

	@Test
	public void unknownFormatFails() throws Exception {
		Assert.assertEquals(SPARQLAnything.EXIT_USAGE, runNoOutput("-q", CONSTRUCT, "-f", "foo"));
	}

	@Test
	public void rdfFormatForSelectFails() throws Exception {
		Assert.assertEquals(SPARQLAnything.EXIT_USAGE, runNoOutput("-q", SELECT, "-f", "ttl"));
	}

	@Test
	public void resultSetOnlyFormatForConstructFails() throws Exception {
		Assert.assertEquals(SPARQLAnything.EXIT_USAGE, runNoOutput("-q", CONSTRUCT, "-f", "text"));
	}

	/** The output file is not created. */
	@Test
	public void unknownFormatDoesNotCreateOutputFile() throws Exception {
		File out = new File(tmp.getRoot(), "out.nq");
		Assert.assertEquals(SPARQLAnything.EXIT_USAGE, runNoOutput("-q", CONSTRUCT, "-f", "foo", "-o", out.getPath()));
		Assert.assertFalse(out.exists());
	}

	/** With -o and no -f, the format is guessed from the extension. */
	@Test
	public void guessedFormat() throws Exception {
		File out = new File(tmp.getRoot(), "out.nt");
		Assert.assertEquals(0, runNoOutput("-q", CONSTRUCT, "-o", out.getPath()));
		Assert.assertTrue(Files.readString(out.toPath()).trim().endsWith(" ."));
	}

	/** A guessed format that does not fit the query type is not an error: the default (CSV) is used. */
	@Test
	public void guessedFormatNotForSelectFallsBack() throws Exception {
		File out = new File(tmp.getRoot(), "out.ttl");
		Assert.assertEquals(0, runNoOutput("-q", SELECT, "-o", out.getPath()));
		Assert.assertTrue(Files.readString(out.toPath()).startsWith("s,p,o"));
	}

	/** An explicit -f wins over the -o extension, and is checked. */
	@Test
	public void unknownFormatWithKnownExtensionFails() throws Exception {
		File out = new File(tmp.getRoot(), "out.ttl");
		Assert.assertEquals(SPARQLAnything.EXIT_USAGE, runNoOutput("-q", CONSTRUCT, "-f", "unformat", "-o", out.getPath()));
		Assert.assertFalse(out.exists());
	}

	/** With -v, the check happens once, before any iteration, and no file is created. */
	@Test
	public void unknownFormatWithValuesFails() throws Exception {
		File out = new File(tmp.getRoot(), "out.csv");
		Assert.assertEquals(SPARQLAnything.EXIT_USAGE,
			runNoOutput("-q", SELECT_TEMPLATE, "-f", "foo", "-v", "value=a", "-v", "value=b", "-o", out.getPath()));
		Assert.assertEquals(0, tmp.getRoot().list().length);
	}

	/** The format names in the issue's report, long and short, are accepted (case-insensitive). */
	@Test
	public void aliasesAccepted() throws Exception {
		for (String f : new String[]{"nq", "NQ", "nquads", "n-quads", "turtle", "ntriples", "rdf/xml", "json-ld"}) {
			String out = SPARQLAnything.callMain(new String[]{"-q", CONSTRUCT, "-f", f});
			Assert.assertFalse(f, out.isBlank());
		}
		Assert.assertFalse(SPARQLAnything.callMain(new String[]{"-q", SELECT, "-f", "Text"}).isBlank());
	}

	/**
	 * The error on STDERR names the format and lists the supported ones. Run in a fresh JVM, since
	 * slf4j-simple binds System.err once per JVM (see Issue712Test).
	 */
	@Test
	public void errorListsSupportedFormats() throws Exception {
		File q = tmp.newFile("q.sparql");
		Files.writeString(q.toPath(), CONSTRUCT);
		List<String> cmd = new ArrayList<>(Arrays.asList(
			System.getProperty("java.home") + File.separator + "bin" + File.separator + "java",
			"-cp", System.getProperty("java.class.path"),
			SPARQLAnything.class.getName(),
			"-q", q.getPath(), "-f", "foo"));
		Process p = new ProcessBuilder(cmd).start();
		String out = new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
		String err = new String(p.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
		Assert.assertTrue("timeout", p.waitFor(60, TimeUnit.SECONDS));
		Assert.assertEquals(err, SPARQLAnything.EXIT_USAGE, p.exitValue());
		Assert.assertEquals("", out);
		Assert.assertTrue(err, err.contains("'foo'"));
		Assert.assertTrue(err, err.contains("JSON, JSONLD, JSONLD11, XML, TTL, NT, NQ, TRIG, TRIX, CSV"));
	}
}
