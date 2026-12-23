/**
This file is part of the course ASYR35.

Copyright (C) 2017-2023

This is free software: you can redistribute it and/or modify
it under the terms of the GNU Lesser General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.

This software platform is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU Lesser General Public License for more details.

 */
package vlibtour.vlibtour_tour_management_bean_integration_test;

import javax.naming.InitialContext;

import vlibtour.vlibtour_tour_management_api.VlibTourTourManagementService;
import vlibtour.vlibtour_tour_management_entity.POI;
import vlibtour.vlibtour_tour_management_entity.Tour;

/**
 * Integration tests of the tour management bean. The bean must be deployed in
 * GlassFish (see run_integration_tests.sh). The test calls the bean remotely,
 * after a JNDI lookup. If a check fails, an exception is thrown and the
 * program exits with a non-zero status.
 *
 */
public final class VlibTourTourManagementBeanIntegrationTests {

	/**
	 * constructs an instance of the test class.
	 */
	private VlibTourTourManagementBeanIntegrationTests() {
	}

	/**
	 * checks a condition.
	 *
	 * @param condition the condition.
	 * @param message   the message.
	 */
	private static void check(final boolean condition, final String message) {
		if (!condition) {
			throw new RuntimeException("FAILED: " + message);
		}
		System.out.println("OK: " + message);
	}

	/**
	 * the main of the integration tests. The integration tests are written before
	 * writing the admin client.
	 *
	 * @param args the command line arguments
	 * @throws Exception the exception that can be thrown (none is treated).
	 */
	// CHECKSTYLE:OFF MagicNumber
	public static void main(final String[] args) throws Exception {
		InitialContext ic = new InitialContext();
		VlibTourTourManagementService service = (VlibTourTourManagementService) ic
				.lookup("vlibtour.vlibtour_tour_management_api.VlibTourTourManagementService");

		// create a POI
		service.create_a_poi(1, "Musée Grévin", "Musée de cire sur l'histoire de France", 48.871799, 2.342355, 60);
		service.create_a_poi(2, "Pyramide du Louvre", "La pyramide du Louvre", 48.860959, 2.335757, 20);
		service.create_a_poi(3, "Les catacombes de Paris", "Labyrinthe éclairé", 48.833566, 2.332416, 60);
		// get a POI
		POI grevin = service.get_a_poi(1);
		check(grevin != null && grevin.getName().equals("Musée Grévin"), "create and get a POI");

		// create a tour
		service.create_a_tour(1, "The unusual Paris", "Un Paris insolite");
		Tour tour = service.get_a_tour(1);
		check(tour != null && tour.getName().equals("The unusual Paris"), "create and get a tour");

		// add POIs to the tour
		service.add_a_poi_to_a_tour(tour, service.get_a_poi(1));
		service.add_a_poi_to_a_tour(tour, service.get_a_poi(2));
		service.add_a_poi_to_a_tour(tour, service.get_a_poi(3));
		tour = service.get_a_tour(1);
		check(tour.getPOIs().size() == 3, "the tour has three POIs");
		check(tour.getPOIs().get(0).getName().equals("Musée Grévin")
				&& tour.getPOIs().get(1).getName().equals("Pyramide du Louvre")
				&& tour.getPOIs().get(2).getName().equals("Les catacombes de Paris"), "the order of the POIs is kept");

		// list the set of tours
		check(service.list_the_set_of_tours().size() == 1, "list the set of tours");

		System.out.println("Tour management integration tests passed.");
	}
	// CHECKSTYLE:ON MagicNumber
}
