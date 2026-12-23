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
along with the CSC5002. If not, see <http://www.gnu.org/licenses/>.

 */
package b.client;

import java.io.FileInputStream;
import java.io.IOException;
import java.net.URI;
import java.util.Properties;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriBuilder;

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;

/**
 * The hello REST example client.
 */
public final class HelloRestClient {
	/**
	 * the URI.
	 */
	private static String restURI;

	/**
	 * the default constructor is private to avoid the instantiation of the class.
	 */
	private HelloRestClient() {
	}

	/**
	 * the main method.
	 * 
	 * @param args
	 *            there is no command line.
	 * @throws IOException
	 *             problem with HTTP connection.
	 */
	public static void main(final String[] args) throws IOException {
		Properties properties = new Properties();
		FileInputStream input = new FileInputStream("src/main/resources/rest.properties");
		properties.load(input);
		restURI = "http://" + properties.getProperty("rest.serveraddress") + "/MyServer";
		Client client = ClientBuilder.newClient();
		URI uri = UriBuilder.fromUri(restURI).build();
		WebTarget service = client.target(uri);
		
		// Get plain text
		System.out.println(uri + "hello GET TEXT_PLAIN");
		System.out.println("hello output as plain text : "
				+ service.path("hello").request().accept(MediaType.TEXT_PLAIN).get(String.class));
		System.out.println("-----------------------------------------");
		// Get HTML
		System.out.println(uri + "hello GET TEXT_HTML");
		System.out.println(
				"hello output as html       : " + service.path("hello").request(MediaType.TEXT_HTML).get(String.class));
		System.out.println("-----------------------------------------");

		System.out.println(uri + "hello/" + System.getenv("LOGNAME") + "GET TEXT_PLAIN");
		System.out.println("hello/" + System.getenv("LOGNAME") + " output       : " + service
				.path("hello/" + System.getenv("LOGNAME")).request().accept(MediaType.TEXT_PLAIN).get(String.class));
		System.out.println("-----------------------------------------");
		System.out.println(uri + "hello/replaceby?newmsg=bonjour GET TEXT_PLAIN");
		System.out.println("hello/replaceby output       : " + service.path("hello").path("replaceby")
				.queryParam("newmsg", "bonjour").request(MediaType.TEXT_PLAIN).get(String.class));
		System.out.println("-----------------------------------------");
		System.out.println(uri + "hello GET TEXT_PLAIN");
		System.out.println("hello output as plain text : "
				+ service.path("hello").request(MediaType.TEXT_PLAIN).get(String.class));
		System.out.println("-----------------------------------------");
		System.out.println(uri + "hello/replace PUT coucou TEXT_PLAIN");
		service.path("hello").path("replace").request().put(Entity.text("coucou"));
		System.out.println("-----------------------------------------");
		System.out.println(uri + "hello GET TEXT_PLAIN");
		String getResult= service.path("hello").request().accept(MediaType.TEXT_PLAIN).get(String.class);
		System.out.println("hello output as plain text : "+ getResult);
		System.out.println("-----------------------------------------");
		System.out.println(uri + "hello/delete DELETE TEXT_PLAIN");
		service.path("hello").path("delete").request().delete();
		System.out.println("-----------------------------------------");
		System.out.println(uri + "hello GET TEXT_PLAIN");
		System.out.println("hello output as plain text : "
				+ service.path("hello").request().accept(MediaType.TEXT_PLAIN).get(String.class));
		service.path("hello").path("replace").request().put(Entity.text("Hello World"));
	}
}
