package fr.ensiie.rabbitmq.tutorial;

import java.io.IOException;
import java.net.ConnectException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.RpcClient;
import com.rabbitmq.client.ShutdownSignalException;

/**
 * The RPC client.
 */
public class RPCClient2 {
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
	 * the channel for producing and consuming.
	 */
	private Channel channel;
	/**
	 * the RabbitMQ RPC client.
	 */
	private RpcClient client;

	/**
	 * default constructor of the RPC client.
	 * 
	 * @throws IOException
	 *             the communication problems.
	 * @throws TimeoutException
	 *             broker to long to connect to.
	 */
	public RPCClient2() throws IOException, TimeoutException {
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
		client = new RpcClient(channel, RPCServer2.EXCHANGE_NAME, RPCServer2.BINDING_KEY);
	}

	/**
	 * calls the server.
	 * 
	 * @param message
	 *            the message of the call
	 * @return the reply
	 * @throws IOException
	 *             communication problem with the broker.
	 * @throws InterruptedException
	 *             the call has been interrupted, that is the thread of the RabbitMQ
	 *             RPC client consumer of the reply has been interrupted.
	 * @throws ShutdownSignalException
	 *             the connection has been shutdown in the RabbitMQ RPC client.
	 * @throws TimeoutException
	 *             broker to long to communicate with.
	 */
	public String call(final String message)
			throws IOException, InterruptedException, ShutdownSignalException, TimeoutException {
		System.out.println(" [x] RPCClient2 is requesting fib(" + message + ")");
		String result = new String(client.primitiveCall(message.getBytes()));
		System.out.println(" [.] RPCClient2 got '" + result + "'");
		return result;
	}

	/**
	 * closes the channel and the connection with the broker.
	 * 
	 * @throws IOException
	 *             communication problem.
	 * @throws TimeoutException
	 *             broker to long to communicate with.
	 */
	public void close() throws IOException, TimeoutException {
		client.close();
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
	 * @param argv
	 *            the command line argument is the message of the call.
	 * @throws Exception
	 *             communication problem with the broker.
	 */
	public static void main(final String[] argv) throws Exception {
		RPCClient2 rpcClient = new RPCClient2();
		rpcClient.call(argv[0]);
		rpcClient.close();
	}
}
