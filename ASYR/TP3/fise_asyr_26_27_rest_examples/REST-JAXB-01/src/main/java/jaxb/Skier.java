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


import java.util.Collection;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * The skier. A skier is a person with a national team and a collection of
 * achievements.
 * 
 * To be properly marshalled in Json you need getter and setter for the attributes to be marshalled
 */
@XmlRootElement
public class Skier extends Person {
	/**
	 * the name of the national team.
	 */
	@SuppressWarnings("unused")
	private String nationalTeam;
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = super.hashCode();
		result = prime * result + ((achievements == null) ? 0 : achievements.hashCode());
		result = prime * result + ((nationalTeam == null) ? 0 : nationalTeam.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!super.equals(obj))
			return false;
		if (getClass() != obj.getClass())
			return false;
		Skier other = (Skier) obj;
		if (achievements == null) {
			if (other.achievements != null)
				return false;
		} else if (!achievements.equals(other.achievements))
			return false;
		if (nationalTeam == null) {
			if (other.nationalTeam != null)
				return false;
		} else if (!nationalTeam.equals(other.nationalTeam))
			return false;
		return true;
	}

	/**
	 * the collection of achievements.
	 */
	@XmlElementWrapper(name = "achievements") // Addition of a wrapper for the collection
	@XmlElement(name = "achievement") // Name of the elements in the collection
	private Collection<String> achievements;

	public String getNationalTeam() {
		return nationalTeam;
	}

	public void setNationalTeam(String nationalTeam) {
		this.nationalTeam = nationalTeam;
	}

	public Collection<String> getAchievements() {
		return achievements;
	}

	public void setAchievements(Collection<String> achievements) {
		this.achievements = achievements;
	}

	@Override
	public String toString() {
		return "Skier [nationalTeam=" + nationalTeam + ", achievements=" + achievements + ","
				+ super.toString() + "]";
	}

	/**
	 * default constructor.
	 */
	public Skier() {
	}

	/**
	 * constructs a skier with the given attributes.
	 * 
	 * @param person
	 *            the person.
	 * @param nationalTeam
	 *            the name of the national team.
	 * @param achievements
	 *            the collection of achievements.
	 */
	public Skier(final Person person, final String nationalTeam, final Collection<String> achievements) {
		super(person);
		this.nationalTeam = nationalTeam;
		this.achievements = achievements;
	}
}
