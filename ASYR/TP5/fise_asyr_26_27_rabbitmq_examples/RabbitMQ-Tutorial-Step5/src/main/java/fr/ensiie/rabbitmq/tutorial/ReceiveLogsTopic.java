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
public class ReceiveLogsTopic {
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
	 * a counter to build the identity of the consumers as integers.
	 */
	private static int c = 0;
	/**
	 * the identifier of this consumer.
	 */
	private int me;

	/**
	 * constructs a consumer that will receive log messages from several binding
	 * keys.
	 * <p>
	 * The method
	 * {@link DefaultConsumer#handleDelivery(String, Envelope, com.rabbitmq.client.AMQP.BasicProperties, byte[])}
	 * is called when consuming.
	 * 
	 * @param args the name of the consumer, and then the collection of binding
	 *             keys.
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public ReceiveLogsTopic(final String[] args) throws IOException, TimeoutException {
		if (args.length < 2) {
			System.err.println("Usage: ReceiveLogsDirect consumerName [info] [warning] [error]");
			System.exit(1);
		}
		if (args[0].isEmpty()) {
			throw new IllegalArgumentException("the name of the consumer cannot be empty");
		}
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		int retries = 0;
		while (connection == null) {
			try {
				connection = factory.newConnection();
			} catch (ConnectException ex) {
				System.err.println("Something went wrong trying to connect to the broker. Trying again after "
						+ EmitLogTopic.WAIT_BEFORE_RETRYING + " seconds.");
				try {
					TimeUnit.SECONDS.sleep(EmitLogTopic.WAIT_BEFORE_RETRYING);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				if (retries == EmitLogTopic.MAX_RETRIES) {
					System.err.println(
							"No connection to the broker after " + EmitLogTopic.MAX_RETRIES + " retries. Give up.");
					System.exit(1);
				}
				retries++;
			}
		}
		channel = connection.createChannel();
		channel.exchangeDeclare(EmitLogTopic.EXCHANGE_NAME, BuiltinExchangeType.TOPIC);
		queueName = channel.queueDeclare().getQueue();
		String[] bindingKeys = new String[args.length - 1];
		System.arraycopy(args, 1, bindingKeys, 0, bindingKeys.length);
		for (String bindingKey : bindingKeys) {
			System.out.println(" [x] Consumer " + args[0] + " binds queue " + queueName + " to exchange "
					+ EmitLogTopic.EXCHANGE_NAME + " with routing key " + bindingKey);
			channel.queueBind(queueName, EmitLogTopic.EXCHANGE_NAME, bindingKey);
		}
		me = c++;
		System.out.println(" [x] Consumer " + args[0] + " is waiting for messages. To exit press CTRL+C");
		consumer = new DefaultConsumer(channel) {
			@Override
			public void handleDelivery(final String consumerTag, final Envelope envelope,
					final AMQP.BasicProperties properties, final byte[] body) throws IOException {
				String message = new String(body, StandardCharsets.UTF_8);
				System.out.println(" [x] Consumer " + args[0] + " received '" + me + " " + envelope.getRoutingKey()
						+ "':'" + message + "'");
				nbMsgReceived++;
				totalNbMsgReceived.incrementAndGet();
			}
		};
	}

	/**
	 * starts consuming and consumes—i.e. calls
	 * {@link DefaultConsumer#handleDelivery(String, Envelope, com.rabbitmq.client.AMQP.BasicProperties, byte[])}.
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
	 * @param argv the command line arguments are the name of the consumer, and then
	 *             the binding keys of the queues for receiving log messages that
	 *             this consumer is accepting.
	 * @throws Exception communication problem with the broker.
	 */
	public static void main(final String[] argv) throws Exception {
		ReceiveLogsTopic receiveLogsTopic = new ReceiveLogsTopic(argv);
		receiveLogsTopic.consume();
		// no call to close() in the main
	}
}
