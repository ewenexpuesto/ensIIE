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

package vlibtour.vlibtour_tourist_application.group_communication_proxy;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Consumer;

/**
 * The AMQP/RabbitMQ Proxy (for clients) of the VLibTour Group Communication
 * System.
 * 
 */
public class VLibTourGroupCommunicationSystemProxy {
	/**
	 * the name of the exchange.
	 */
	public String EXCHANGE_NAME;
	/**
	 * the number of connection retries.
	 */
	public static final int MAX_RETRIES = 30;
	/**
	 * the waiting time between to connection tentatives.
	 */
	public static final long WAIT_BEFORE_RETRYING = 2;
	/**
	 * the connection to the RabbitMQ broker.
	 */
	private Connection connection;
	/**
	 * the channel for producing.
	 */
	private Channel channel;
	/**
	 * the routing key for producing.
	 */
	private String routingKey;
	/**
	 * the message to produce.
	 */
	private String message;

    private Consumer consumer;
    private String queueName;
    private String userId;

    // the arguments of the constructor of VLibTourGroupCommunicationSystemProxy are the identifiers of the group, the tour, and the user. The constructor is responsible for instanciating a connection factory, opening a new connection to the RabbitMQ broker, creating a channel, and creating some of the AMQP entities of the architecture (exchange, etc.)
    public VLibTourGroupCommunicationSystemProxy(String groupId, String tourId, String userId, String routingKey,
            String message) throws IOException, TimeoutException {
        int retries = 0;
        /*
        * The name of the exchange is for instance computed as the concatenation of the identifier of the group
        * (in the script that run our demonstrator, the identifier of the group is "Dalton") and the identifier of
        * the user that creates the group—i.e. the first tourist application that initiates the visit. In the figure,
        * user1 has created the group.
        */
        this.EXCHANGE_NAME = groupId + "." + tourId + "." + userId;
        //The name of a queue is for instance computed as the concatenation of the identifier of the tour (in
        //the script that run our demonstrator, the identifier of the group is "ParisBigTour") with the identifier
        //of the tourist application, i.e. user name, that is bound to the queue.
        this.queueName = tourId + "." + userId;
        this.userId = userId;
        ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		while (connection == null) {
			try {
				connection = factory.newConnection();
			} catch (ConnectException ex) {
				System.err.println("Something went wrong trying to connect to the broker. Trying again after "
						+ WAIT_BEFORE_RETRYING + " seconds.");
				try {
					TimeUnit.SECONDS.sleep(WAIT_BEFORE_RETRYING);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				if (retries == MAX_RETRIES) {
					System.err.println("No connection to the broker after " + MAX_RETRIES + " retries. Give up.");
					System.exit(1);
				}
				retries++;
			}
		}
		channel = connection.createChannel();
		channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.TOPIC);
		this.routingKey = routingKey;
		this.message = message;
    }


    // A method publish is responsible for publishing a message with a given routing key. A client can use this method to publish for instance their location to the group.
	/**
	 * publishes a message.
	 * 
	 * @throws IOException communication problem with the broker.
	 */
	public void publish() throws IOException {
		channel.basicPublish(EXCHANGE_NAME, this.routingKey, null, this.message.getBytes(StandardCharsets.UTF_8));
		System.out.println(" [x] Sent '" + this.routingKey + "':'" + this.message + "'");
	}


    // A method setConsumer(Consumer consumer [...]) is responsible for setting a DefaultConsumer. 
    // The prototype of setConsumer indicates that the con
	// sumer is created before the call to this method. 
    // Practically, the integration test class or the tourist application class that use the proxy will (1) instanciate the proxy, 
    // (2) create the consumer and implement the method Consumer : :handleDelivery to consume for instance the positions of the other members of the group, 
    // and (3) set the consumer in the proxy by calling setConsumer. 
    // You should adapt the prototype of methodsetConsumer : for instance, the queue and the bindings are either created in the constructor of the proxy or in method setConsumer, and if they are created in method setConsumer then you should provide the name of the queue and the bindings as arguments.
    /**
     * Sets the consumer for the group communication system.
     * 
     * @param consumer the consumer to set
     * @param source the source of the message
     * @param addressee the addressee of the message
     * @param type the type of the message
     * @throws IOException communication problem with the broker.
     */
    public void setConsumer(Consumer consumer, String source, String addressee, String type) throws IOException {
        this.consumer = consumer;
        channel.queueDeclare(queueName, false, false, true, null);
        // We propose to structure the name of the binding and routing keys with the name of the source as the first word, the name of the addressee ("all" for broadcasting) as the second word. 
        // Another word can be added for instance to distinguish the "type" of the content (let us imagine that the group communication system can be further used for broadcasting chating, etc.). 
        // This choice will allow you to send unicast message and broadcast messages, and to differentiate the data sent in different message types.
        channel.queueBind(this.queueName, EXCHANGE_NAME, source + "." + addressee + "." + type);
    }


    // A method startConsumption launches the consumption of messages by calling Channel : :basicConsume on the channel to the RabbitMQ broker. The thread of the consumer that is set with setConsumer is started. A notification leads to the call of the Consumer : :handleDelivery method of the consumer.
    /**
     * Starts the consumption of messages.
     * 
     * @throws IOException communication problem with the broker.
     */
    public void startConsumption() throws IOException {
        channel.basicConsume(this.queueName, true, consumer); // abonnement du consumer avec autoAck is set to true
    }


    // A method close is responsible for closing the channel and the connection to the broker.
    /**
	 * closes the channel and the connection with the broker.
	 * 
	 * @throws IOException      communication problem.
	 * @throws TimeoutException broker to long to communicate with.
	 */
	public void close() throws IOException, TimeoutException {
		channel.close();
		connection.close();
	}
}
