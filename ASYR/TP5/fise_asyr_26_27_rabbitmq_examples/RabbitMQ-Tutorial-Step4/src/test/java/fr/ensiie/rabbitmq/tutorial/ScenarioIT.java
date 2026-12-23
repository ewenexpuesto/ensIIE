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
		ReceiveLogsDirect receiveLogsDirect1 = new ReceiveLogsDirect(new String[] { "ReceiveLogsDirect1", "error" });
		ReceiveLogsDirect receiveLogsDirect2 = new ReceiveLogsDirect(
				new String[] { "ReceivLogsDirect2", "info", "warning", "error" });
		Assert.assertNotNull(c.getExchanges().stream().filter(q -> q.getName().equals(EmitLogDirect.EXCHANGE_NAME)));
		EmitLogDirect emitLogDirect1 = new EmitLogDirect("info", "message one");
		emitLogDirect1.publish();
		EmitLogDirect emitLogDirect2 = new EmitLogDirect("warning", "message two");
		emitLogDirect2.publish();
		EmitLogDirect emitLogDirect3 = new EmitLogDirect("error", "message three");
		emitLogDirect3.publish();
		EmitLogDirect emitLogDirect4 = new EmitLogDirect("info", "message four");
		emitLogDirect4.publish();
		EmitLogDirect emitLogDirect5 = new EmitLogDirect("debug", "message five");
		emitLogDirect5.publish();
		receiveLogsDirect1.consume();
		receiveLogsDirect2.consume();
		Thread.sleep(5000);
		Assert.assertEquals(1, receiveLogsDirect1.getNbMsgReceived());
		Assert.assertEquals(4, receiveLogsDirect2.getNbMsgReceived());
		Assert.assertEquals(5, ReceiveLogsDirect.getNTotalbMsgReceived());
		receiveLogsDirect1.close();
		receiveLogsDirect2.close();
		emitLogDirect1.close();
		emitLogDirect2.close();
		emitLogDirect3.close();
		emitLogDirect4.close();
		emitLogDirect5.close();
		new ProcessBuilder("docker", "exec", "rabbitmq", "rabbitmqctl", "list_queues").inheritIO().start().waitFor();
	}

	@AfterClass
	public static void tearDown() throws InterruptedException, IOException {
		new ProcessBuilder("docker", "stop", "rabbitmq").inheritIO().start().waitFor();
		new ProcessBuilder("docker", "rm", "rabbitmq").inheritIO().start().waitFor();
	}
}
