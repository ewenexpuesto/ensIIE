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

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * The skiers REST server.
 */
 @XmlRootElement
 @XmlAccessorType(XmlAccessType.FIELD)
public class Skiers {
	@Override
	public int hashCode() {
		return Objects.hash(skiers);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Skiers other = (Skiers) obj;
		return Objects.equals(skiers, other.skiers);
	}

	/**
	 * the collection of skiers.
	 */
	@XmlElementWrapper(name = "skiers")
	@XmlElement(name = "skier")
	private List<Skier> skiers = new ArrayList<Skier>();

	/**
	 * default constructor.
	 */
	public Skiers() {
	}

	/**
	 * constructs the object with the given collection of skiers.
	 * 
	 * @param skiers
	 *            the collection of skiers.
	 */
	public Skiers(final List<Skier> skiers) {
		this.skiers = skiers;
	}

	/**
	 * add a skier to the collection.
	 * 
	 * @param skier
	 *            the skier to add.
	 */
	public void add(final Skier skier) {
		skiers.add(skier);
	}

	/**
	 * searches for the skiers of a given age.
	 * 
	 * @param age
	 *            the age for the search.
	 * @return the collection of skiers matching the criteria.
	 */
	public Skiers lookupAge(final int age) {
		Skiers foundSkiers = new Skiers();
		for (Skier skier : skiers) {
			if (skier.sameAge(age)) {
				foundSkiers.add(skier);
			}
		}
		return foundSkiers;
	}

	/**
	 * searches for the skiers whose name contains a given name.
	 * 
	 * @param name
	 *            the name for the search.
	 * @return the collection of skiers matching the criteria.
	 */
	public Skier lookupName(final String name) {
		Skier skier;
		for (Iterator<Skier> it = skiers.iterator(); it.hasNext();) {
			skier = it.next();
			if (skier.containsInItsName(name)) {
				return skier;
			}
		}
		return null;
	}

	/**
	 * removes the skier matching the given age.
	 * 
	 * @param age
	 *            the age for the criteria.
	 */
	public void removeAge(final int age) {
		Skier skier;
		for (Iterator<Skier> it = skiers.iterator(); it.hasNext();) {
			skier = it.next();
			if (skier.sameAge(age)) {
				it.remove();
			}
		}
	}

	/**
	 * adds a skier to the collection.
	 * 
	 * @param skier
	 *            the skier to add.
	 */
	public void addSkier(final Skier skier) {
		skiers.add(skier);
	}

	/**
	 * adds a victory to a skier, which is selected by the name.
	 * 
	 * @param name
	 *            the name for the search
	 * @param victory
	 *            the victory to add.
	 */
	public void addVictory(final String name, final String victory) {
		Skier skier;
		for (Iterator<Skier> it = skiers.iterator(); it.hasNext();) {
			skier = it.next();
			if (skier.containsInItsName(name)) {
				skier.addVictory(victory);
			}
		}
	}

	@Override
	public String toString() {
		StringBuilder output = new StringBuilder();
		for (Iterator<Skier> it = skiers.iterator(); it.hasNext();) {
			output = output.append(it.next() + "\n");
		}
		return output.toString();
	}
}
