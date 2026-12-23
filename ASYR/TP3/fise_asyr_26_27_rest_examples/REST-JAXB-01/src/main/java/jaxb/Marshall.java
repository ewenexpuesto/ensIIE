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
package jaxb;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;

import org.junit.Assert;

/**
 * The example of marshaling.
 */
public class Marshall {
	/**
	 * the file of the database for testing marshaling.
	 */
	private static final String FILE_NAME = "bd.mar";

	/**
	 * creates the skier.
	 * 
	 * @return the new skier.
	 */
	private Skier createSkier() {
		final int age = 41;
		final String gender = "Male";
		Person bjoern = new Person("Bjoern Daehlie", age, gender);
		List<String> listMajorAchievements = new ArrayList<String>();
		listMajorAchievements.add("12 Olympic Medals");
		listMajorAchievements.add("9 World Championships");
		listMajorAchievements.add("Winningest Winter Olympian");
		listMajorAchievements.add("Greatest Nordic Skier");
		return new Skier(bjoern, "Norway", listMajorAchievements);
	}

	/**
	 * the main for testing marshaling.
	 * 
	 * @param args
	 *            there is no command line arguments.
	 * @throws JAXBException
	 *             the JAXB exception when marshaling.
	 * @throws IOException
	 *             the exception when outputting the marshaled string.
	 */
	public static void main(final String[] args) throws JAXBException, IOException {
		new Marshall().runExample();
	}

	/**
	 * runs the example.
	 * 
	 * @throws JAXBException
	 *             the JAXB exception when marshaling.
	 * @throws IOException
	 *             the exception when outputting the marshaled string.
	 */
	private void runExample() throws JAXBException, IOException {
		JAXBContext ctx = JAXBContext.newInstance(Skier.class);
		Marshaller m = ctx.createMarshaller();
		m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
		// Marshal a Skier object: 1st to stdout, 2nd to file
		Skier skier = createSkier();
		System.out.println("\n Instance of Skier: " + skier);
		System.out.println("\n Marshalling: Representation of the skier in XML with : m.marshal()");
		m.marshal(skier, System.out);
		FileOutputStream out = new FileOutputStream(FILE_NAME);
		m.marshal(skier, out);
		out.close();
		// Un-marshal as proof of concept
		Unmarshaller u = ctx.createUnmarshaller();
		Skier clone = (Skier) u.unmarshal(new File(FILE_NAME));
		System.out.println("\n Unmarshalling:  His clone obtained with u.unmarshal():  \n" + clone);
		Assert.assertEquals("\n clone equals skier", clone, skier);
		System.out.println("\n clone and initial skier have been verified equals by an assertEquals() !\n");
	}
}
