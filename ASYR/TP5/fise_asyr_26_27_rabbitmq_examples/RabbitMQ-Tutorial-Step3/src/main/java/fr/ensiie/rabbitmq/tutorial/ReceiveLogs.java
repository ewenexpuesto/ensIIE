package fr.ensiie.rabbitmq.tutorial;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.Consumer;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;

/**
 * The consumer/receiver.
 */
public class ReceiveLogs {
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
	 * the name of the queue.
	 */
	private String queueName;
	/**
	 * the number of messages that have been received by this consumer.
	 */
	private int nbMsgReceived = 0;
	/**
	 * the total number of messages that have been received by all the consumers.
	 * This attribute is shared by all the consumers when executed in JUnit tests.
	 * Then, this is an atomic integer.
	 */
	private static AtomicInteger totalNbMsgReceived = new AtomicInteger(0);

	/**
	 * the default constructor.
	 * 
	 * @param consumerName the name of the consumer.
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public ReceiveLogs(final String consumerName) throws IOException, TimeoutException {
		if (consumerName == null || consumerName.isEmpty()) {
			throw new IllegalArgumentException("the name of the consumer cannot be null or empty");
		}
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		connection = factory.newConnection();
		int retries = 0;
		while (connection == null) {
			try {
				connection = factory.newConnection();
			} catch (ConnectException ex) {
				System.err.println("Something went wrong trying to connect to the broker. Trying again after "
						+ EmitLog.WAIT_BEFORE_RETRYING + " seconds.");
				try {
					TimeUnit.SECONDS.sleep(EmitLog.WAIT_BEFORE_RETRYING);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				if (retries == EmitLog.MAX_RETRIES) {
					System.err
							.println("No connection to the broker after " + EmitLog.MAX_RETRIES + " retries. Give up.");
					System.exit(1);
				}
				retries++;
			}
		}
		channel = connection.createChannel();
		channel.exchangeDeclare(EmitLog.EXCHANGE_NAME, BuiltinExchangeType.FANOUT);
		queueName = channel.queueDeclare().getQueue();
		channel.queueBind(queueName, EmitLog.EXCHANGE_NAME, "");
		System.out.println(" [*] Consumer " + consumerName + " is waiting for messages. To exit press CTRL+C");
		consumer = new DefaultConsumer(channel) {
			@Override
			public void handleDelivery(final String consumerTag, final Envelope envelope,
					final AMQP.BasicProperties properties, final byte[] body) throws IOException {
				String message = new String(body, StandardCharsets.UTF_8);
				System.out.println(" [x] Consumer " + consumerName + " received '" + message + "'");
				nbMsgReceived++;
				totalNbMsgReceived.incrementAndGet();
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
		return channel.basicConsume(queueName, true, consumer);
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
	 * gets the number of messages received by this consumer.
	 * 
	 * @return the number of messages.
	 */
	public int getNbMsgReceived() {
		return nbMsgReceived;
	}

	/**
	 * gets the number of messages received by all the consumers. The method is not
	 * synchronised since the integer is atomic.
	 * 
	 * @return the total number of messages.
	 */
	public static int getNTotalbMsgReceived() {
		return totalNbMsgReceived.get();
	}

	/**
	 * the main method of the example.
	 * 
	 * @param argv there is no command line arguments.
	 * @throws Exception communication problem with the broker.
	 */
	public static void main(final String[] argv) throws Exception {
		ReceiveLogs receiveLogs = new ReceiveLogs(argv[0]);
		receiveLogs.consume();
		// no call to close() in the main
	}
}
