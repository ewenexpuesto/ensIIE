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
package vlibtour.vlibtour_tour_management_entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class VlibTourTourManagementEntityTest {

	// Be careful! Remove annotation @Disabled for executing this test.
	// @Disabled
	@Test()
	public void createPOITest1() throws Exception {
		POI poi = new POI(1, "Musée Grévin", "Musée de cire sur l'histoire de France", 48.871799, 2.342355, 60);
		assertEquals(1, poi.getPoid());
		assertEquals("Musée Grévin", poi.getName());
		assertEquals("Musée de cire sur l'histoire de France", poi.getDescription());
		assertEquals(48.871799, poi.getLatitude());
		assertEquals(2.342355, poi.getLongitude());
		assertEquals(60, poi.getduration_minutes());
	}

	// Be careful! Remove annotation @Disabled for executing this test.
	@Test()
	public void createTourTest1() throws Exception {
		POI grevin = new POI(1, "Musée Grévin", "Musée de cire", 48.871799, 2.342355, 60);
		POI louvre = new POI(2, "Pyramide du Louvre", "Pyramide de verre", 48.860959, 2.335757, 20);
		POI catacombes = new POI(3, "Les catacombes de Paris", "Labyrinthe", 48.833566, 2.332416, 60);

		List<POI> pois = new ArrayList<>();
		pois.add(grevin);
		pois.add(louvre);
		pois.add(catacombes);

		Tour tour = new Tour(1, "The unusual Paris", "Un Paris insolite", pois);
		assertEquals(1, tour.getTid());
		assertEquals("The unusual Paris", tour.getName());
		assertEquals("Un Paris insolite", tour.getDescription());
		assertEquals(3, tour.getPOIs().size());
		assertEquals("Musée Grévin", tour.getPOIs().get(0).getName());
		assertEquals("Pyramide du Louvre", tour.getPOIs().get(1).getName());
		assertEquals("Les catacombes de Paris", tour.getPOIs().get(2).getName());
	}
}
