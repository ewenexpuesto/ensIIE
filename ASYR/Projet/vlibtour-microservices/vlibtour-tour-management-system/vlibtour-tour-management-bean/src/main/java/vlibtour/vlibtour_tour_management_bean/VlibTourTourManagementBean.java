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
package vlibtour.vlibtour_tour_management_bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.Stateless;

import vlibtour.vlibtour_tour_management_api.VlibTourTourManagementService;
import vlibtour.vlibtour_tour_management_entity.POI;
import vlibtour.vlibtour_tour_management_entity.Tour;

/**
 * This class defines the EJB Bean of the VLibTour tour management.
 * 
 */
@Stateless
public class VlibTourTourManagementBean implements VlibTourTourManagementService {
	private final List<Tour> tours = new ArrayList<>();
	private final List<POI> pois = new ArrayList<>();

	public void create_a_tour(final int tid, final String name, final String description) {
		if (get_a_tour(tid) != null) {
			throw new IllegalArgumentException("Tour already exists: " + tid);
		}
		tours.add(new Tour(tid, name, description, new ArrayList<>()));
	}

	public void create_a_poi(final int poid, final String name, final String description, final double latitude, final double longitude, final int duration_minutes) {
		if (get_a_poi(poid) != null) {
			throw new IllegalArgumentException("POI already exists: " + poid);
		}
		pois.add(new POI(poid, name, description, latitude, longitude, duration_minutes));
	}

	public void add_a_poi_to_a_tour(final Tour tour, final POI poi) {
		if (tour == null || poi == null) {
			throw new IllegalArgumentException("Tour and POI are required");
		}
		Tour storedTour = get_a_tour(tour.getTid());
		POI storedPoi = get_a_poi(poi.getPoid());
		if (storedTour == null || storedPoi == null) {
			throw new IllegalArgumentException("Tour and POI must be created before they are linked");
		}
		for (POI existingPoi : storedTour.getPOIs()) {
			if (existingPoi.getPoid() == storedPoi.getPoid()) {
				return;
			}
		}
		storedTour.getPOIs().add(storedPoi);
	}

	public List<Tour> list_the_set_of_tours() {
		return new ArrayList<>(tours);
	}

	public Tour get_a_tour(final int tid) {
		for (Tour tour : tours) {
			if (tour.getTid() == tid) {
				return tour;
			}
		}
		return null;
	}

	public POI get_a_poi(final int poid) {
		for (POI poi : pois) {
			if (poi.getPoid() == poid) {
				return poi;
			}
		}
		return null;
	}

}

/**
 package vlibtour.vlibtour_tour_management_bean;

import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import vlibtour.vlibtour_tour_management_api.VlibTourTourManagementService;
import vlibtour.vlibtour_tour_management_entity.POI;
import vlibtour.vlibtour_tour_management_entity.Tour;


 * This class defines the EJB Bean of the VLibTour tour management.
 * 
 
@Stateless
public class VlibTourTourManagementBean implements VlibTourTourManagementService {
	@PersistenceContext(unitName = "vlibtour")
	private EntityManager em;

	public void create_a_tour(final int tid, final String name, final String description) {
		if (get_a_tour(tid) != null) {
			throw new IllegalArgumentException("Tour already exists: " + tid);
		}
		em.persist(new Tour(tid, name, description, new ArrayList<>()));
	}

	public void create_a_poi(final int poid, final String name, final String description, final double latitude, final double longitude, final int duration_minutes) {
		if (get_a_poi(poid) != null) {
			throw new IllegalArgumentException("POI already exists: " + poid);
		}
		em.persist(new POI(poid, name, description, latitude, longitude, duration_minutes));
	}

	public void add_a_poi_to_a_tour(final Tour tour, final POI poi) {
		if (tour == null || poi == null) {
			throw new IllegalArgumentException("Tour and POI are required");
		}
		Tour storedTour = get_a_tour(tour.getTid());
		POI storedPoi = get_a_poi(poi.getPoid());
		if (storedTour == null || storedPoi == null) {
			throw new IllegalArgumentException("Tour and POI must be created before they are linked");
		}
		for (POI existingPoi : storedTour.getPOIs()) {
			if (existingPoi.getPoid() == storedPoi.getPoid()) {
				return;
			}
		}
		storedTour.getPOIs().add(storedPoi);
	}

	public List<Tour> list_the_set_of_tours() {
		return new ArrayList<>(em.createQuery("select t from Tour t", Tour.class).getResultList());
	}

	public Tour get_a_tour(final int tid) {
		return em.find(Tour.class, tid);
	}

	public POI get_a_poi(final int poid) {
		return em.find(POI.class, poid);
	}

}
 */