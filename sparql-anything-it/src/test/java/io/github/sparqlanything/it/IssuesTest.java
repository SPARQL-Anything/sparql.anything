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



package io.github.sparqlanything.it;

import io.github.sparqlanything.cli.SPARQLAnything;
import io.github.sparqlanything.engine.FacadeX;
import io.github.sparqlanything.engine.functions.FXBuilderFunction;
import io.github.sparqlanything.model.HTTPHelper;
import org.apache.commons.compress.utils.Sets;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.jena.query.*;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.riot.RDFDataMgr;
import org.apache.jena.sparql.engine.main.QC;
import org.junit.Assert;
import org.junit.Assume;
import org.junit.Ignore;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.xml.bind.DatatypeConverter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.util.*;

import static org.junit.Assert.*;

public class IssuesTest {

	private static final Logger log = LoggerFactory.getLogger(IssuesTest.class);

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/280">Issue 280</a>
	 * <p>
	 */
	@Test
	public void testIssue280() throws URISyntaxException {
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue280.json")).toURI().toString();
		String TDBLocation = "target/tdbIssue280/";
		File TDBfile = new File(TDBLocation);
		if (TDBfile.exists()) {
			boolean isTDBFileDeleted = TDBfile.delete();
			log.trace("Has TDB folder been deleted? {}", isTDBFileDeleted);
		}
		boolean tdbFolderCreated = TDBfile.mkdirs();
		log.trace("Has TDB folder been deleted? {}", tdbFolderCreated);
		log.debug("TDB temp location: {}", TDBLocation);
		Query qs = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  " + "PREFIX xyz: <http://sparql.xyz/facade-x/data/> " + "SELECT * WHERE { " + "SERVICE <x-sparql-anything:location=" + location + ",ondisk=" + TDBLocation + "> { " + " ?s xyz:name ?o }  }");

//		System.out.println(location);
//		System.out.println(qs.toString(Syntax.defaultSyntax));
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);

		ResultSet rs = QueryExecutionFactory.create(qs, ds).execSelect();
//		System.out.println(ResultSetFormatter.asText(rs));
		Set<String> results = new HashSet<>();
		while (rs.hasNext()) {
			results.add(rs.next().get("o").asLiteral().getValue().toString());
		}
//		System.out.println(results);
		assertTrue(results.contains("Friends"));
		assertTrue(results.contains("Cougar Town"));


		qs = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  PREFIX xyz: <http://sparql.xyz/facade-x/data/> SELECT * WHERE { SERVICE <x-sparql-anything:> { fx:properties fx:location \"" + location + "\" ; fx:ondisk \"" + TDBLocation + "\" .  " + " ?s xyz:name ?o }  }");


		rs = QueryExecutionFactory.create(qs, ds).execSelect();
		results = new HashSet<>();
		while (rs.hasNext()) {
			results.add(rs.next().get("o").asLiteral().getValue().toString());
		}
		assertTrue(results.contains("Friends"));
		assertTrue(results.contains("Cougar Town"));
	}


	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/284">...</a>
	 * <p>
	 */
	@Test
	public void testIssue284_2() throws URISyntaxException {
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything", "Trace");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.HTTPHelper", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.TriplifierRegister", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.engine.FacadeX", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.facadeiri", "ERROR");

		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue284.json")).toURI().toString();
		String locationExpected = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue284.ttl")).toURI().toString();

//		Query qs = QueryFactory.create(
//				"PREFIX fx: <http://sparql.xyz/facade-x/ns/>  " +
//						"PREFIX xyz: <http://sparql.xyz/facade-x/data/> " +
//						"SELECT ?id WHERE { " +
//						"SERVICE <x-sparql-anything:location=" + location + "> { " +
//						" ?s xyz:students/fx:anySlot/xyz:ID ?id }  }");

//		System.out.println(location);
//		System.out.println(qs.toString(Syntax.defaultSyntax));
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);

//		ResultSet rs = QueryExecutionFactory.create(qs, ds).execSelect();
//		System.out.println(ResultSetFormatter.asText(rs));


		Query qs = QueryFactory.create("PREFIX fx:  <http://sparql.xyz/facade-x/ns/>\n" + "PREFIX xyz: <http://sparql.xyz/facade-x/data/>\n" + "base  <http://example.com/base/> \n" + "\n" + "CONSTRUCT\n" + "  {\n" + "    ?subject0 <http://example.com/id> ?0 .\n" + " }\n" + "WHERE\n" + "  {\n" + "    SERVICE <x-sparql-anything:location=" + location + ">\n" + "      {\n" + "      \t?s0   xyz:students/fx:anySlot ?iterator0 . \n" + "        ?iterator0  xyz:ID    ?0;\n" + "        bind(fx:entity(\"http://example.com/\", ?0) as ?subject0)\n" + "      }\n" + "  }");

//		System.out.println(qs.toString());

		Model m = QueryExecutionFactory.create(qs, ds).execConstruct();

		Model expected = ModelFactory.createDefaultModel();
		RDFDataMgr.read(expected, locationExpected);

		assertTrue(m.isIsomorphicWith(expected));

//		Set<String> results = new HashSet<>();
//		while (rs.hasNext()) {
//			results.add(rs.next().get("o").asLiteral().getValue().toString());
//		}
////		System.out.println(results);
//		assertTrue(results.contains("Friends"));
//		assertTrue(results.contains("Cougar Town"));
	}

	@Test
	public void testIssue356() throws URISyntaxException, IOException {
		String query = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue356.sparql")).toURI(), StandardCharsets.UTF_8);
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		ResultSet rs = QueryExecutionFactory.create(query, ds).execSelect();
		Assert.assertTrue(rs.hasNext());
	}

	@Test
	public void testIssue356CLI() throws Exception {
		String query = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue356.sparql")).toURI(), StandardCharsets.UTF_8);
		String output = SPARQLAnything.callMain(new String[]{"-q", query});
		Assert.assertTrue(output.contains("http://www.w3.org/1999/02/22-rdf-syntax-ns#type,http://sparql.xyz/facade-x/ns/Root"));
	}

	@Test
	public void issue75() throws URISyntaxException {
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("test1.csv")).toURI().toString();
		log.debug("Location {}", location);
		Query query1 = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  " + "PREFIX xyz: <http://sparql.xyz/facade-x/data/> " + "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " + "SELECT *  {      " + "SERVICE <x-sparql-anything:> { " + " fx:properties fx:csv.headers true . fx:properties fx:location \"" + location + "\" . " + " ?s rdf:_1 ?o . ?o xyz:A ?a }}");

		Query query2 = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  " + "PREFIX xyz: <http://sparql.xyz/facade-x/data/> " + "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " + "SELECT *  {      " + "SERVICE <x-sparql-anything:> { " + " fx:properties fx:location \"" + location + "\";" + " fx:csv.headers true " + "." + " ?s rdf:_1 ?o . ?o xyz:A ?a }}");

		Dataset ds = DatasetFactory.createGeneral();

