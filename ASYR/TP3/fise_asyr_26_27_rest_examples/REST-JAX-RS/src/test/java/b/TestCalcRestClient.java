/**
This file is part of the course ASYR35.

Copyright (C) 2026

This is free software: you can redistribute it and/or modify
it under the terms of the GNU Lesser General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This software platform is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU Lesser General Public License for more details.

You should have received a copy of the GNU Lesser General Public License
along with the CSC5002 code. If not, see <http://www.gnu.org/licenses/>.

 */
// CHECKSTYLE:OFF
package b;

import java.io.FileInputStream;
import java.net.URI;
import java.util.Properties;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriBuilder;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import b.server.CalcRest;

class TestCalcRestClient {
	private static String restURI = null;;
	private static final String ADD_PATH = "calc/add";
	private static final String SUB_PATH = "calc/sub";

	private static HttpServer server;
	private static WebTarget service;

	@BeforeAll
	static void setUp() throws Exception {
		Properties properties = new Properties();
		FileInputStream input = new FileInputStream("src/main/resources/rest.properties");
		properties.load(input);
		restURI = "http://" + properties.getProperty("rest.serveraddress") + "/MyServer";

		// create a resource configuration that scans for JAX-RS resources and providers
		// in server package
		final ResourceConfig rc = new ResourceConfig().packages(CalcRest.class.getPackageName());
		// create and start a new instance of grizzly http server
		// exposing the Jersey application at REST_URI
		server = GrizzlyHttpServerFactory.createHttpServer(java.net.URI.create(restURI), rc);
		// start the server
		server.start();
		// create the client
		Client c = ClientBuilder.newClient();
		URI uri = UriBuilder.fromUri(restURI).build();
		service = c.target(uri);
		Thread.sleep(500);
	}

	@AfterAll
	static void tearDown() {
		server.shutdownNow();
	}

	@Test
	void testAdd() {
		WebTarget addService = service.path(ADD_PATH).queryParam("a", "122").queryParam("b", "34");
		Assertions.assertEquals("<?xml version=\"1.0\"?><result>156.0</result>", getOutputAsXML(addService));
		Assertions.assertEquals("156.0", getOutputAsText(addService));
	}

	@Test
	void testSub() {
		WebTarget subService = service.path(SUB_PATH).queryParam("a", "122").queryParam("b", "34");
		Assertions.assertEquals("<?xml version=\"1.0\"?><result>88.0</result>", getOutputAsXML(subService));
		Assertions.assertEquals("88.0", getOutputAsText(subService));
	}

	private static String getOutputAsXML(WebTarget service) {
		return service.request().accept(MediaType.TEXT_XML).get(String.class);
	}

	private static String getOutputAsText(WebTarget service) {
		return service.request().accept(MediaType.TEXT_PLAIN).get(String.class);
	}
}
