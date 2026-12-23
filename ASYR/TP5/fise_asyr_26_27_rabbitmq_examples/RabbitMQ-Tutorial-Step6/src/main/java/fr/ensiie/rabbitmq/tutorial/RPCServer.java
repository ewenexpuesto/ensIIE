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
 * The RPC server.
 */
public class RPCServer {
	/**
	 * the name of the queue for the RPC.
	 */
	public static final String RPC_QUEUE_NAME = "rpc_queue";
	/**
	 * the connection to the RabbitMQ broker.
	 */
	private Connection connection;
	/**
	 * the channel for consuming and producing.
	 */
	private Channel channel;
	/**
	 * the consumer thread.
	 */
	private Consumer consumer;

	/**
	 * default constructor of the RPC server.
	 * 
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public RPCServer() throws IOException, TimeoutException {
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		int retries = 0;
		while (connection == null) {
			try {
				connection = factory.newConnection();
			} catch (ConnectException ex) {
				System.err.println("Something went wrong trying to connect to the broker. Trying again after "
						+ RPCClient.WAIT_BEFORE_RETRYING + " seconds.");
				try {
					TimeUnit.SECONDS.sleep(RPCClient.WAIT_BEFORE_RETRYING);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				if (retries == RPCClient.MAX_RETRIES) {
					System.err.println(
							"No connection to the broker after " + RPCClient.MAX_RETRIES + " retries. Give up.");
					System.exit(1);
				}
				retries++;
			}
		}
		channel = connection.createChannel();
		channel.queueDeclare(RPC_QUEUE_NAME, false, false, false, null);
		channel.basicQos(1);
		System.out.println(" [x] RPCServer is awaiting RPC requests");
		consumer = new DefaultConsumer(channel) {
			@Override
			public void handleDelivery(final String consumerTag, final Envelope envelope,
					final AMQP.BasicProperties properties, final byte[] body) throws IOException {
				AMQP.BasicProperties replyProps = new AMQP.BasicProperties.Builder()
						.correlationId(properties.getCorrelationId()).build();
				String response = "";
				try {
					String message = new String(body, StandardCharsets.UTF_8);
					int n = Integer.parseInt(message);
					response += RPCServer.fib(n);
					System.out.println(" [.] RPCServer received call fib(" + message + ") = " + response);
				} catch (RuntimeException e) {
					System.out.println(" [.] " + e.toString());
				} finally {
					channel.basicPublish("", properties.getReplyTo(), replyProps,
							response.getBytes(StandardCharsets.UTF_8));
					channel.basicAck(envelope.getDeliveryTag(), false);
				}
			}
		};
	}

	/**
	 * computes the Fibonacci number for the given number.
	 * 
	 * @param n the number.
	 * @return the Fibonacci number.
	 */
	private static int fib(final int n) {
		if (n == 0) {
			return 0;
		}
		if (n == 1) {
			return 1;
		}
		return fib(n - 1) + fib(n - 2);
	}

	/**
	 * starts consuming and consume.
	 * 
	 * @return the AMQP response.
	 * @throws IOException communication problem with the broker.
	 */
	public String consume() throws IOException {
		return channel.basicConsume(RPC_QUEUE_NAME, false, consumer);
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
		RPCServer rpcServer = new RPCServer();
		rpcServer.consume();
	}
}
