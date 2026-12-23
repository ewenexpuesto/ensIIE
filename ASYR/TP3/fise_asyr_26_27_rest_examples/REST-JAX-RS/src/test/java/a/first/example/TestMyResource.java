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
package a.first.example;

import java.io.FileInputStream;
import java.util.Properties;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TestMyResource {
	/**
	 * Base URI the Grizzly HTTP server will listen on
	 */
	private static  String baseURI ;

	private static HttpServer server;
	private static WebTarget target;

	@BeforeAll
	static void setUp() throws Exception {
		Properties properties = new Properties();
		FileInputStream input = new FileInputStream("src/main/resources/rest.properties");
        properties.load(input);
        baseURI = "http://"+properties.getProperty("rest.serveraddress")+"/MyServer";
		// create a resource configuration that scans for JAX-RS resources and providers
		// in com.example package
		final ResourceConfig rc = new ResourceConfig().packages(MyResource.class.getPackageName());
		// create and start a new instance of grizzly http server
		// exposing the Jersey application at BASE_URI
		server = GrizzlyHttpServerFactory.createHttpServer(java.net.URI.create(baseURI), rc);
		// start the server
		server.start();
		// create the client
		Client c = ClientBuilder.newClient();
		// uncomment the following line if you want to enable
		// support for JSON in the client (you also have to uncomment
		// dependency on jersey-media-json module in pom.xml and Main.startServer())
		// --
		// c.configuration().enable(new
		// org.glassfish.jersey.media.json.JsonJaxbFeature());
		target = c.target(baseURI);
		Thread.sleep(500);
	}

	@AfterAll
	static void tearDown() throws Exception {
		server.shutdownNow();
	}

	/**
	 * Test to see that the message "Got it!" is sent in the response.
	 */
	@Test
	void testGetIt() {
		String responseMsg = target.path("myresource").request().get(String.class);
		Assertions.assertEquals("Got it!", responseMsg);
	}
}
