package fr.ensiie.rabbitmq.tutorial;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

/**
 * The producer/sender.
 */
public class EmitLogTopic {
	/**
	 * the name of the exchange.
	 */
	public static final String EXCHANGE_NAME = "topic_logs";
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

	/**
	 * constructs a producer that produces log messages with the given routing key.
	 * 
	 * @param routingKey the routing key.
	 * @param message    the log message.
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public EmitLogTopic(final String routingKey, final String message) throws IOException, TimeoutException {
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		int retries = 0;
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

	/**
	 * publishes a message.
	 * 
	 * @throws IOException communication problem with the broker.
	 */
	public void publish() throws IOException {
		channel.basicPublish(EXCHANGE_NAME, routingKey, null, message.getBytes(StandardCharsets.UTF_8));
		System.out.println(" [x] Sent '" + routingKey + "':'" + message + "'");
	}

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

	/**
	 * the main method of the example.
	 * 
	 * @param argv the command line arguments are the routing key and the log
	 *             message.
	 * @throws Exception communication problem with the broker.
	 */
	public static void main(final String[] argv) throws Exception {
		String routingKey = getRouting(argv);
		String message = getMessage(argv);
		EmitLogTopic emitLogTopic = new EmitLogTopic(routingKey, message);
		emitLogTopic.publish();
		emitLogTopic.close();
	}

	/**
	 * gets the routing key from the command line arguments.
	 * 
	 * @param strings the command line arguments.
	 * @return the routing key.
	 */
	private static String getRouting(final String[] strings) {
		if (strings.length < 1) {
			return "anonymous.info";
		}
		return strings[0];
	}

	/**
	 * gets the log message from the command line arguments.
	 * 
	 * @param strings the command line arguments.
	 * @return the log message.
	 */
	private static String getMessage(final String[] strings) {
		if (strings.length < 2) {
			return "Hello World!";
		}
		return Arrays.asList(strings).stream().skip(1).collect(Collectors.joining(" "));
	}
}
