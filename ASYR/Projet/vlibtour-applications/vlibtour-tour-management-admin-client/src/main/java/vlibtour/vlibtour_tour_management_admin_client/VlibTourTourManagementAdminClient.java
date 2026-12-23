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
package vlibtour.vlibtour_tour_management_admin_client;

import java.util.List;

import javax.naming.InitialContext;

import vlibtour.vlibtour_common.ExampleOfAVisitWithTwoTourists;
import vlibtour.vlibtour_common.Position;
import vlibtour.vlibtour_tour_management_api.VlibTourTourManagementService;
import vlibtour.vlibtour_tour_management_entity.POI;
import vlibtour.vlibtour_tour_management_entity.Tour;

/**
 * This class defines the administration client of the case study vlibtour.
 * <ul>
 * <li>USAGE:
 * <ul>
 * <li>vlibtour.vlibtour_admin_client.VlibTourAdminClient populate toursAndPOIs
 * </li>
 * <li>vlibtour.vlibtour_admin_client.VlibTourAdminClient empty toursAndPOIs
 * </li>
 * </ul>
 * </li>
 * </ul>
 * 
 */
public class VlibTourTourManagementAdminClient {
	private static final int FIRST_POI_ID = 1;
	private static final int TOUR_ID = 1;
	private static final int[] DURATIONS = {60, 20, 60}; 

	private final VlibTourTourManagementService service;

	/**
	 * constructs an instance of the administration client.
	 * 
	 * @throws Exception the exception thrown by the lookup.
	 */
	public VlibTourTourManagementAdminClient() throws Exception {
		// throw new UnsupportedOperationException("Not implemented, yet.");
		InitialContext context = new InitialContext();
		service = (VlibTourTourManagementService) context.lookup("vlibtour.vlibtour_tour_management_api.VlibTourTourManagementService");
		context.close();
	}

	/**
	 * the main of the administration client.
	 * 
	 * @param args the command line arguments. See documentation of this
	 * 	 class.
	 * @throws Exception the exception that can be thrown (none is treated).
	 */
	public static void main(final String[] args) throws Exception {
		// throw new UnsupportedOperationException("Not implemented, yet.");
		VlibTourTourManagementAdminClient client = new VlibTourTourManagementAdminClient();
		VlibTourTourManagementService service = client.service;

		// Populate the tour.
		List<Position> positions = ExampleOfAVisitWithTwoTourists.POI_POSITIONS_OF_DALTON_VISIT; // Les 3 POI de la visite de démonstration.
		for (int index = 0; index < positions.size(); index++) { // Crée les POI dans la base.
			Position position = positions.get(index);
			service.create_a_poi(FIRST_POI_ID + index, position.getName(), position.getDescription(),
					position.getGpsPosition().getLatitude(), position.getGpsPosition().getLongitude(),
					DURATIONS[index]);
		}
		// Crée le tour "ParisBigTour", puis le récupère.
		service.create_a_tour(TOUR_ID, ExampleOfAVisitWithTwoTourists.DALTON_TOUR_ID,
				"description of " + ExampleOfAVisitWithTwoTourists.DALTON_TOUR_ID);
		Tour tour = service.get_a_tour(TOUR_ID);

		for (int index = 0; index < positions.size(); index++) { // Ajoute les POI au tour, dans l'ordre de la visite.
			int poiId = FIRST_POI_ID + index;
			POI poi = service.get_a_poi(poiId); // Récupère le POI correspondant à l'identifiant.
			service.add_a_poi_to_a_tour(tour, poi);
		}
		System.out.println(service.get_a_tour(TOUR_ID)); // Affiche le tour créé avec ses POI.
	}
}