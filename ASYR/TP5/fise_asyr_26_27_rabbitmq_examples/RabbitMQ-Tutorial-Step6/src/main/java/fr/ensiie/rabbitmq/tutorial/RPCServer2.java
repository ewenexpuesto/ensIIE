package fr.ensiie.rabbitmq.tutorial;

import java.io.IOException;
import java.net.ConnectException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.StringRpcServer;

/**
 * The RPC server.
 */
public final class RPCServer2 implements Runnable {
	/**
	 * the name of the exchange.
	 */
	public static final String EXCHANGE_NAME = "rpc";
	/**
	 * the binding key of the RPC server for receiving the RPC calls.
	 */
	public static final String BINDING_KEY = "rpc";
	/**
	 * the connection to the RabbitMQ broker.
	 */
	private Connection connection;
	/**
	 * the channel for consuming and producing.
	 */
	private Channel channel;
	/**
	 * the RabbitMQ RPC server that receives string calls.
	 */
	private StringRpcServer rpcServer;

	/**
	 * default constructor of the RPC server.
	 * 
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public RPCServer2() throws IOException, TimeoutException {
		ConnectionFactory factory = new ConnectionFactory();
		factory.setHost("localhost");
		int retries = 0;
		while (connection == null) {
			try {
				connection = factory.newConnection();
			} catch (ConnectException ex) {
				System.err.println("Something went wrong trying to connect to the broker. Trying again after "
						+ RPCClient2.WAIT_BEFORE_RETRYING + " seconds.");
				try {
					TimeUnit.SECONDS.sleep(RPCClient2.WAIT_BEFORE_RETRYING);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				if (retries == RPCClient2.MAX_RETRIES) {
					System.err.println(
							"No connection to the broker after " + RPCClient2.MAX_RETRIES + " retries. Give up.");
					System.exit(1);
				}
				retries++;
			}
		}
		channel = connection.createChannel();
		channel.exchangeDeclare(EXCHANGE_NAME, "direct");
		String queueName = channel.queueDeclare().getQueue();
		channel.queueBind(queueName, EXCHANGE_NAME, BINDING_KEY);
		System.out.println(" [x] RPCServer2 is awaiting RPC requests");
		rpcServer = new StringRpcServer(channel, queueName) {
			@Override
			public String handleStringCall(final String request) {
				String response = "";
				try {
					int n = Integer.parseInt(request);
					response += RPCServer2.fib(n);
					System.out.println(" [.] RPCServer2 received call fib(" + request + ") = " + response);
				} catch (RuntimeException e) {
					System.out.println(" [.] " + e.toString());
				}
				return response;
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

	@Override
	public void run() {
		try {
			rpcServer.mainloop();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * closes the channel and the connection with the broker.
	 * 
	 * @throws IOException      communication problem.
	 * @throws TimeoutException broker to long to communicate with.
	 */
	public void close() throws IOException, TimeoutException {
		if (rpcServer != null) {
			rpcServer.terminateMainloop();
			rpcServer.close();
		}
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
		RPCServer2 rpcServer = new RPCServer2();
		rpcServer.run();
	}
}
