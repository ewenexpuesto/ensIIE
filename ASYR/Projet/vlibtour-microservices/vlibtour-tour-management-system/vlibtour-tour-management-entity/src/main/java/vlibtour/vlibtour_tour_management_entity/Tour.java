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

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OrderColumn;

/**
 * The entity bean defining a tour in the VLibTour case study. A tour is a
 * sequence of points of interest ({@link POI}).
 *
 */
@Entity
public class Tour implements Serializable {
	/**
	 * the serial version UID.
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * the identifier of the tour (primary key)
	 */
	@Id
	private int tid;
	/**
	 * the name of the tour
	 */
	private String name;
	/**
	 * the description of the tour
	 */
	private String description;
	/**
	 * the ordered sequence of POIs. Many-to-many: a POI can be in several tours.
	 * EAGER: the POIs are loaded with the tour (the tour is sent to remote
	 * clients). OrderColumn: the order of the POIs is stored in the database.
	 */
	@ManyToMany(fetch = FetchType.EAGER)
	@OrderColumn
	private List<POI> ordered_list_of_POI = new ArrayList<>();

	/**
	 * default constructor, required by JPA
	 */
	public Tour() {
	}

	/**
	 * constructs a tour
	 *
	 * @param tid                 
	 * @param name                
	 * @param description         
	 * @param ordered_list_of_POI 
	 */
	public Tour(final int tid, final String name, final String description, final List<POI> ordered_list_of_POI) {
		this.tid = tid;
		this.name = name;
		this.description = description;
		this.ordered_list_of_POI = ordered_list_of_POI;
	}

	/**
	 * gets the identifier of the tour
	 *
	 * @return the identifier
	 */
	public int getTid() {
		return tid;
	}

	/**
	 * gets the name of the tour
	 *
	 * @return the name of the tour
	 */
	public String getName() {
		return name;
	}

	/**
	 * gets the description of the tour
	 *
	 * @return the description
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * gets the sequence of POIs
	 *
	 * @return the sequence of POIs as a list
	 */
	public List<POI> getPOIs() {
		return ordered_list_of_POI;
	}
}
