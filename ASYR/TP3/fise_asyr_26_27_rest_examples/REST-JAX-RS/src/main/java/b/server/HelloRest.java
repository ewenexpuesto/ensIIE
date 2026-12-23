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

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;

// Defined in jsr311
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;

/**
 * The hello REST server.
 */
@Path("/hello") // This is the base path, which can be extended at the method level.
public class HelloRest {
	/**
	 * the hello world string.
	 */
	private static String fileName = "src/main/resources/Hello.bd";
	private static String msg;
	
	
	/**
	 * sets the {@code msg}.
	 * 
	 * @param msg
	 *            the new value
	 * @throws IOException 
	 */
	public static void setMsg(final String msg) throws IOException {
		HelloRest.readHello(HelloRest.fileName);
		HelloRest.msg = msg;
		HelloRest.saveHello(HelloRest.fileName);
	}

	/**
	 * reads the message.
	 * 
	 * @return the hello world message as plain text.
	 * @throws IOException 
	 */
	@GET
	@Produces("text/plain")
	public String read() throws IOException {
		HelloRest.readHello(HelloRest.fileName);
		return msg;
	}

	/**
	 * reads the message.
	 * 
	 * @return the message.
	 * @throws IOException 
	 */
	@GET
	@Produces("text/html")
	public String readHTML() throws IOException {
		HelloRest.readHello(HelloRest.fileName);		
		return "<html><body>" + msg + "</body></html>";
	}

	/**
	 * reads the message.
	 * 
	 * @param cus
	 *            the customised message that is added to personalise.
	 * @return the hello world message formatted with personalisation and as plain
	 *         text.
	 * @throws IOException 
	 */
	@GET
	@Produces("text/plain")
	@Path("/{extra}") // http:..../hello/xxx
	public String personalizedRead(@PathParam("extra") final String cus) throws IOException {
		HelloRest.readHello(HelloRest.fileName);		
		return HelloRest.msg + ": "+cus;
	}

	/**
	 * replaces and reads the message.
	 * 
	 * @param newMsg
	 *            the new message.
	 * @return the message read as plain text.
	 * @throws IOException 
	 */
	@GET
	@Produces("text/plain")
	@Path("replaceby") // http:..../hello/replace?newmsg=xxx
	public String replaceBy(@QueryParam("newmsg") final String newMsg) throws IOException {
		System.out.println("replaceBy new_msg=" + newMsg);
		HelloRest.msg = newMsg;
		HelloRest.saveHello(HelloRest.fileName);
		return HelloRest.msg;
	}

   /**
    * replaces the message.
    * 
    * @param newMsg
    *            the new message.
 * @throws IOException 
    */
   @PUT
   @Consumes("text/plain")
   @Path("replace")
   public void replace(final String newMsg) throws IOException {
	   System.out.println("replace new_msg=" + newMsg);
	   HelloRest.msg = newMsg;
	   HelloRest.saveHello(HelloRest.fileName);
   }

	/**
	 * resets the message to empty string.
	 * @throws IOException 
	 */
	@DELETE
	@Path("/delete")
	public void delete() throws IOException {
		HelloRest.msg = "";
		HelloRest.saveHello(HelloRest.fileName);
		System.out.println("Message deleted.\n");
	}
	private static void saveHello(final String fileName) throws IOException {
		PrintWriter writer = new PrintWriter(fileName);
		writer.write(HelloRest.msg);
		writer.close();
	}
	private static void readHello(final String fileName) throws IOException {
        BufferedReader reader;
        reader = new BufferedReader(
                new FileReader(fileName));
        HelloRest.msg = reader.readLine();
        System.out.println("readHello :"+HelloRest.msg); 
        reader.close();
    }
	
}
