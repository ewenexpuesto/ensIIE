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
		ReceiveLogs receiveLogs1 = new ReceiveLogs("ReceiveLogs 1");
		ReceiveLogs receiveLogs2 = new ReceiveLogs("ReceieLogs 2");
		Assert.assertNotNull(c.getExchanges().stream().filter(q -> q.getName().equals(EmitLog.EXCHANGE_NAME)));
		EmitLog emitLog1 = new EmitLog("message one");
		emitLog1.publish();
		EmitLog emitLog2 = new EmitLog("message two");
		emitLog2.publish();
		EmitLog emitLog3 = new EmitLog("message three");
		emitLog3.publish();
		EmitLog emitLog4 = new EmitLog("message four");
		emitLog4.publish();
		EmitLog emitLog5 = new EmitLog("message five");
		emitLog5.publish();
		receiveLogs1.consume();
		receiveLogs2.consume();
		Thread.sleep(5000);
		Assert.assertEquals(5, receiveLogs1.getNbMsgReceived());
		Assert.assertEquals(5, receiveLogs2.getNbMsgReceived());
		Assert.assertEquals(10, ReceiveLogs.getNTotalbMsgReceived());
		receiveLogs1.close();
		receiveLogs2.close();
		emitLog1.close();
		emitLog2.close();
		emitLog3.close();
		emitLog4.close();
		emitLog5.close();
		new ProcessBuilder("docker", "exec", "rabbitmq", "rabbitmqctl", "list_queues").inheritIO().start().waitFor();
	}

	@AfterClass
	public static void tearDown() throws InterruptedException, IOException {
		new ProcessBuilder("docker", "stop", "rabbitmq").inheritIO().start().waitFor();
		new ProcessBuilder("docker", "rm", "rabbitmq").inheritIO().start().waitFor();
	}
}
