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

package enterprise.hello_stateless_ejb;

import jakarta.ejb.Stateless;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.AsyncResult;
import java.util.concurrent.Future;
import java.util.Date;

import enterprise.hello_stateless_api.HelloStateless;

/**
 * the session bean.
 */
@Stateless
public class HelloStatelessBean implements HelloStateless {
	/**
	 * the message.
	 */
	public static final  String HELLO = "hello, world!\n";

	/**
	 * the implementation of the synchronous method of the API.
	 * 
	 * @return the message.
	 */
	public String hello() {
		return HELLO;
	}

	@Override
	@Asynchronous
	public Future<String> asynchronousHello(final String name) {
	    System.out.println(new Date().toString() + " - Begin asynchronous Hello " + name);
	    final long duration = 5 * 1000;
	    try {
		Thread.sleep(duration);
	    } catch (Exception e) {
		e.printStackTrace();
	    }
	    System.out.println(new Date().toString() + " - End asynchronous Hello " + name);
	    return new AsyncResult<String>("AsynchronousHello " + name);
	}
}
