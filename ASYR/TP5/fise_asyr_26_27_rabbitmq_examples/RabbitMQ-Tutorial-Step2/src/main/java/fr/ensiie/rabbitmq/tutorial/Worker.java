package fr.ensiie.rabbitmq.tutorial;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import org.apache.commons.lang3.StringUtils;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Consumer;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;

/**
 * The consumer/receiver.
 */
public class Worker {
	/**
	 * the connection to the RabbitMQ broker.
	 */
	private Connection connection;
	/**
	 * the channel for consuming.
	 */
	private Channel channel;
	/**
	 * the consumer thread.
	 */
	private Consumer consumer;
	/**
	 * the name of the worker.
	 */
	@SuppressWarnings("unused")
	private String workerName;
	/**
	 * the duration of the work. The attribute is shared when testing with JUnit.
	 * Then, the easiest way to obtain atomicity is to use an atomic integer.
	 */
	private static AtomicInteger durationWork = new AtomicInteger(0);
	/**
	 * the integer indicating the work done. The attribute is shared when testing
	 * with JUnit. Then, the easiest way to obtain atomicity is to use an atomic
	 * integer.
	 */
	private static AtomicInteger workDone = new AtomicInteger(0);

	/**
	 * the default constructor.
	 * 
	 * @param workerName the name of the worker.
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public Worker(final String workerName) throws IOException, TimeoutException {
		if (workerName == null || workerName.isEmpty()) {
			throw new IllegalArgumentException("the name of the worker cannot be null or empty");
		}
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		int retries = 0;
		while (connection == null) {
			try {
				connection = factory.newConnection();
			} catch (ConnectException ex) {
				System.err.println("Something went wrong trying to connect to the broker. Trying again after "
						+ NewTask.WAIT_BEFORE_RETRYING + " seconds.");
				try {
					TimeUnit.SECONDS.sleep(NewTask.WAIT_BEFORE_RETRYING);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				if (retries == NewTask.MAX_RETRIES) {
					System.err
							.println("No connection to the broker after " + NewTask.MAX_RETRIES + " retries. Give up.");
					System.exit(1);
				}
				retries++;
			}
		}
		channel = connection.createChannel();
		channel.queueDeclare(NewTask.TASK_QUEUE_NAME, true, false, false, null);
		System.out.println(" [*] Worker " + workerName + " is waiting for messages. To exit press CTRL+C");
		channel.basicQos(1);
		consumer = new DefaultConsumer(channel) {
			@Override
			public void handleDelivery(final String consumerTag, final Envelope envelope,
					final AMQP.BasicProperties properties, final byte[] body) throws IOException {
				String message = new String(body, StandardCharsets.UTF_8);
				System.out.println(" [x] Worker " + workerName + " received '" + message + "'");
				try {
					int duration = StringUtils.countMatches(message, ".");
					final long ms = 1000;
					System.out.println(" [x] Worker " + workerName + " starts working at " + Instant.now());
					Thread.sleep(duration * ms);
					System.out.println(" [x] Worker " + workerName + " ends working at " + Instant.now());
					durationWork.addAndGet(duration);
				} catch (InterruptedException ex) {
					Thread.currentThread().interrupt();
				}
				workDone.incrementAndGet();
				channel.basicAck(envelope.getDeliveryTag(), false);
			}
		};

	}

	/**
	 * starts consuming and consume.
	 * 
	 * @return the AMQP response.
	 * @throws IOException communication problem with the broker.
	 */
	public String consume() throws IOException {
		return channel.basicConsume(NewTask.TASK_QUEUE_NAME, false, consumer);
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
	 * gets the duration. The method is not synchronised since the integer is
	 * atomic.
	 * 
	 * @return the duration.
	 */
	public static int getDurationWork() {
		return durationWork.get();
	}

	/**
	 * gets the work done. The method is not synchronised since the integer is
	 * atomic.
	 * 
	 * @return the work done.
	 */
	public static int getWorkDone() {
		return workDone.get();
	}

	/**
	 * the main method of the example.
	 * 
	 * @param argv there is no command line arguments.
	 * @throws Exception communication problem with the broker.
	 */
	public static void main(final String[] argv) throws Exception {
		Worker worker = new Worker(argv[0]);
		worker.consume();
		// no call to close() in the main
	}
}
