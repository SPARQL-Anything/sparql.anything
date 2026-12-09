package io.github.sparqlanything.cli;

import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * #712 - default value of fx.onerror is warn: the variable is left unbound, the query
 * is not aborted, and a warning is logged.
 */
public class Issue712Test {

	private static final String ENTITY = "http://sparql.xyz/facade-x/ns/entity";

	private static final String ASK_BOUND =
		"PREFIX fx: <http://sparql.xyz/facade-x/ns/>\n"
			+ "ASK { SERVICE <x-sparql-anything:media-type=text/plain,content=abc> {"
			+ " ?s ?p ?o . BIND(fx:entity(\"some space\") AS ?r) FILTER(BOUND(?r)) } }";

	/** Default: no exception (not fail), ?r unbound (not lenient). */
	@Test
	public void defaultLeavesUnbound() throws Exception {
		String out = SPARQLAnything.callMain(new String[]{"-q", ASK_BOUND, "-f", "JSON"});
		Assert.assertTrue(out, out.replaceAll("\\s", "").contains("\"boolean\":false"));
	}

	/** Control: lenient given with -c builds <some space>. Also checks that -c reaches the functions. */
	@Test
	public void lenientViaCommandLineBinds() throws Exception {
		String out = SPARQLAnything.callMain(new String[]{"-q", ASK_BOUND, "-f", "JSON", "-c", "fx.onerror=lenient"});
		Assert.assertTrue(out, out.replaceAll("\\s", "").contains("\"boolean\":true"));
	}

	/**
	 * Default: a warning naming the function is logged. Run in a fresh JVM, since slf4j-simple
	 * binds System.err once per JVM and capturing it in-process is unreliable.
	 */
	@Test
	public void defaultLogsWarning() throws Exception {
		java.nio.file.Path q = java.nio.file.Files.createTempFile("issue712", ".sparql");
		try {
			java.nio.file.Files.writeString(q, ASK_BOUND);
			List<String> cmd = new ArrayList<>(Arrays.asList(
				System.getProperty("java.home") + File.separator + "bin" + File.separator + "java",
				"-cp", System.getProperty("java.class.path"),
				SPARQLAnything.class.getName(),
				"-q", q.toString(), "-f", "JSON"));
			Process p = new ProcessBuilder(cmd).redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
			String err = new String(p.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
			Assert.assertTrue("timeout", p.waitFor(60, TimeUnit.SECONDS));
			Assert.assertEquals(err, 0, p.exitValue());
			Assert.assertTrue(err, err.contains("<" + ENTITY + "> failed"));
		} finally {
			java.nio.file.Files.deleteIfExists(q);
		}
	}
}
