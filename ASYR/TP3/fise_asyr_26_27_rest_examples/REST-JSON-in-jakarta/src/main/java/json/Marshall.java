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
package json;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import javax.json.bind.Jsonb; 
import javax.json.bind.JsonbBuilder;

import org.junit.Assert;


/**
 * The JSON example.
 */
public class Marshall {
	/**
	 * the name of the data base.
	 */
	private static final String FILE_NAME = "bd.mar";

	/**
	 * create a skier.
	 * 
	 * @return the skier.
	 */
	private Skier createSkier() {
		final int age = 41;
		final String gender = "Male";
		Person bjoern = new Person("Bjoern Daehlie", age, gender);
		List<String> listMajorAchievements = new ArrayList<>();
		listMajorAchievements.add("12 Olympic Medals");
		listMajorAchievements.add("9 World Championships");
		listMajorAchievements.add("Winningest Winter Olympian");
		listMajorAchievements.add("Greatest Nordic Skier");
		return new Skier(bjoern, "Norway", listMajorAchievements);
	}

	/**
	 * the main method of the example.
	 * 
	 * @param args
	 *            there is no command line arguments.
	 */
	public static void main(final String[] args) {
		new Marshall().runExample();
	}

	/**
	 * runs the example.
	 */
	private void runExample() {
		try {
			// Marshal a Skier object: 1st to stdout, 2nd to file
			Skier skier = createSkier();

			Jsonb jsonb = JsonbBuilder.create();
			System.out.println("\n Instance of Skier: " + skier);
			String json = jsonb.toJson(skier);
			System.out.println("\n Marshalling: Representation of the skier in json with jsonb.toJson(skier): " + json);
			PrintWriter out = new PrintWriter(FILE_NAME);
			out.println(json);
			out.close();
			// Un-marshal as proof of concept
			Skier clone = jsonb.fromJson(json, Skier.class);
			System.out.println("\n Unmarshalling:  His clone obtained with jsonb.fromJson(json, Skier.class):  \n" + clone);
			Assert.assertEquals("clone equals skier", clone, skier);
			System.out.println("\n clone and initial skier have been verified equals by an assertEquals() !\n");

		} catch (IOException e) {
			System.err.println(e);
		}
	}
}
