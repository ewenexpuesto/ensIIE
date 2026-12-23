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
package b.client;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Properties;

import b.entity.Skier;
import b.entity.Skiers;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriBuilder;

/**
 * The Skier REST client example.
 */
public final class SkiersRestClient {
	/**
	 * the URI.
	 */
	private static String restURI;

	/**
	 * the default constructor is private to avoid instantiation.
	 */
	private SkiersRestClient() {
	}

	/**
	 * the main method.
	 * 
	 * @param args
	 *            there is no command line arguments.
	 * @throws IOException
	 *             problem with HTTP connection.
	 */
	public static void main(final String[] args) throws IOException {
		Properties properties = new Properties();
		FileInputStream input = new FileInputStream("src/main/resources/rest.properties");
		properties.load(input);
		restURI = "http://" + properties.getProperty("rest.serveraddress") + "/MyServer";
		Client client = ClientBuilder.newClient();
		URI uri = UriBuilder.fromUri(restURI).build();
		WebTarget service = client.target(uri);
		System.out.println("init skiers : \n"
				+ service.path("skiers/init").request().accept(MediaType.TEXT_XML).get(Skiers.class));
		System.out.println("---------------------------------------------------");
		System.out.println("all skiers in plain text : \n"
				+ service.path("skiers/alltxt").request().accept(MediaType.TEXT_PLAIN).get(String.class));
		System.out.println("---------------------------------------------------");
		System.out.println("all skiers in XML      : \n"
				+ service.path("skiers/all").request().accept(MediaType.TEXT_XML).get(Skiers.class));
		System.out.println("---------------------------------------------------");
		System.out.println("all skiers in json      : \n"
				+ service.path("skiers/all").request().accept(MediaType.APPLICATION_JSON).get(Skiers.class));
		System.out.println("---------------------------------------------------");
		System.out.println("skiers of 41 years old in JSON       : \n" + service.path("skiers/searchByAge")
				.queryParam("age", "41").request().accept(MediaType.APPLICATION_JSON).get(Skiers.class));
		System.out.println("---------------------------------------------------");
		System.out.println("skiers of 41 years old in XML       : \n" + service.path("skiers/searchByAge").queryParam("age", "41")
				.request().accept(MediaType.TEXT_XML).get(Skiers.class));
		System.out.println("---------------------------------------------------");
		System.out.println("skiers of name Killy in json      : \n" + service.path("skiers/searchByName")
				.queryParam("name", "Killy").request().accept(MediaType.APPLICATION_JSON).get(Skier.class));
		System.out.println("---------------------------------------------------");
		System.out.println("skiers of name Killy in XML       : \n" + service.path("skiers/searchByName")
				.queryParam("name", "Killy").request().accept(MediaType.APPLICATION_XML).get(Skier.class));
		System.out.println("---------------------------------------------------");
		System.out.println("skiers of 41 years old removed       : \n");
		service.path("skiers/delete/41").request().delete();
		System.out.println("all skiers in plain text : \n"
				+ service.path("skiers/alltxt").request().accept(MediaType.TEXT_PLAIN).get(String.class));
		System.out.println("---------------------------------------------------");
		System.out.println("add victory Chamonix to Killy       : \n");
		service.path("skiers/addvictory/Killy").request().put(Entity.text("Chamonix"));
		System.out.println("all skiers in XML : \n"
				+ service.path("skiers/all").request().accept(MediaType.TEXT_XML).get(Skiers.class));
		System.out.println("---------------------------------------------------");
		System.out.println("add skier   Marion Rolland     : \n");
		service.path("skiers/addskier").request().accept(MediaType.APPLICATION_XML)
				.post(Entity.entity("<skier>" + "<name>Marion Rolland</name>" + "<age>31</age>"
						+ "<gender>Female</gender>" + "<nationalTeam>France</nationalTeam>" + " <achievements>"
						+ "   <achievement>1 World Championships</achievement>" + "</achievements>" + " </skier>",
						MediaType.APPLICATION_XML));
		System.out.println("all skiers in XML : \n"
				+ service.path("skiers/all").request().accept(MediaType.TEXT_XML).get(Skiers.class));
		System.out.println("---------------------------------------------------");
		try {
			System.out.println("skiers of name Killo       : \n");
			System.out.println(service.path("skiers/searchByName").queryParam("name", "Killo").request()
					.accept(MediaType.APPLICATION_XML).get(String.class));
		} catch (Exception e) {
			System.out.println(e);
		}
		System.out.println("---------------------------------------------------");

		System.out.println("---------------------------------------------------");
	}
}
