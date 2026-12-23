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

import java.util.Objects;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;

/**
 * The person for the tests.
 */
@XmlAccessorType(XmlAccessType.FIELD) // All the fields, even the private ones are marshalled in XML
public class Person {
	@Override
	public int hashCode() {
		return Objects.hash(age, gender, name);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Person other = (Person) obj;
		return age == other.age && Objects.equals(gender, other.gender) && Objects.equals(name, other.name);
	}

	/**
	 * the name.
	 */
	private String name;
	/**
	 * the age.
	 */
	private int age;
	/**
	 * the gender.
	 */
	private String gender;

	/**
	 * default constructor.
	 */
	public Person() {
	}

	/**
	 * constructs a person as a clone.
	 * 
	 * @param person
	 *            the person to clone.
	 */
	public Person(final Person person) {
		this(person.name, person.age, person.gender);
	}

	/**
	 * constructs a person with the given attribute values.
	 * 
	 * @param name
	 *            the name.
	 * @param age
	 *            the age.
	 * @param gender
	 *            the gender.
	 */
	public Person(final String name, final int age, final String gender) {
		this.name = name;
		this.age = age;
		this.gender = gender;
	}

	/**
	 * states whether the age of the person is equal to the given value.
	 * 
	 * @param age
	 *            the value to compare to.
	 * @return the boolean.
	 */
	public boolean sameAge(final int age) {
		return this.age == age;
	}

	/**
	 * states whether the name of the person contains the given substring.
	 * 
	 * @param name
	 *            the substring.
	 * @return the boolean.
	 */
	public boolean containsInItsName(final String name) {
		return this.name.indexOf(name) != -1;
	}

	@Override
	public String toString() {
		return name + " " + age + " years old ";
	}
}
