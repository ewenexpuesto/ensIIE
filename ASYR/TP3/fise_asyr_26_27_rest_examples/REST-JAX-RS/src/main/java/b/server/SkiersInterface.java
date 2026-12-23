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


import java.io.IOException;
import jakarta.xml.bind.JAXBException;


/**
 * The skiers REST interface.
 */
public interface SkiersInterface {
	/**
	 * initialise the collection of skiers with the initial data
	 * 
	 * @return the collection of skiers.
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	public Skiers initSkiers() throws JAXBException, IOException; 
	/**
	 * gets all the skiers
	 * 
	 * @return the collection of skiers
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	public Skiers allSkiers() throws JAXBException, IOException;
	/**
	 * gets all the skiers as plain text.
	 * 
	 * @return the collection of skiers
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	public String allTextSkiers() throws JAXBException, IOException;
	/**
	 * gets all the skiers of a given age
	 * 
	 * @param age
	 *            the criterion for the selection.
	 * @return the collection of skiers
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	public Skiers searchByAge(final int age) throws JAXBException, IOException;
	/**
	 * gets all the skiers whose name contains the given name
	 * 
	 * @param name
	 *            the criterion for the selection.
	 * @return the collection of skiers
	 * @throws JAXBException
	 *             the problem when un-marshaling.
	 * @throws IOException
	 *             the problem when reading to the file.
	 */
	public Skier searchByName(final String name) throws JAXBException, IOException;
	/**
	 * delete the skiers of the given age.
	 * 
	 * @param age
	 *            the criterion for the search.
	 * @throws JAXBException
	 *             the problem when marshaling and un-marshaling.
	 * @throws IOException
	 *             the problem when reading from and writing to the file.
	 */
	public void removeAge(final int age) throws JAXBException, IOException;
	/**
	 * adds a victory to the skier that is selected by a name.
	 * 
	 * @param name
	 *            the name for the search.
	 * @param victory
	 *            the victory to add.
	 * @throws JAXBException
	 *             the problem when marshaling and un-marshaling.
	 * @throws IOException
	 *             the problem when reading from and writing to the file.
	 */
	public void addVictory(final String name, final String victory)
			throws JAXBException, IOException;
	/**
	 * adds a given skier.
	 * 
	 * @param skier
	 *            the skier to add.
	 * @throws JAXBException
	 *             the problem when marshaling and un-marshaling.
	 * @throws IOException
	 *             the problem when reading from and writing to the file.
	 */
	public void addSkier(final Skier skier) throws JAXBException, IOException;
}
