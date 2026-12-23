package fr.ensiie.rabbitmq.tutorial;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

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
public class Recv {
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
	 * the message received.
	 */
	private String msgReceived;

	/**
	 * the default constructor.
	 * 
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public Recv() throws IOException, TimeoutException {
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		// factory.setPort(Integer.valueOf(System.getenv().get("RABBITMQ_NODE_PORT")));
		int retries = 0;
		while (connection == null) {
			try {
				connection = factory.newConnection();
			} catch (ConnectException ex) {
				System.err.println("Something went wrong trying to connect to the broker. Trying again after "
						+ Send.WAIT_BEFORE_RETRYING + " seconds.");
				try {
					TimeUnit.SECONDS.sleep(Send.WAIT_BEFORE_RETRYING);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				if (retries == Send.MAX_RETRIES) {
					System.err.println("No connection to the broker after " + Send.MAX_RETRIES + " retries. Give up.");
					System.exit(1);
				}
				retries++;
			}
		}
		channel = connection.createChannel();
		channel.queueDeclare(Send.QUEUE_NAME, false, false, false, null);
		System.out.println(" [*] Waiting for messages. To exit press CTRL+C");
		consumer = new DefaultConsumer(channel) {
			@Override
			public void handleDelivery(final String consumerTag, final Envelope envelope,
					final AMQP.BasicProperties properties, final byte[] body) throws IOException {
				setMsgReceived(new String(body, StandardCharsets.UTF_8));
				System.out.println(" [x] Received '" + msgReceived + "'");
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
		return channel.basicConsume(Send.QUEUE_NAME, true, consumer); // a thread of the executor service of the channel
	}

	/**
	 * gets the message received.
	 * 
	 * @return the message.
	 */
	public synchronized String getMsgReceived() {
		return msgReceived;
	}

	/**
	 * sets the message received.
	 * 
	 * @param msgReceived the new value.
	 */
	public synchronized void setMsgReceived(final String msgReceived) {
		this.msgReceived = msgReceived;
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
		Recv recv = new Recv();
		recv.consume();
		// no call to close() in the main
	}
}
