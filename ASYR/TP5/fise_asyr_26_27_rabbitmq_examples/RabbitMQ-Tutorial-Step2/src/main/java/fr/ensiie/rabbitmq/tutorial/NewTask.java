package fr.ensiie.rabbitmq.tutorial;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.MessageProperties;

/**
 * The producer/sender.
 */
public class NewTask {
	/**
	 * the name of the queue.
	 */
	public static final String TASK_QUEUE_NAME = "task_queue";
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
	 * the message to publish.
	 */
	private String message;

	/**
	 * default constructor of the producer.
	 * 
	 * @param message the message to produce.
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public NewTask(final String message) throws IOException, TimeoutException {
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
		channel.queueDeclare(TASK_QUEUE_NAME, true, false, false, null);
		this.message = message;
	}

	/**
	 * publishes a message.
	 * 
	 * @throws IOException communication problem with the broker.
	 */
	public void publish() throws IOException {
		channel.basicPublish("", TASK_QUEUE_NAME, MessageProperties.PERSISTENT_TEXT_PLAIN,
				message.getBytes(StandardCharsets.UTF_8));
		System.out.println(" [x] Sent '" + message + "'");
	}

	/**
	 * closes the channel and the connection with the broker.
	 * 
	 * @throws IOException      communication problem.
	 * @throws TimeoutException broker to long to communicate with.
	 */
	public void close() throws IOException, TimeoutException {
		if (channel != null) {
			channel.close();
		}
		if (connection != null) {
			connection.close();
		}
	}

	/**
	 * the main method of the example.
	 * 
	 * @param argv there is no command line arguments.
	 * @throws Exception communication problem with the broker.
	 */
	public static void main(final String[] argv) throws Exception {
		String message = Arrays.asList(argv).stream().collect(Collectors.joining(" "));
		NewTask newTask = new NewTask(message);
		newTask.publish();
		newTask.close();
	}
}
