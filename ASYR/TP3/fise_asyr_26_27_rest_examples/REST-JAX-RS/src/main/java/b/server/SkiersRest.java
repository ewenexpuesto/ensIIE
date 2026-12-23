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
package b.server;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.bind.JAXBException;
import java.util.List;
import java.util.ArrayList;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * The skiers REST server.
 */
@Path("/skiers")
@Produces({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON, MediaType.TEXT_XML })
@Consumes({ MediaType.APPLICATION_XML, MediaType.APPLICATION_JSON, MediaType.TEXT_XML})
public final class SkiersRest implements SkiersInterface {
	/**
	 * the collection of skiers.
	 */
	private Skiers skiers;
	/**
	 * the file name of the data base.
	 */
	private String fileName = "src/main/resources/skiers.bd";

	/**
	 * creates some skiers.
	 */
	private void createSkiers() {
		final int age = 41;
		final String gender = "Male";
		List<Skier> createdSkiers = new ArrayList<Skier>();
		Person bjoern = new Person("Bjoern Daehlie", age, gender);
		List<String> listMajorAchievements = new ArrayList<String>();
		listMajorAchievements.add("12 Olympic Medals");
		listMajorAchievements.add("9 World Championships");
		listMajorAchievements.add("Winningest Winter Olympian");
		listMajorAchievements.add("Greatest Nordic Skier");
		createdSkiers.add(new Skier(bjoern, "Norway", listMajorAchievements));
		final int age2 = 73;
		Person killy = new Person("Jean Claude Killy", age2, gender);
		listMajorAchievements = new ArrayList<String>();
		listMajorAchievements.add("3 Olympic Medals");
		listMajorAchievements.add("7 World Championships");
		createdSkiers.add(new Skier(killy, "France", listMajorAchievements));
		skiers = new Skiers(createdSkiers);
	}

	/**
	 * saves the collection of skiers in the given file.
	 * 
	 * @param fileName
	 *            the name of the file.
	 * @throws JAXBException
	 *             the problem when marshaling.
	 * @throws IOException
	 *             the problem when writing to the file.
	 */
	private void saveSkiersFile(final String fileName) throws JAXBException, IOException {
		JAXBContext ctx = JAXBContext.newInstance(Skiers.class);
		Marshaller m = ctx.createMarshaller();
		m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
		FileOutputStream out = new FileOutputStream(fileName);
		m.marshal(skiers, out);
		out.close();
	}

	/**
	 * reads the collection of skiers from a file.
	 * 
	 * @param fileName
	 *            the name of the file.
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	private void getSkiersFromFile(final String fileName) throws JAXBException, IOException {
		JAXBContext ctx = JAXBContext.newInstance(Skiers.class);
		Unmarshaller u = ctx.createUnmarshaller();
		skiers = (Skiers) u.unmarshal(new File(fileName));
	}

	/**
	 * initialise the collection of skiers with the initial data
	 * 
	 * @return the collection of skiers.
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	@GET
	@Path("/init")
	public Skiers initSkiers() throws JAXBException, IOException {
		createSkiers();
		saveSkiersFile(fileName);
		return skiers;
	}

	/**
	 * gets all the skiers
	 * 
	 * @return the collection of skiers
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	@GET
	@Path("/all")
	public Skiers allSkiers() throws JAXBException, IOException {
		getSkiersFromFile(fileName);
		System.out.println("all :" + "\n"+skiers);
		return skiers;
	}

	/**
	 * gets all the skiers as plain text.
	 * 
	 * @return the collection of skiers
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	@GET
	@Path("/alltxt")
	@Produces(MediaType.TEXT_PLAIN)
	public String allTextSkiers() throws JAXBException, IOException {
		getSkiersFromFile(fileName);
		return skiers.toString();
	}


	/**
	 * gets all the skiers of a given age
	 * 
	 * @param age
	 *            the criterion for the selection.
	 * @return the collection of skiers
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	@GET
	@Path("/searchByAge")
	public Skiers searchByAge(@QueryParam("age") final int age) throws JAXBException, IOException {
		getSkiersFromFile(fileName);
		return skiers.lookupAge(age);
	}

	/**
	 * gets all the skiers whose name contains the given name
	 * 
	 * @param name
	 *            the criterion for the selection.
	 * @return the collection of skiers
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	@GET
	@Path("/searchByName")
	public Skier searchByName(@QueryParam("name") final String name) throws JAXBException, IOException {
		Skier skier;
		getSkiersFromFile(fileName);
		skier = skiers.lookupName(name);
		if (skier == null) {
			throw new WebApplicationException(Response.Status.NOT_FOUND);
		} else {
			return skier;
		}
	}

	/**
	 * delete the skiers of the given age.
	 * 
	 * @param age
	 *            the criterion for the search.
	 * @throws JAXBException
	 *             the problem when marshaling and un-marshaling.
	 * @throws IOException
	 *             the problem when reading from and writing to the file.
	 */
	@DELETE
	@Path("/delete/{age}")
	public void removeAge(@PathParam("age") final int age) throws JAXBException, IOException {
		getSkiersFromFile(fileName);
		skiers.removeAge(age);
		System.out.println("remove skiers by age :" + age + "\n"+skiers);
		saveSkiersFile(fileName);
	}

	/**
	 * adds a victory to the skier that is selected by a name.
	 * 
	 * @param name
	 *            the name for the search.
	 * @param victory
	 *            the victory to add.
	 * @throws JAXBException
	 *             the problem when marshaling and un-marshaling.
	 * @throws IOException
	 *             the problem when reading from and writing to the file.
	 */
	@PUT
	@Path("/addvictory/{name}")
	@Consumes({ MediaType.TEXT_PLAIN })
	public void addVictory(@PathParam("name") final String name, final String victory)
			throws JAXBException, IOException {
		getSkiersFromFile(fileName);
		skiers.addVictory(name, victory);
		saveSkiersFile(fileName);
	}

	/**
	 * adds a given skier.
	 * 
	 * @param skier
	 *            the skier to add.
	 * @throws JAXBException
	 *             the problem when marshaling and un-marshaling.
	 * @throws IOException
	 *             the problem when reading from and writing to the file.
	 */
	@POST
	@Path("/addskier")
	public void addSkier(final Skier skier) throws JAXBException, IOException {
		getSkiersFromFile(fileName);
		skiers.addSkier(skier);
		System.out.println("add skier :" + skier);
		saveSkiersFile(fileName);
	}
}
