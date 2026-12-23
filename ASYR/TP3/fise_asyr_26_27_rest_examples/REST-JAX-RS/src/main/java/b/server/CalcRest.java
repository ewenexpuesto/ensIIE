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

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * the server calculator.
 */
@Path("/calc")
public class CalcRest {
	/**
	 * the operation {@code add}.
	 * 
	 * @param a
	 *            the first operand.
	 * @param b
	 *            the second operand.
	 * @return the computed value as plain text.
	 */
	@GET
	@Path("/add")
	@Produces(MediaType.TEXT_PLAIN)
	public String addPlainText(@QueryParam("a") final double a, @QueryParam("b") final double b) {
		return (a + b) + "";
	}

	/**
	 * the operation {@code sub}.
	 * 
	 * @param a
	 *            the first operand.
	 * @param b
	 *            the second operand.
	 * @return the computed value as plain text.
	 */
	@GET
	@Path("/sub")
	@Produces(MediaType.TEXT_PLAIN)
	public String subPlainText(@QueryParam("a") final double a, @QueryParam("b") final double b) {
		return (a - b) + "";
	}

	/**
	 * the operation {@code add}.
	 * 
	 * @param a
	 *            the first operand.
	 * @param b
	 *            the second operand.
	 * @return the computed value as XML document.
	 */
	@GET
	@Path("/add")
	@Produces(MediaType.TEXT_XML)
	public String add(@QueryParam("a") final double a, @QueryParam("b") final double b) {
		return "<?xml version=\"1.0\"?>" + "<result>" + (a + b) + "</result>";
	}

	/**
	 * the operation {@code sub}.
	 * 
	 * @param a
	 *            the first operand.
	 * @param b
	 *            the second operand.
	 * @return the computed value as XML document.
	 */
	@GET
	@Path("/sub")
	@Produces(MediaType.TEXT_XML)
	public String sub(@QueryParam("a") final double a, @QueryParam("b") final double b) {
		return "<?xml version=\"1.0\"?>" + "<result>" + (a - b) + "</result>";
	}
}
