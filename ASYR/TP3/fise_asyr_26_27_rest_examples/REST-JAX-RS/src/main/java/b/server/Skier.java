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
package b.server;

import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAccessType;
import java.util.Collection;
import java.util.Objects;

/**
 * The skier. A skier is a person with a national team and a collection of
 * achievements.
 */
@XmlRootElement // XML Root
@XmlAccessorType(XmlAccessType.FIELD) // All the fields, even the private ones are marshalled in XML
public class Skier extends Person {
	@Override
	public int hashCode() {
		return Objects.hash(achievements, nationalTeam);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Skier other = (Skier) obj;
		return Objects.equals(achievements, other.achievements) && Objects.equals(nationalTeam, other.nationalTeam);
	}

	/**
	 * the name of the national team.
	 */
	@SuppressWarnings("unused")
	private String nationalTeam;
	/**
	 * the collection of achievements.
	 */
	@XmlElementWrapper(name = "achievements") // Addition of a wrapper for the collection
	@XmlElement(name = "achievement") // Name of the elements in the collection
	private Collection<String> achievements;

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

	/**
	 * adds a victory ---i.e. an achievement.
	 * 
	 * @param victory
	 *            the new victory.
	 */
	public void addVictory(final String victory) {
		achievements.add(victory);
	}
}
