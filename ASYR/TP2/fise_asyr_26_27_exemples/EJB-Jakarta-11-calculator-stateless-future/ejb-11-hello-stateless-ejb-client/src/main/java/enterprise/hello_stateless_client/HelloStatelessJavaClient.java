/*
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS HEADER.
 *
 * Copyright (c) 1997-2013 Oracle and/or its affiliates. All rights reserved.
 *
 * The contents of this file are subject to the terms of either the GNU
 * General Public License Version 2 only ("GPL") or the Common Development
 * and Distribution License("CDDL") (collectively, the "License").  You
 * may not use this file except in compliance with the License.  You can
 * obtain a copy of the License at
 * https://glassfish.dev.java.net/public/CDDL+GPL_1_1.html
 * or packager/legal/LICENSE.txt.  See the License for the specific
 * language governing permissions and limitations under the License.
 *
 * When distributing the software, include this License Header Notice in each
 * file and include the License file at packager/legal/LICENSE.txt.
 *
 * GPL Classpath Exception:
 * Oracle designates this particular file as subject to the "Classpath"
 * exception as provided by Oracle in the GPL Version 2 section of the License
 * file that accompanied this code.
 *
 * Modifications:
 * If applicable, add the following below the License Header, with the fields
 * enclosed by brackets [] replaced by your own identifying information:
 * "Portions Copyright [year] [name of copyright owner]"
 *
 * Contributor(s):
 * If you wish your version of this file to be governed by only the CDDL or
 * only the GPL Version 2, indicate your decision by adding "[Contributor]
 * elects to include this software in this distribution under the [CDDL or GPL
 * Version 2] license."  If you don't indicate a single choice of license, a
 * recipient has the option to distribute your version of this file under
 * either the CDDL, the GPL Version 2 or to extend the choice of license to
 * its licensees as provided above.  However, if you add GPL Version 2 code
 * and therefore, elected the GPL Version 2 license, then the option applies
 * only if the new code is made subject to such option by the copyright
 * holder.
 */

package enterprise.hello_stateless_client;

import java.util.Date;
import java.util.concurrent.Future;

import javax.naming.InitialContext;

import enterprise.hello_stateless_api.HelloStateless;

/**
 * The client application.
 */
public final class HelloStatelessJavaClient {
	/**
	 * constant waiting time in ms.
	 */	
	public static final  int WAITINGTIME = 1000;
	/**
	 * private client to avoid instantiation.
	 */
	private HelloStatelessJavaClient() {
	}

	/**
	 * The main of the client.
	 * 
	 * @param args
	 *            there is no command line arguments.
	 */
	public static void main(final String[] args) {
			
		try {
			InitialContext ic = new InitialContext();
			HelloStateless sless = (HelloStateless) ic.lookup("enterprise.hello_stateless_api.HelloStateless");

            System.out.println(new Date().toString() + " - Begin - Synchronous hello");
            System.out.println("Addition : " + sless.add(1.0, 2.0));
            System.out.println("Subtraction : " + sless.substract(5.0, 3.0));
            System.out.println("Multiplication : " + sless.multiply(2.0, 3.0));
            System.out.println("Division : " + sless.divide(10.0, 2.0));
            System.out.println(new Date().toString() + " - End   - Synchronous hello - Almost Instantaneous !!!");

    		System.out.println("And in the future ?");
    		
    		Future<Double> future = sless.asynchronousAdd(1.0, 2.0);
			Future<Double> future2 = sless.asynchronousSubstract(5.0, 3.0);
			Future<Double> future3 = sless.asynchronousMultiply(2.0, 3.0);
			Future<Double> future4 = sless.asynchronousDivide(10.0, 2.0);

    		while (!future.isDone()) {
    			Thread.sleep(WAITINGTIME);
    			System.out.println(new Date().toString() + " - I'll check again later...");
    		}

    		System.out.println(new Date().toString() + " - result : " + future.get());

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
