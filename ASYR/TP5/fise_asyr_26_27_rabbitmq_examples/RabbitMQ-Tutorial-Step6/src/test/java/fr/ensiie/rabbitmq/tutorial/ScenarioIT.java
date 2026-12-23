// CHECKSTYLE:OFF
package fr.ensiie.rabbitmq.tutorial;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Test;

import com.rabbitmq.http.client.Client;
import com.rabbitmq.http.client.ClientParameters;

public class ScenarioIT {
	
	private static Client c;
	
	@BeforeClass
	public static void setUp() throws IOException, InterruptedException, URISyntaxException {
		Runtime r = Runtime.getRuntime();
		Process wc = r.exec("netstat -nlp | grep \"5672\"");
		wc.waitFor();
		BufferedReader b = new BufferedReader(new InputStreamReader(wc.getInputStream()));
		String line = "";
		while ((line = b.readLine()) != null) {
			if (line.contains("15672")) {
				System.out.println("Warning: Already a RabbitMQ server on address 5672 =>  stop it");
				new ProcessBuilder("docker", "stop", "rabbitmq").inheritIO().start().waitFor();
				new ProcessBuilder("docker", "rm", "rabbitmq").inheritIO().start().waitFor();
                                break;
			}
		}
		Thread.sleep(1000);
		new ProcessBuilder("docker", "run", "-itd", "--name", "rabbitmq", "-p", "5672:5672", "-p", "15672:15672",
				"rabbitmq:4.0.0-management").inheritIO().start().waitFor();
		Thread.sleep(10000);
		c = new Client(new ClientParameters().url("http://127.0.0.1:15672/api/").username("guest").password("guest"));
		Thread.sleep(1000);
	}
	
	@Test
	public void test() throws IOException, TimeoutException, InterruptedException, ExecutionException {
		new ProcessBuilder("docker", "exec", "rabbitmq", "rabbitmqctl", "list_queues").inheritIO().start().waitFor();
		RPCServer rpcServer = new RPCServer();
		Assert.assertNotNull(c.getQueues().stream().filter(q -> q.getName().equals(RPCServer.RPC_QUEUE_NAME)));
		RPCClient rpcClient1 = new RPCClient();
		rpcServer.consume();
		Assert.assertEquals("0",rpcClient1.call("0"));
		RPCClient rpcClient2 = new RPCClient();
		Assert.assertEquals("1", rpcClient2.call("1"));
		RPCClient rpcClient3 = new RPCClient();
		Assert.assertEquals("1", rpcClient3.call("2"));
		RPCClient rpcClient4 = new RPCClient();
		Assert.assertEquals("2", rpcClient4.call("3"));
		RPCClient rpcClient5 = new RPCClient();
		Assert.assertEquals("3", rpcClient5.call("4"));
		RPCClient rpcClient6 = new RPCClient();
		Assert.assertEquals("5", rpcClient6.call("5"));
		RPCClient rpcClient7 = new RPCClient();
		Assert.assertEquals("8", rpcClient7.call("6"));
		Thread.sleep(5000); // wait for consume to read the message
		rpcServer.close();
		rpcClient1.close();
		rpcClient2.close();
		rpcClient3.close();
		rpcClient4.close();
		rpcClient5.close();
		rpcClient6.close();
		rpcClient7.close();
		new ProcessBuilder("docker", "exec", "rabbitmq", "rabbitmqctl", "list_queues").inheritIO().start().waitFor();
	}
	
	@AfterClass
	public static void tearDown() throws InterruptedException, IOException {
		new ProcessBuilder("docker", "stop", "rabbitmq").inheritIO().start().waitFor();
		new ProcessBuilder("docker", "rm", "rabbitmq").inheritIO().start().waitFor();
	}
}
