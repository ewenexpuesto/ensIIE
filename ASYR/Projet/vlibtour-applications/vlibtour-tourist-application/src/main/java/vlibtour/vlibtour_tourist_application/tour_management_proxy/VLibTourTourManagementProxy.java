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
package vlibtour.vlibtour_tourist_application.tour_management_proxy;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import vlibtour.vlibtour_tour_management_api.VlibTourTourManagementService;
import vlibtour.vlibtour_tour_management_entity.Tour;

/**
 * The EJB Proxy (for clients) of the tour management server.
 * 
 */
public final class VLibTourTourManagementProxy {
	/**
	 * the client access to the EJB stub for calling the tour management server.
	 */
	// @SuppressWarnings("unused")
	private final VlibTourTourManagementService vlibtt;

	/**
	 * public constructor.
	 * 
	 * @throws NamingException in case of problem in founding the tour management
	 *                         EJB skeleton using JNDI.
	 */
	public VLibTourTourManagementProxy() throws NamingException {
		// throw new UnsupportedOperationException("Not implemented, yet");
		InitialContext context = new InitialContext();
		vlibtt = (VlibTourTourManagementService) context.lookup("vlibtour.vlibtour_tour_management_api.VlibTourTourManagementService");
		context.close();
	}

	/**
	 * find the tour by its identifier. Observe that the identifier for the search
	 * is a string while the identifier in the database is an integer.
	 * 
	 * @param tourId the identifier of the tour.
	 * @return the tour, as a sequence of POIs.
	 */
	public Tour findTour(final String tourId) {
		// throw new UnsupportedOperationException("Not implemented, yet");
		for (Tour tour : vlibtt.list_the_set_of_tours()) { // Parcourir la liste des tours et trouver celui qui correspond à l'identifiant donné.
			if (tourId.equals(tour.getName()) || tourId.equals(String.valueOf(tour.getTid()))) { // Vérifier si l'identifiant correspond au nom ou à l'identifiant numérique du tour.
				return tour;
			}
		}
		return null;
	}
    
    // TODO perhaps other methods
}
