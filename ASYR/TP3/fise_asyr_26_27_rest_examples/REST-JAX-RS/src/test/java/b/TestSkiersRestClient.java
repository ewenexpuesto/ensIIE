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
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Properties;

import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriBuilder;

class TestSkiersRestClient {
	private static String restURI;

	private static HttpServer server;
	private static WebTarget service;
	private static URI uri;
	private static Skiers initSkiers = new Skiers();
	private static Skiers onlyBjoernSkiers = new Skiers();
	private static Skiers onlyKillySkiers = new Skiers();
	private static Skier bjoernSkier;
	private static Skier killySkier;
	private static Skier marionSkier;

	@BeforeAll
	static void setUp() throws InterruptedException {
		var age = 41;
		var gender = "Male";
		var createdSkiers = new ArrayList<Skier>();
		var onlyBjoern = new ArrayList<>();
		var onlyKilly = new ArrayList<>();
		var bjoern = new Person("Bjoern Daehlie", age, gender);
		var listMajorAchievements = new ArrayList<String>();
		listMajorAchievements.add("12 Olympic Medals");
		listMajorAchievements.add("9 World Championships");
		listMajorAchievements.add("Winningest Winter Olympian");
		listMajorAchievements.add("Greatest Nordic Skier");
		bjoernSkier = new Skier(bjoern, "Norway", listMajorAchievements);
		var age2 = 73;
		Person killy = new Person("Jean Claude Killy", age2, gender);
		listMajorAchievements = new ArrayList<String>();
		listMajorAchievements.add("3 Olympic Medals");
		listMajorAchievements.add("7 World Championships");
		killySkier = new Skier(killy, "France", listMajorAchievements);
		createdSkiers.add(bjoernSkier);
		createdSkiers.add(killySkier);
		initSkiers = new Skiers(createdSkiers);
		onlyBjoern.add(bjoernSkier);
		onlyKilly.add(killySkier);
		onlyBjoernSkiers.add(bjoernSkier);
		onlyKillySkiers.add(killySkier);

		var rolland = new Person("Marion Rolland", 31, "Female");
		listMajorAchievements = new ArrayList<String>();
		listMajorAchievements.add("1 World Championships");
		marionSkier = new Skier(rolland, "France", listMajorAchievements);
		
		var properties = new Properties();
		FileInputStream input;
		try {
			input = new FileInputStream("src/main/resources/rest.properties");
			properties.load(input);
		} catch (IOException e) {
			Assertions.fail(e.getMessage());
		}

		restURI = "http://" + properties.getProperty("rest.serveraddress") + "/MyServer";
		// create a resource configuration that scans for JAX-RS resources and providers
		// in server package
		var rc = new ResourceConfig().packages(b.server.Skiers.class.getPackageName());
		// create and start a new instance of grizzly http server
		// exposing the Jersey application at REST_URI
		server = GrizzlyHttpServerFactory.createHttpServer(java.net.URI.create(restURI), rc);
		// start the server
		try {
			server.start();
		} catch (IOException e) {
			Assertions.fail(e.getMessage());
		}

		// create the client
		var c = ClientBuilder.newClient();
		uri = UriBuilder.fromUri(restURI).build();
		service = c.target(uri);
		Thread.sleep(500);
	}

	@AfterAll
	static void tearDown() {
		server.shutdownNow();
	}

	@Test
	void testInit() {
		Skiers receivedSkiers;
		Skier receivedSkier;
		receivedSkiers = service.path("skiers/init").request().accept(MediaType.APPLICATION_XML).get(Skiers.class);
		// The skiers is translated to an ArrayList
		Assertions.assertEquals(receivedSkiers, initSkiers, "init skiers");

		receivedSkiers = service.path("skiers/all").request().accept(MediaType.APPLICATION_JSON).get(Skiers.class);
		Assertions.assertEquals(receivedSkiers, initSkiers, "all skiers in JSON");

		receivedSkiers = service.path("skiers/searchByAge").queryParam("age", "41").request()
				.accept(MediaType.APPLICATION_JSON).get(Skiers.class);
		Assertions.assertEquals(receivedSkiers, onlyBjoernSkiers, "skiers of 41 years old in JSON");

		receivedSkiers = service.path("skiers/searchByAge").queryParam("age", "41").request()
				.accept(MediaType.APPLICATION_XML).get(Skiers.class);
		Assertions.assertEquals(receivedSkiers, onlyBjoernSkiers, "skiers of 41 years old in JSON");

		receivedSkier = service.path("skiers/searchByName").queryParam("name", "Killy").request()
				.accept(MediaType.APPLICATION_JSON).get(Skier.class);
		Assertions.assertEquals(receivedSkier, killySkier, "skiers of name Killy");
	}

	@Test
	void testDoesnotExist() {
		service.path("skiers/init").request().accept(MediaType.APPLICATION_XML).get(Skiers.class);
		Assertions.assertThrows(jakarta.ws.rs.NotFoundException.class, () -> service.path("skiers/searchByName")
				.queryParam("name", "Killo").request().accept(MediaType.APPLICATION_JSON).get(Skier.class));

	}

	@Test
	void testDelete() {
		Skiers receivedSkiers;
		receivedSkiers = service.path("skiers/init").request().accept(MediaType.APPLICATION_XML).get(Skiers.class);

		service.path("skiers/delete/41").request().delete();
		receivedSkiers = service.path("skiers/all").request().accept(MediaType.APPLICATION_JSON).get(Skiers.class);

		Assertions.assertEquals(receivedSkiers, onlyKillySkiers,
				"all skiers in plain text after skiers of 41 years old removed");
	}

	@Test
	void testAddVictory() {
		Skier receivedSkier;
		service.path("skiers/init").request().accept(MediaType.APPLICATION_XML).get(Skiers.class);

		service.path("skiers/addvictory/Killy").request().put(Entity.text("Chamonix"));
		killySkier.addVictory("Chamonix");
		receivedSkier = service.path("skiers/searchByName").queryParam("name", "Killy").request()
				.accept(MediaType.APPLICATION_JSON).get(Skier.class);
		Assertions.assertEquals(receivedSkier, killySkier, "skiers of name Killy");

	}

	@Test
	void testAddSkier() {
		Skiers receivedSkiers;
		receivedSkiers = service.path("skiers/init").request().accept(MediaType.APPLICATION_XML).get(Skiers.class);

		service.path("skiers/addskier").request().post(Entity.entity(marionSkier, MediaType.APPLICATION_XML));
		initSkiers.add(marionSkier);
		receivedSkiers = service.path("skiers/all").request().accept(MediaType.APPLICATION_JSON).get(Skiers.class);
		Assertions.assertEquals(receivedSkiers, initSkiers, "add Marion");

	}

}