//		System.out.println(query1.toString(Syntax.syntaxSPARQL_11));
//		System.out.println(query2.toString(Syntax.syntaxSPARQL_11));

		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);

		ResultSet rs1 = QueryExecutionFactory.create(query1, ds).execSelect();
//		System.out.println(ResultSetFormatter.asText(rs1));
		List<String> list1 = new ArrayList<>();
		while (rs1.hasNext()) {
			QuerySolution querySolution = rs1.next();
//			System.out.println(querySolution);
			list1.add(querySolution.getLiteral("a").getValue().toString());
		}

		ResultSet rs2 = QueryExecutionFactory.create(query2, ds).execSelect();
//		System.out.println(ResultSetFormatter.asText(rs2));
		List<String> list2 = new ArrayList<>();
		while (rs2.hasNext()) {
			QuerySolution querySolution = rs2.next();
//			System.out.println(querySolution);
			list2.add(querySolution.getLiteral("a").getValue().toString());
		}

//		System.out.println(list1);
//		System.out.println(list2);

		assertEquals(list1, list2);

	}

	@Test
	public void testIssue83() throws URISyntaxException {
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("test1.csv")).toURI().toString();
		log.debug("Location {}", location);

		Query query1 = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  " + "PREFIX xyz: <http://sparql.xyz/facade-x/data/> " + "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " + "SELECT *  { " + "SERVICE <x-sparql-anything:csv.headers=true> { " + " fx:properties fx:location ?location ; " + " fx:csv.null-string \"\"" + "." + " ?s rdf:_1 ?o . ?o xyz:A ?r  VALUES (?location) {(\"" + location + "\")} }}");

		Dataset ds = DatasetFactory.createGeneral();

//		System.out.println(query1.toString(Syntax.syntaxSPARQL_11));

		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);

		ResultSet rs1 = QueryExecutionFactory.create(query1, ds).execSelect();
		Set<String> results = new HashSet<>();
		while (rs1.hasNext()) {
			QuerySolution querySolution = rs1.next();
			results.add(querySolution.getLiteral("r").getValue().toString());
		}
		assertEquals(Sets.newHashSet("A1"), results);

		Query query2 = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  " + "PREFIX xyz: <http://sparql.xyz/facade-x/data/> " + "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " + "SELECT *  { " + "SERVICE <x-sparql-anything:csv.headers=true> { "  + " BIND (\"" + location + "\" AS ?location ) fx:properties fx:location ?location ; " + " fx:csv.null-string \"\"" + "." + " ?s rdf:_1 ?o . ?o xyz:A ?r  }}");

//		System.out.println(query2.toString(Syntax.syntaxSPARQL_11));
		ResultSet rs2 = QueryExecutionFactory.create(query2, ds).execSelect();

		results = new HashSet<>();
		while (rs2.hasNext()) {
			QuerySolution querySolution = rs2.next();
			results.add(querySolution.getLiteral("r").getValue().toString());
		}
		assertEquals(Sets.newHashSet("A1"), results);

//		System.out.println(ResultSetFormatter.asText(rs2));

	}

	// Root container cannot be an object
	// Refers to #93
	@Test
	public void testIssue93() throws URISyntaxException, IOException {
		String qs = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issue93.sparql")), StandardCharsets.UTF_8);
		qs = qs.replace("%%location%%", Objects.requireNonNull(getClass().getClassLoader().getResource("issue93.html")).toURI().toString());
		Query query = QueryFactory.create(qs);
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Dataset ds = DatasetFactory.createGeneral();
		boolean rootInObject = QueryExecutionFactory.create(query, ds).execAsk();
		Assert.assertFalse(rootInObject);
	}

	@Test
	public void testIssue114() throws URISyntaxException {
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("propertypath.json")).toURI().toString();
		Query query = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  " + "PREFIX xyz: <http://sparql.xyz/facade-x/data/> " + "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " + "SELECT DISTINCT ?slot  {      " + "SERVICE <x-sparql-anything:> { fx:properties fx:location \"" + location + "\" .   " + "?s fx:anySlot/fx:anySlot ?slot . }}");

//		query = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  "
//				+ "PREFIX xyz: <http://sparql.xyz/facade-x/data/> "
//				+ "PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> " + "SELECT DISTINCT ?slot  {      "
//				+ "SERVICE <x-sparql-anything:" + location + "> {  " + "?s fx:anySlot/fx:anySlot ?slot . }}");

		Dataset ds = DatasetFactory.createGeneral();

		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);

		ResultSet rs = QueryExecutionFactory.create(query, ds).execSelect();
