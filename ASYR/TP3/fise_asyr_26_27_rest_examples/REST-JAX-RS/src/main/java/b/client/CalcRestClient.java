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

import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriBuilder;

/**
 * The REST client of the service "calculate".
 */
public final class CalcRestClient {
	/**
	 * the URI.
	 */
	private static  String restURI;

	/**
	 * the path to operation {@code add}.
	 */
	public static final String ADD_PATH = "calc/add";
	/**
	 * the path to operation {@code sub}.
	 */
	public static final String SUB_PATH = "calc/sub";

	/**
	 * default constructor private to avoid instantiation.
	 */
	private CalcRestClient() {
	}

	/**
	 * the main method.
	 * 
	 * @param args
	 *            there is no command line arguments.
	 * @throws IOException
	 *             problem in HTTP connection.
	 */
	public static void main(final String[] args) throws IOException {
		Properties properties = new Properties();
		FileInputStream input = new FileInputStream("src/main/resources/rest.properties");
		properties.load(input);
		restURI = "http://" + properties.getProperty("rest.serveraddress") + "/MyServer";

		final int a = 122;
		final int b = 34;
		Client client = ClientBuilder.newClient();
		URI uri = UriBuilder.fromUri(restURI).build();
		WebTarget service = client.target(uri);
		WebTarget addService = service.path(ADD_PATH).queryParam("a", "122").queryParam("b", "34");
		System.out.println("Add " + a + "+" + b + " Output as XML: " + getOutputAsXML(addService));
		System.out.println("Add " + a + "+" + b + " Output as Text: " + getOutputAsText(addService));
		System.out.println("---------------------------------------------------");
		WebTarget subService = service.path(SUB_PATH).queryParam("a", "122").queryParam("b", "34");
		System.out.println("Sub " + a + "-" + b + " Output as Text: " + getOutputAsText(subService));
		System.out.println("Sub " + a + "-" + b + " Output as XML: " + getOutputAsXML(subService));
		System.out.println("---------------------------------------------------");
	}

	/**
	 * gets the output as an XML document.
	 * 
	 * @param service
	 *            the target Web service.
	 * @return the value returned by a call to {@code GET}.
	 */
	private static String getOutputAsXML(final WebTarget service) {
		return service.request().accept(MediaType.TEXT_XML).get(String.class);
	}

	/**
	 * gets the output as text.
	 * 
	 * @param service
	 *            the target Web service.
	 * @return the value returned by a call to {@code GET}.
	 */
	private static String getOutputAsText(final WebTarget service) {
		return service.request().accept(MediaType.TEXT_PLAIN).get(String.class);
	}
}
