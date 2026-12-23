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
package vlibtour.vlibtour_tour_management_api;

import java.util.List;

import jakarta.ejb.Remote;

import vlibtour.vlibtour_tour_management_entity.POI;
import vlibtour.vlibtour_tour_management_entity.Tour;


@Remote
public interface VlibTourTourManagementService {
	/**
	 * creates a tour without POIs 
	 *
	 * @param tid         
	 * @param name        
	 * @param description 
	 */
	void create_a_tour(int tid, String name, String description);

	/**
	 * creates a POI 
	 *
	 * @param poid             
	 * @param name             
	 * @param description      
	 * @param latitude         
	 * @param longitude        
	 * @param duration_minutes 
	 */
	void create_a_poi(int poid, String name, String description, double latitude, double longitude,
			int duration_minutes);

	/**
	 * adds a POI at the end of the sequence of a tour 
	 *
	 * @param tour 
	 * @param poi  
	 */
	void add_a_poi_to_a_tour(Tour tour, POI poi);

	/**
	 * lists the tours 
	 *
	 * @return the list of tours
	 */
	List<Tour> list_the_set_of_tours();

	/**
	 * gets a tour 
	 *
	 * @param tid 
	 * @return the tour, or null if it does not exist
	 */
	Tour get_a_tour(int tid);

	/**
	 * gets a POI
	 *
	 * @param poid 
	 * @return the POI, or null if it does not exist
	 */
	POI get_a_poi(int poid);
}