//		System.out.println(ResultSetFormatter.asText(rs));
		Set<String> slots = new HashSet<>();
		while (rs.hasNext()) {
			QuerySolution querySolution = rs.next();
			if (querySolution.get("slot").isLiteral()) {
				slots.add(querySolution.get("slot").asLiteral().getValue().toString());
			}
		}

		assertEquals(Sets.newHashSet("d", "c"), slots);
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/154">...</a>
	 */
	@Test
	public void testIssue154() throws URISyntaxException, IOException {
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/e.sparql")).toURI(), StandardCharsets.UTF_8);
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/a00002-1036.xml")).toURI().toString();
		Query query = QueryFactory.create(queryStr.replace("%%LOCATION%%", location));
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		// XXX This process never ends!
		Model rs = QueryExecutionFactory.create(query, ds).execConstruct();
		assertFalse(rs.isEmpty());
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/154">...</a>
	 */
	@Test
	public void test2Issue154() throws URISyntaxException, IOException {
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue154.xml")).toURI().toString();

		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue154.sparql")).toURI(), StandardCharsets.UTF_8);

		Query query = QueryFactory.create(queryStr.replace("%%LOCATION%%", location));

		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);

		Set<Set<String>> expectedResult = new HashSet<>(Sets.newHashSet(Sets.newHashSet("Randall, Cynthia", "Lover Birds"), Sets.newHashSet("Thurman, Paula", "Splish Splash"), Sets.newHashSet("Corets, Eva", "Oberon's Legacy"), Sets.newHashSet("Corets, Eva", "The Sundered Grail"), Sets.newHashSet("Ralls, Kim", "Midnight Rain"), Sets.newHashSet("Corets, Eva", "Maeve Ascendant"), Sets.newHashSet("Gambardella, Matthew", "XML Developer's Guide")));

//		System.out.println(ResultSetFormatter.asText(QueryExecutionFactory.create(query, ds).execSelect()));

		Set<Set<String>> actualResult = new HashSet<>();
		ResultSet rs = QueryExecutionFactory.create(query, ds).execSelect();
		while (rs.hasNext()) {
			QuerySolution querySolution = rs.next();
			actualResult.add(Sets.newHashSet(querySolution.getLiteral("authorString").getValue().toString(), querySolution.getLiteral("titleString").getValue().toString()));
		}

//		System.out.println(actualResult);

		assertEquals(expectedResult, actualResult);

	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/175">...</a>
	 */
	@Test
	public void testIssue175() throws URISyntaxException, IOException {
		Assume.assumeTrue(HTTPHelper.checkHostIsReachable("https://sparql-anything.cc"));
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue175.sparql")).toURI(), StandardCharsets.UTF_8);
		String queryStr2 = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue175-2.sparql")).toURI(), StandardCharsets.UTF_8);
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
//		System.out.println(ResultSetFormatter.asText(QueryExecutionFactory.create(query, ds).execSelect()));
//		assertFalse(QueryExecutionFactory.create(query, ds).execSelect().next());
		assertFalse(QueryExecutionFactory.create(queryStr, ds).execSelect().hasNext());
		assertTrue(QueryExecutionFactory.create(queryStr2, ds).execSelect().hasNext());
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/173">...</a>
	 */
	@Test
	public void testIssue173() throws URISyntaxException, IOException {
		Assume.assumeTrue(HTTPHelper.checkHostIsReachable("https://sparql-anything.cc"));


		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue173-1.sparql")).toURI(), StandardCharsets.UTF_8);
		String queryStr2 = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue173-2.sparql")).toURI(), StandardCharsets.UTF_8);
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
//		System.out.println(ResultSetFormatter.asText(QueryExecutionFactory.create(queryStr, ds).execSelect()));
//		System.out.println(ResultSetFormatter.asText(QueryExecutionFactory.create(queryStr2, ds).execSelect()));
		assertTrue(QueryExecutionFactory.create(queryStr, ds).execSelect().hasNext());
		assertFalse(QueryExecutionFactory.create(queryStr2, ds).execSelect().hasNext());
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/194">...</a>
	 */
	@Test
	public void testIssue194() throws URISyntaxException, IOException {
		Assume.assumeTrue(HTTPHelper.checkHostIsReachable("https://raw.githubusercontent.com"));

		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue194.sparql")).toURI(), StandardCharsets.UTF_8);
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
//		System.out.println(ResultSetFormatter.asText(QueryExecutionFactory.create(queryStr, ds).execSelect()));
		assertTrue(QueryExecutionFactory.create(queryStr, ds).execSelect().hasNext());
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/255">...</a>
	 */
	@Test
	public void testIssue255() throws URISyntaxException, IOException {
		String qs = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue255.sparql")).toURI(), StandardCharsets.UTF_8);
		qs = qs.replace("%%location%%", Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue255.json")).toURI().toString());
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Model r = QueryExecutionFactory.create(qs, ds).execConstruct();
		assertEquals(4L, r.size());
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/260">...</a>
	 */
	@Test
	public void testIssue260() throws URISyntaxException, IOException {
		String qs = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue260.sparql")).toURI(), StandardCharsets.UTF_8);
		qs = qs.replace("%%location%%", Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue260.csv")).toURI().toString());
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		ResultSet rs = QueryExecutionFactory.create(qs, ds).execSelect();
		int numberOfResults = 0;
		while (rs.hasNext()) {
			numberOfResults++;
			rs.next();
		}
		assertEquals(1, numberOfResults);
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/256">...</a>
	 */
	@Test
	public void testIssue256() throws URISyntaxException, IOException {
		String qs = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue256.sparql")).toURI(), StandardCharsets.UTF_8);
		Model expected = ModelFactory.createDefaultModel();
		RDFDataMgr.read(expected, Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue256.ttl")).toURI().toString());
		qs = qs.replace("%%location%%", Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue256.json")).toURI().toString());
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Model r = QueryExecutionFactory.create(qs, ds).execConstruct();
		assertTrue(expected.isIsomorphicWith(r));
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/264">...</a>
	 */
	@Test
	public void testIssue264() throws URISyntaxException {
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue264.txt")).toURI().toString();
		Query qs = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  SELECT * WHERE { SERVICE <x-sparql-anything:location=" + location + "> {fx:properties fx:txt.regex \"(.*)\" ; fx:txt.group 1 . ?s ?p ?o FILTER(ISLITERAL(?o))} }");
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		ResultSet rs = QueryExecutionFactory.create(qs, ds).execSelect();
//		System.out.println(ResultSetFormatter.asText(rs));
		Set<String> results = new HashSet<>();
		while (rs.hasNext()) {
			results.add(rs.next().get("o").asLiteral().getValue().toString());
		}
//		System.out.println(results);
		assertTrue(results.contains("Hello world!"));
	}

	@Test
	public void testIssue241() throws Exception {
		QueryExecution qe = executeTest("issues/issue241.sparql", null, false, false, false, false);
		assertTrue(qe.execSelect().hasNext());

		QueryExecution qe1 = executeTest("issues/issue241b.sparql", null, false, false, false, false);
		assertTrue(qe1.execSelect().hasNext());
//		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue241.sparql")).toURI(), StandardCharsets.UTF_8);
//		Dataset ds = DatasetFactory.createGeneral();
//		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
//		Query q = QueryFactory.create(queryStr);
//		Op op = Algebra.compile(q);
//		System.out.println(op);
//		System.out.println(ResultSetFormatter.asText(QueryExecutionFactory.create(queryStr, ds).execSelect()));
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/280">...</a>
	 * <p>
	 */
	@Test
	public void testIssue280_2() throws URISyntaxException {
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue280.json")).toURI().toString();
		String TDBLocation = "target/dbIssue280/";
		File TDBfile = new File(TDBLocation);
		if (TDBfile.exists()) {
			boolean isTDBFileDeleted = TDBfile.delete();
			log.trace("Has TDB Folder been deleted? {}", isTDBFileDeleted);
		}
		boolean hasTDBFolderCreated = TDBfile.mkdirs();
		//log.trace("Has TDB Folder been created? {}, {}", hasTDBFolderCreated, TDBfile.exists());

		String queryString = "PREFIX fx: <http://sparql.xyz/facade-x/ns/>  PREFIX xyz: <http://sparql.xyz/facade-x/data/> SELECT * WHERE { SERVICE <x-sparql-anything:> { fx:properties fx:location \"" + location + "\" ; fx:ondisk \"" + TDBLocation + "\" .  ?s xyz:name ?o }  }";
		//log.debug("TDB temp location: {}", TDBLocation);
		//log.debug("Query string\n{}", queryString);
		Query qs = QueryFactory.create(queryString);

//		System.out.println(location);
//		System.out.println(qs.toString(Syntax.defaultSyntax));
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);

		ResultSet rs = QueryExecutionFactory.create(qs, ds).execSelect();
//		System.out.println(ResultSetFormatter.asText(rs));
		Set<String> results = new HashSet<>();
		while (rs.hasNext()) {
			results.add(rs.next().get("o").asLiteral().getValue().toString());
		}
//		System.out.println(results);
		assertTrue(results.contains("Friends"));
		assertTrue(results.contains("Cougar Town"));


		qs = QueryFactory.create("PREFIX fx: <http://sparql.xyz/facade-x/ns/>  PREFIX xyz: <http://sparql.xyz/facade-x/data/> SELECT * WHERE { SERVICE <x-sparql-anything:> { fx:properties fx:location \"" + location + "\" ; fx:ondisk \"" + TDBLocation + "\" .  " + " ?s xyz:name ?o }  }");


		rs = QueryExecutionFactory.create(qs, ds).execSelect();
		results = new HashSet<>();
		while (rs.hasNext()) {
			results.add(rs.next().get("o").asLiteral().getValue().toString());
		}
		assertTrue(results.contains("Friends"));
		assertTrue(results.contains("Cougar Town"));
	}


	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/284">...</a>
	 * <p>
	 */
	@Test
	public void testIssue284() throws URISyntaxException {
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything", "Trace");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.HTTPHelper", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.TriplifierRegister", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.engine.FacadeX", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.facadeiri", "ERROR");

		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue284.json")).toURI().toString();
		String locationExpected = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue284.ttl")).toURI().toString();

//		Query qs = QueryFactory.create(
//				"PREFIX fx: <http://sparql.xyz/facade-x/ns/>  " +
//						"PREFIX xyz: <http://sparql.xyz/facade-x/data/> " +
//						"SELECT ?id WHERE { " +
//						"SERVICE <x-sparql-anything:location=" + location + "> { " +
//						" ?s xyz:students/fx:anySlot/xyz:ID ?id }  }");

//		System.out.println(location);
//		System.out.println(qs.toString(Syntax.defaultSyntax));
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);

//		ResultSet rs = QueryExecutionFactory.create(qs, ds).execSelect();
//		System.out.println(ResultSetFormatter.asText(rs));


		Query qs = QueryFactory.create("PREFIX fx:  <http://sparql.xyz/facade-x/ns/>\n" + "PREFIX xyz: <http://sparql.xyz/facade-x/data/>\n" + "base  <http://example.com/base/> \n" + "\n" + "CONSTRUCT\n" + "  {\n" + "    ?subject0 <http://example.com/id> ?0 .\n" + " }\n" + "WHERE\n" + "  {\n" + "    SERVICE <x-sparql-anything:location=" + location + ">\n" + "      {\n" + "      \t?s0   xyz:students/fx:anySlot ?iterator0 . \n" + "        ?iterator0  xyz:ID    ?0;\n" + "        bind(fx:entity(\"http://example.com/\", ?0) as ?subject0)\n" + "      }\n" + "  }");

//		System.out.println(qs.toString());

		Model m = QueryExecutionFactory.create(qs, ds).execConstruct();

		Model expected = ModelFactory.createDefaultModel();
		RDFDataMgr.read(expected, locationExpected);

		assertTrue(m.isIsomorphicWith(expected));

//		Set<String> results = new HashSet<>();
//		while (rs.hasNext()) {
//			results.add(rs.next().get("o").asLiteral().getValue().toString());
//		}
////		System.out.println(results);
//		assertTrue(results.contains("Friends"));
//		assertTrue(results.contains("Cougar Town"));
	}


	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/291">...</a>
	 * <p>
	 */
	@Test
	public void testIssue291() {
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything", "Trace");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.HTTPHelper", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.TriplifierRegister", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.engine.FacadeX", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.facadeiri", "ERROR");
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;

		query = QueryFactory.create("PREFIX xsd: <http://www.w3.org/2001/XMLSchema#> PREFIX xyz: <http://sparql.xyz/facade-x/data/> PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> PREFIX fx: <http://sparql.xyz/facade-x/ns/> SELECT ?slot ?p (fx:backward(?p, 3) AS ?backward3) (fx:backward(?p, 1) AS ?backward1) (fx:previous(?p) AS ?previous) WHERE { SERVICE <x-sparql-anything:> { fx:properties  fx:content '[1,2,3]' ; fx:media-type 'application/json' .  ?s ?p ?slot  . FILTER(?p != rdf:type)} }");
//		m = QueryExecutionFactory.create(query, ds).execConstruct();
//		m.setNsPrefix("xyz", "http://sparql.xyz/facade-x/data/");
//		m.setNsPrefix("rdfs", RDFS.uri);
//		m.setNsPrefix("xsd", "http://www.w3.org/2001/XMLSchema#");
//		m.write(System.out, "TTL");
		Set<String> backward3 = new HashSet<>();
		Set<String> backward1 = new HashSet<>();
		Set<String> previous = new HashSet<>();

//		System.out.println(ResultSetFormatter.asText(QueryExecutionFactory.create(query, ds).execSelect()));
//		System.out.println(query.toString(Syntax.defaultSyntax));

		ResultSet rs = QueryExecutionFactory.create(query, ds).execSelect();
		while (rs.hasNext()) {
			QuerySolution qs = rs.next();
			if (qs.contains("backward3")) {
				backward3.add(qs.getResource("backward3").getURI());
			}
			if (qs.contains("backward1")) {
				backward1.add(qs.getResource("backward1").getURI());
			}
			if (qs.contains("previous")) {
				previous.add(qs.getResource("previous").getURI());
			}
		}

//		System.out.println(backward3);
//		System.out.println(backward1);
//		System.out.println(previous);
		assertEquals(Sets.newHashSet(), backward3);
		assertEquals(Sets.newHashSet("http://www.w3.org/1999/02/22-rdf-syntax-ns#_1", "http://www.w3.org/1999/02/22-rdf-syntax-ns#_2"), backward1);
		assertEquals(Sets.newHashSet("http://www.w3.org/1999/02/22-rdf-syntax-ns#_1", "http://www.w3.org/1999/02/22-rdf-syntax-ns#_2"), previous);


	}


	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/295">...</a>
	 * <p>
	 */
	@Test
	public void testIssue295() throws URISyntaxException, IOException {
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything", "Trace");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.HTTPHelper", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.TriplifierRegister", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.engine.FacadeX", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.facadeiri", "ERROR");
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		String TDBLocation = "tmp/testIssue295";
		File tmpTBDFolder = new File(TDBLocation);
		if (tmpTBDFolder.exists()) {
			FileUtils.deleteDirectory(tmpTBDFolder);
		}
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue295.sparql")).toURI(), StandardCharsets.UTF_8);
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue295.json")).toURI().toString();
		queryStr = queryStr.replace("%%%LOCATION%%%", location);
		queryStr = queryStr.replace("%%%TDB_PATH%%%", TDBLocation);

		query = QueryFactory.create(queryStr);

		QueryExecution qExec = QueryExecutionFactory.create(query, ds);
		ResultSet rs = qExec.execSelect();
		Set<String> expectedNames = Sets.newHashSet("Vincent", "Jules", "Beatrix");
		Set<String> actualNames = new HashSet<>();
		while (rs.hasNext()) {
			QuerySolution qs = rs.next();
			actualNames.add(qs.get("name").asLiteral().getValue().toString());
		}
		ds.end();
		assertEquals(expectedNames, actualNames);
		try {
			FileUtils.deleteDirectory(tmpTBDFolder);
		} catch (IOException e) {
			log.warn("Unable to delete {}, delete it once the program terminates.", tmpTBDFolder.getAbsolutePath());
		}
	}


	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/334">...</a> <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/335">...</a>
	 * <p>
	 */
	@Test
	public void testIssue334() throws URISyntaxException, IOException {
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything", "Trace");
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue334.sparql")).toURI(), StandardCharsets.UTF_8);
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue334.tar")).toURI().toString();
		queryStr = queryStr.replace("%%%LOCATION%%%", location);

		query = QueryFactory.create(queryStr);

		QueryExecution qExec = QueryExecutionFactory.create(query, ds);
		assertFalse(qExec.execConstruct().isEmpty());


//		qExec.execConstruct().write(System.out, "TTL");
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/197">...</a>
	 * <p>
	 */
	@Test
	public void testIssue197() throws URISyntaxException, IOException {
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything", "Trace");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.HTTPHelper", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.model.TriplifierRegister", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.engine.FacadeX", "ERROR");
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.facadeiri", "ERROR");
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue197.sparql")).toURI(), StandardCharsets.UTF_8);

		query = QueryFactory.create(queryStr);

		QueryExecution qExec = QueryExecutionFactory.create(query, ds);

//		System.out.println(ResultSetFormatter.asText(qExec.execSelect()));

		ResultSet rs = qExec.execSelect();
		Set<String> results = new HashSet<>();
		while (rs.hasNext()) {
			QuerySolution qs = rs.next();
//			System.out.println(qs);
			if (qs.contains("material") && qs.get("material").isLiteral()) {
				results.add(qs.get("material").asLiteral().getValue().toString());

			}
		}
		assertTrue(results.contains(" Matita colorata"));
		assertTrue(results.contains(" Grafite"));


	}


	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/351">...</a>
	 */
	@Test
	public void testIssue351() throws URISyntaxException, IOException {
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue351.sparql")).toURI(), StandardCharsets.UTF_8);
		String loc = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue351.xls")).toURI()).toUri().toString();
		queryStr = queryStr.replace("%%%LOCATION%%%", loc);

		query = QueryFactory.create(queryStr);

		QueryExecution qExec = QueryExecutionFactory.create(query, ds);

		Assert.assertTrue(qExec.execSelect().hasNext());

	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/352">...</a>
	 */
	@Test
	public void testIssue352() throws URISyntaxException, IOException {
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;

		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue352-xls.sparql")).toURI(), StandardCharsets.UTF_8);
		String loc = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue352.xls")).toURI()).toUri().toString();
		queryStr = queryStr.replace("%%%LOCATION%%%", loc);

		query = QueryFactory.create(queryStr);

		QueryExecution qExec = QueryExecutionFactory.create(query, ds);
		ResultSet rs = qExec.execSelect();

		assertTrue(rs.hasNext());
		QuerySolution qs = rs.next();
		Assert.assertEquals("fred", qs.getLiteral("fred").getString());
		Assert.assertEquals("sally", qs.getLiteral("sally").getString());


		queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue352-csv.sparql")).toURI(), StandardCharsets.UTF_8);
		loc = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue352.csv")).toURI()).toUri().toString();
		queryStr = queryStr.replace("%%%LOCATION%%%", loc);

		query = QueryFactory.create(queryStr);
		qExec = QueryExecutionFactory.create(query, ds);
		rs = qExec.execSelect();

		assertTrue(rs.hasNext());
		qs = rs.next();
		Assert.assertEquals("fred", qs.getLiteral("fred").getString());
		Assert.assertEquals("sally", qs.getLiteral("sally").getString());
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/180">...</a>
	 */
	@Test
	public void testIssue180() throws URISyntaxException, IOException {
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;

		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue180-xls.sparql")).toURI(), StandardCharsets.UTF_8);
		String loc = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue180.xls")).toURI()).toUri().toString();
		queryStr = queryStr.replace("%%%LOCATION%%%", loc);

		query = QueryFactory.create(queryStr);

		QueryExecution qExec = QueryExecutionFactory.create(query, ds);
		ResultSet rs = qExec.execSelect();

		assertFalse(rs.hasNext());

		queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue180-csv.sparql")).toURI(), StandardCharsets.UTF_8);
		loc = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue180.csv")).toURI()).toUri().toString();
		queryStr = queryStr.replace("%%%LOCATION%%%", loc);

		query = QueryFactory.create(queryStr);
		qExec = QueryExecutionFactory.create(query, ds);
		rs = qExec.execSelect();

		assertFalse(rs.hasNext());
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/386">...</a>
	 */
	@Test
	public void testIssue386() throws URISyntaxException, IOException {
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue386.sparql")).toURI(), StandardCharsets.UTF_8);
		query = QueryFactory.create(queryStr);
		QueryExecution qExec = QueryExecutionFactory.create(query, ds);
		ResultSet rs = qExec.execSelect();
		assertTrue(rs.hasNext());
		assertEquals("http://example.org/document", rs.next().get("root").asResource().getURI());
		assertFalse(rs.hasNext());
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/371">...</a>
	 */
	@Ignore
	@Test
	public void testIssue371() throws URISyntaxException, IOException {
//		System.setProperty("org.slf4j.simpleLogger.log.io.github.sparqlanything.engine.DatasetGraphCreator", "Trace");
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue371.sparql")).toURI(), StandardCharsets.UTF_8);
		String loc = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue371.xls")).toURI()).toUri().toString();
		queryStr = queryStr.replace("%%%LOCATION%%%", loc);
//		System.out.println(queryStr);
		query = QueryFactory.create(queryStr);

		QueryExecution qExec1 = QueryExecutionFactory.create(query, ds);
//		QueryExecution qExec2 = QueryExecutionFactory.create(query, ds);
		System.out.println(ResultSetFormatter.asText(qExec1.execSelect()));
		System.out.println(query.toString(Syntax.defaultSyntax));

//		Model m1 = qExec1.execConstruct();
//		m1.write(System.out, "TTL");
//		Model m2 = qExec2.execConstruct();
//		m2.write(System.out, "TTL");
//		Assert.assertFalse(m1.isIsomorphicWith(m2));

//		Assert.assertTrue(qExec.execSelect().hasNext());
	}


	@Test
	public void testIssue421() throws URISyntaxException, IOException {
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue421.sparql")).toURI(), StandardCharsets.UTF_8);
		query = QueryFactory.create(queryStr);

//		System.out.println(Algebra.compile(query));
//		System.out.println(query.toString(Syntax.defaultSyntax));

		QueryExecution qExec1 = QueryExecutionFactory.create(query, ds);
//		System.out.println(ResultSetFormatter.asText(qExec1.execSelect()));
		Set<String> result = new HashSet<>();
		ResultSet rs = qExec1.execSelect();
		while (rs.hasNext()) {
			result.add(rs.next().get("a").asLiteral().toString());
		}
		assertEquals(Sets.newHashSet("abc", "cde"), result);

	}

	@Test
	public void testIssue330() throws URISyntaxException, IOException {
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue330.sparql")).toURI(), StandardCharsets.UTF_8);
		query = QueryFactory.create(queryStr);

//		System.out.println(Algebra.compile(query));
//		System.out.println(query.toString(Syntax.defaultSyntax));

		QueryExecution qExec1 = QueryExecutionFactory.create(query, ds);
//		System.out.println(ResultSetFormatter.asText(qExec1.execSelect()));
		Set<String> result = new HashSet<>();
		ResultSet rs = qExec1.execSelect();
		while (rs.hasNext()) {
			result.add(rs.next().get("a").asLiteral().toString());
		}
		assertEquals(Sets.newHashSet("abc", "cde"), result);

//		Graph g = GraphFactory.createGraphMem();
//		g.add(NodeFactory.createBlankNode(), RDF.li(1).asNode(), NodeFactory.createLiteralString("abc;cde"));
//		Query qq = QueryFactory.create("PREFIX apf: <http://jena.apache.org/ARQ/property#> PREFIX rdf: <http://www.w3.org/1999/02/22-rdf-syntax-ns#> SELECT ?a { ?s rdf:_1 ?o . ?a apf:strSplit(?o \";\") }");
//		System.out.println(qq.toString(Syntax.syntaxSPARQL_11));
//		Op op = Algebra.compile(qq);
//		System.out.println(op);
//		OpBGP bgp = (OpBGP) Algebra.parse("(bgp\n" +
//				"    (triple ?s <http://www.w3.org/1999/02/22-rdf-syntax-ns#_1> ?o)\n" +
//				"    (triple ?a <http://jena.apache.org/ARQ/property#strSplit> ??0)\n" +
//				"    (triple ??0 <http://www.w3.org/1999/02/22-rdf-syntax-ns#first> ?o)\n" +
//				"    (triple ??0 <http://www.w3.org/1999/02/22-rdf-syntax-ns#rest> ??1)\n" +
//				"    (triple ??1 <http://www.w3.org/1999/02/22-rdf-syntax-ns#first> \";\")\n" +
//				"    (triple ??1 <http://www.w3.org/1999/02/22-rdf-syntax-ns#rest> <http://www.w3.org/1999/02/22-rdf-syntax-ns#nil>)\n" +
//				"  )");
//		System.out.println(TransformPropertyFunction.transform(bgp, ARQ.getContext()));
//		QueryIterator qi = Algebra.exec(op, g);
//		System.out.println(Utils.queryIteratorToString(qi));

	}

	@Ignore
	@Test
	public void testIssue478() throws URISyntaxException, IOException {
		executeTest("issues/issue478.sparql", "issues/issue 478.xls", false, false, false, false);
		executeTest("issues/issue478-2.sparql", "issues/issue 478.xls", false, false, false, false);
	}

	@Test
	public void testIssue482() throws URISyntaxException, IOException {
		QueryExecution qExec = executeTest("issues/issue482.sparql", "issues/issue482.xlsx", false, false, false, false);
		TimeZone.setDefault(TimeZone.getTimeZone("Europe/Rome"));
		Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
		c.setTime(new Date(1716933600000L));
		ResultSet rs = qExec.execSelect();
		assertTrue(rs.hasNext());
		assertEquals(DatatypeConverter.printDateTime(c), rs.next().get("o").asLiteral().getString());
		assertFalse(rs.hasNext());
	}

	@Test
	public void testIssue429() throws URISyntaxException, IOException {
		QueryExecution qExec = executeTest("issues/issue429.sparql", "issues/issue429.pptx", false, false, false, false);
		ResultSet rs = qExec.execSelect();
		Set<Integer> slideNumbers = new HashSet<>();
		assertTrue(rs.hasNext());
		while (rs.hasNext()) {
			QuerySolution qs = rs.next();
			slideNumbers.add(qs.get("slideNumber").asLiteral().getInt());
		}
		Assert.assertTrue(slideNumbers.contains(1));

//		TimeZone.setDefault(TimeZone.getTimeZone("Europe/Rome"));
//		Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//		c.setTime(new Date(1716933600000L));
//		ResultSet rs = qExec.execSelect();
//		assertTrue(rs.hasNext());
//		assertEquals(DatatypeConverter.printDateTime(c),rs.next().get("o").asLiteral().getString());
//		assertFalse(rs.hasNext());
	}

	@Test
	public void testIssue515() throws URISyntaxException, IOException {
		QueryExecution qExec = executeTest("issues/issue515.sparql", "issues/issue515.something", false, false, false, false);
		ResultSet rs = qExec.execSelect();
		assertTrue(rs.hasNext());
	}

	@Test
	public void testIssue554() throws URISyntaxException, IOException {
		QueryExecution qExec = executeTest("issues/issue554.sparql", "issues/test", false, false, false, false);
		ResultSet rs = qExec.execSelect();
		assertTrue(rs.hasNext());
	}

	@Test
	public void testIssue545() throws URISyntaxException, IOException {
		PrintStream old = System.out;
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		System.setOut(new PrintStream(baos));
		executeTest("issues/issue545.sparql", null, false, false, true, false);
		System.setOut(old);
		String out = baos.toString();
		assertFalse(out.contains("ERROR Log4j API could not find a logging provider."));
	}

	@Test
	public void testIssue565() throws URISyntaxException, IOException {
		String currentUserHome = System.getProperty("user.home");
		System.setProperty("user.home","issues");
		QueryExecution qExec = executeTest("issues/issue565.sparql", "issues/issue565.txt", false, false, false, false);
		ResultSet rs = qExec.execSelect();
		assertTrue(rs.hasNext());
		System.setProperty("user.home", currentUserHome);
	}


	private QueryExecution executeTest(String queryPath, String resourcePath, boolean printQueryString, boolean printFormattedQuery, boolean printResults, boolean constructResource) throws IOException, URISyntaxException {
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		Query query;
		if (constructResource)
			queryPath = "constructResource.sparql";
		String queryStr = IOUtils.toString(Objects.requireNonNull(getClass().getClassLoader().getResource(queryPath)).toURI(), StandardCharsets.UTF_8);

		if (resourcePath != null) {
			String loc = Paths.get(Objects.requireNonNull(getClass().getClassLoader().getResource(resourcePath)).toURI()).toUri().toString();
			queryStr = queryStr.replace("%%%LOCATION%%%", loc);
		}

		if (printQueryString) {
			System.out.println(queryStr);
		}
		query = QueryFactory.create(queryStr);

		if (printFormattedQuery) {
			System.out.println(query.toString(Syntax.defaultSyntax));
		}

		QueryExecution qExec1 = QueryExecutionFactory.create(query, ds);
		if (printResults) {
			if (query.isSelectType()) {
				ResultSet rs = qExec1.execSelect();
				System.out.println(ResultSetFormatter.asText(rs));
			} else {
				qExec1.execConstruct().write(System.out, "TTL");
			}
		}

		return QueryExecutionFactory.create(query, ds);

	}

	private List<String> issue710Members(String query) throws URISyntaxException {
		String location = Objects.requireNonNull(getClass().getClassLoader().getResource("issues/issue710.tar.gz")).toURI().toString();
		Dataset ds = DatasetFactory.createGeneral();
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		List<String> values = new ArrayList<>();
		try (QueryExecution qe = QueryExecutionFactory.create(QueryFactory.create(query.replace("%%%LOCATION%%%", location)), ds)) {
			qe.execSelect().forEachRemaining(qs -> values.add(qs.get("v").toString()));
		}
		return values;
	}

	@Test
	public void testIssue710TarGzByExtension() throws URISyntaxException {
		String q = "PREFIX fx: <http://sparql.xyz/facade-x/ns/> SELECT ?v WHERE { SERVICE <x-sparql-anything:location=%%%LOCATION%%%> { ?s fx:anySlot ?v } }";
		assertEquals(List.of("notice.xml"), issue710Members(q));
	}

	@Test
	public void testIssue710TarGzByMediaType() throws URISyntaxException {
		String q = "PREFIX fx: <http://sparql.xyz/facade-x/ns/> SELECT ?v WHERE { SERVICE <x-sparql-anything:> { fx:properties fx:location \"%%%LOCATION%%%\" ; fx:media-type \"application/x-tar\" . ?s fx:anySlot ?v } }";
		assertEquals(List.of("notice.xml"), issue710Members(q));
	}

	@Test
	public void testIssue710FromTarGzArchive() throws URISyntaxException {
		for (String format : new String[]{"", "fx:archive-format \"tar\" ;"}) {
			String q = "PREFIX fx: <http://sparql.xyz/facade-x/ns/> SELECT ?v WHERE { SERVICE <x-sparql-anything:> { fx:properties fx:location \"notice.xml\" ; " + format + " fx:from-archive \"%%%LOCATION%%%\" . ?s ?p ?v FILTER(isLiteral(?v)) } }";
			assertEquals(List.of("1"), issue710Members(q));
		}
	}

	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/712">Issue 712</a>
	 */
	@Test
	public void testIssue712ServiceScopedOnError() {
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		String service = "SERVICE <x-sparql-anything:media-type=text/plain,content=abc,fx.onerror=fail>";
		String prefix = "PREFIX fx: <http://sparql.xyz/facade-x/ns/>\n";

		// Inside the SERVICE: fail applies
		String inside = prefix + "SELECT ?r WHERE { " + service + " { ?s ?p ?o . BIND(fx:entity(\"some space\") AS ?r) } }";
		assertThrows(FXBuilderFunction.FXFunctionException.class, () -> {
			try (QueryExecution qe = QueryExecutionFactory.create(QueryFactory.create(inside), DatasetFactory.createGeneral())) {
				ResultSetFormatter.consume(qe.execSelect());
			}
		});

		// Outside the SERVICE: default (warn) applies, the variable is unbound
		String outside = prefix + "SELECT ?r WHERE { " + service + " { ?s ?p ?o } BIND(fx:entity(\"some space\") AS ?r) }";
		try (QueryExecution qe = QueryExecutionFactory.create(QueryFactory.create(outside), DatasetFactory.createGeneral())) {
			ResultSet rs = qe.execSelect();
			assertTrue(rs.hasNext());
			while (rs.hasNext()) assertNull(rs.next().get("r"));
		}
	}
	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/721">Issue 721</a>
	 */
	@Test
	public void testIssue721OnDiskKeepsQueryContext() throws IOException {
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		File onDisk = new File("tmp/testIssue721");
		if (onDisk.exists()) FileUtils.deleteDirectory(onDisk);
		try {
			String service = "SERVICE <x-sparql-anything:media-type=text/plain,content=abc,ondisk=tmp/testIssue721";
			String prefix = "PREFIX fx: <http://sparql.xyz/facade-x/ns/>\n";

			// The query BASE is used to resolve relative IRIs
			String base = prefix + "BASE <http://example.org/>\nSELECT DISTINCT ?r WHERE { " + service + "> { ?s ?p ?o . BIND(fx:entity(\"a/b\") AS ?r) } }";
			try (QueryExecution qe = QueryExecutionFactory.create(QueryFactory.create(base), DatasetFactory.createGeneral())) {
				ResultSet rs = qe.execSelect();
				assertTrue(rs.hasNext());
				assertEquals("http://example.org/a/b", rs.next().get("r").asResource().getURI());
			}

			// Options reach the functions
			String onError = prefix + "SELECT ?r WHERE { " + service + ",fx.onerror=fail> { ?s ?p ?o . BIND(fx:entity(\"some space\") AS ?r) } }";
			assertThrows(FXBuilderFunction.FXFunctionException.class, () -> {
				try (QueryExecution qe = QueryExecutionFactory.create(QueryFactory.create(onError), DatasetFactory.createGeneral())) {
					ResultSetFormatter.consume(qe.execSelect());
				}
			});
		} finally {
			try {
				FileUtils.deleteDirectory(onDisk);
			} catch (IOException e) {
				log.warn("Unable to delete {}", onDisk.getAbsolutePath());
			}
		}
	}
	/**
	 * See <a href="https://github.com/SPARQL-Anything/sparql.anything/issues/708">Issue 708</a>
	 */
	@Test
	public void testIssue708ContentTypeSelectsTriplifier() throws IOException {
		QC.setFactory(ARQ.getContext(), FacadeX.ExecutorFactory);
		byte[] body = "{\"prizes\":[{\"awardYear\":\"2020\"}]}".getBytes(StandardCharsets.UTF_8);
		com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
		// No file extension in the path: only the Content-Type tells the format
		server.createContext("/nobelPrizes", exchange -> {
			exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
			if (exchange.getRequestMethod().equals("HEAD")) {
				exchange.sendResponseHeaders(200, -1);
			} else {
				exchange.sendResponseHeaders(200, body.length);
				try (java.io.OutputStream os = exchange.getResponseBody()) {
					os.write(body);
				}
			}
			exchange.close();
		});
		server.start();
		try {
			String location = "http://127.0.0.1:" + server.getAddress().getPort() + "/nobelPrizes";
			String q = "PREFIX fxe: <http://sparql.xyz/facade-x/engine/>\n" +
				"PREFIX xyz: <http://sparql.xyz/facade-x/data/>\n" +
				"SELECT ?year WHERE { SERVICE <x-sparql-anything:> { " +
				"fxe:properties fxe:location \"" + location + "\" ; fxe:http.query.nobelPrizeYear \"2020\" . " +
				"?p xyz:awardYear ?year } }";
			try (QueryExecution qe = QueryExecutionFactory.create(QueryFactory.create(q), DatasetFactory.createGeneral())) {
				ResultSet rs = qe.execSelect();
				assertTrue(rs.hasNext());
				assertEquals("2020", rs.next().get("year").asLiteral().getString());
			}
		} finally {
			server.stop(0);
		}
	}
}
