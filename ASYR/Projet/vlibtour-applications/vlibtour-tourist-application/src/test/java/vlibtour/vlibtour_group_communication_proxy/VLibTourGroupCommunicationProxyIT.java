// CHECKSTYLE:OFF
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
package vlibtour.vlibtour_group_communication_proxy;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.http.client.Client;
import com.rabbitmq.http.client.ClientParameters;

import vlibtour.vlibtour_lobby_room_api.InAMQPPartException;
import vlibtour.vlibtour_tourist_application.group_communication_proxy.VLibTourGroupCommunicationSystemProxy;

class VLibTourGroupCommunicationProxyIT {

	//@SuppressWarnings("unused")
	private static Client c;
	private static VLibTourGroupCommunicationSystemProxy proxy;

	@BeforeAll
	static void setUp() throws MalformedURLException, URISyntaxException, InterruptedException, IOException,
			TimeoutException {
		// this is an integration test that assumes that
		// (1) the rabbitmq broker is already running with exchange "lobby-room"
		// (2) the lobby-room server is already started, connected to the same exchange,
		// and ready to receive messages
		c = new Client(new ClientParameters().url("http://127.0.0.1:15672/api/").username("guest").password("guest"));
		
		Thread.sleep(1000);
		proxy = new VLibTourGroupCommunicationSystemProxy("group-it", "tour-it", "user-it", "source-it.addressee-it.message-it", "message-it");
	}

	@Test
	void test() throws IOException, TimeoutException, InterruptedException, ExecutionException, InAMQPPartException {
		Assertions.assertDoesNotThrow(() -> proxy.publish());
	}

	@Test
	void testConstructor() {
		Assertions.assertEquals("group-it.tour-it.user-it", proxy.EXCHANGE_NAME);
	}

	@Test
	void testSetConsumer() throws IOException, TimeoutException {
		Assertions.assertDoesNotThrow(() -> proxy.setConsumer(new DefaultConsumer(null), "source-it", "addressee-it", "message-it"));
	}

	@Test
	void testStartConsumption() throws IOException, TimeoutException {
		proxy.setConsumer(new DefaultConsumer(null), "source-it", "addressee-it", "message-it");
		proxy.startConsumption();
	}

	@Test
	void testClose() throws IOException, TimeoutException {
		VLibTourGroupCommunicationSystemProxy proxyToClose = new VLibTourGroupCommunicationSystemProxy("close-group", "close-tour", "close-user", "source.addressee.type", "message");
		Assertions.assertDoesNotThrow(() -> proxyToClose.close());
	}

	@AfterAll
	static void tearDown() throws IOException, TimeoutException {
		// since the rabbitmq container is not started in method @BeforeClass,
		// it is not stopped and removed here
		if (proxy != null) {
			proxy.close();
		}
	}
}
