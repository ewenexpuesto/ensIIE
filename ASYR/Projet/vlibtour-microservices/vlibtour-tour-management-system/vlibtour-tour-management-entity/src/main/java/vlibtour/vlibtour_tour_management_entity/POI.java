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

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * The entity bean defining a point of interest (POI). A {@link Tour} is a
 * sequence of points of interest.
 *
 */
@Entity
public class POI implements Serializable {
	/**
	 * the serial version UID
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * the identifier of the POI (primary key)
	 */
	@Id
	private int poid;
	/**
	 * the name of the POI
	 */
	private String name;
	/**
	 * the description of the POI
	 */
	private String description;
	/**
	 * the latitude of the POI
	 */
	private double latitude;
	/**
	 * the longitude of the POI
	 */
	private double longitude;
	/**
	 * the duration of the visit, in minutes
	 */
	private int duration_minutes;

	/**
	 * default constructor, required by JPA
	 */
	public POI() {
	}

	/**
	 * constructs a POI.
	 *
	 * @param poid             
	 * @param name             
	 * @param description      
	 * @param longitude        
	 * @param duration_minutes 
	 */
	public POI(final int poid, final String name, final String description, final double latitude,
			final double longitude, final int duration_minutes) {
		this.poid = poid;
		this.name = name;
		this.description = description;
		this.latitude = latitude;
		this.longitude = longitude;
		this.duration_minutes = duration_minutes;
	}

	/**
	 * gets the identifier of the POI
	 *
	 * @return the identifier
	 */
	public int getPoid() {
		return poid;
	}

	/**
	 * gets the name of the POI
	 *
	 * @return the name.
	 */
	public String getName() {
		return name;
	}

	/**
	 * gets the description of the POI
	 *
	 * @return the description
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * gets the latitude of the POI
	 *
	 * @return the latitude
	 */
	public double getLatitude() {
		return latitude;
	}

	/**
	 * gets the longitude of the POI
	 *
	 * @return the longitude.
	 */
	public double getLongitude() {
		return longitude;
	}

	/**
	 * gets the duration of the visit of the POI
	 *
	 * @return the duration in minutes
	 */
	public int getduration_minutes() {
		return duration_minutes;
	}
}