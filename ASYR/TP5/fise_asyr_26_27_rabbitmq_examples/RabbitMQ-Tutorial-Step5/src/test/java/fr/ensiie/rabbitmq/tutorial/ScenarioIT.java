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
		Process wc = r.exec("netstat -nlp | grep \"15672\"");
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
		ReceiveLogsTopic receiveLogsTopic1 = new ReceiveLogsTopic(new String[] { "ReceiveLogsTopic1", "#" });
		ReceiveLogsTopic receiveLogsTopic2 = new ReceiveLogsTopic(new String[] { "ReceiveLogsTopic2", "*.orange.*" });
		ReceiveLogsTopic receiveLogsTopic3 = new ReceiveLogsTopic(new String[] { "ReceiveLogsTopic3", "*.*.rabbit", "lazy.#" });
		Assert.assertNotNull(c.getExchanges().stream().filter(q -> q.getName().equals(EmitLogTopic.EXCHANGE_NAME)));
		EmitLogTopic emitLogTopic1 = new EmitLogTopic("quick.orange.rabbit", "message one");
		emitLogTopic1.publish();
		EmitLogTopic emitLogTopic2 = new EmitLogTopic("lazy.orange.elephant", "message two");
		emitLogTopic2.publish();
		EmitLogTopic emitLogTopic3 = new EmitLogTopic("quick.orange.fox", "message three");
		emitLogTopic3.publish();
		EmitLogTopic emitLogTopic4 = new EmitLogTopic("lazy.brown.fox", "message four");
		emitLogTopic4.publish();
		EmitLogTopic emitLogTopic5 = new EmitLogTopic("lazy.pink.rabbit", "message five");
		emitLogTopic5.publish();
		EmitLogTopic emitLogTopic6 = new EmitLogTopic("lquick.brown.fox", "message six");
		emitLogTopic6.publish();
		EmitLogTopic emitLogTopic7 = new EmitLogTopic("orange", "message seven");
		emitLogTopic7.publish();
		EmitLogTopic emitLogTopic8 = new EmitLogTopic("quick.orange.male.rabbit", "message height");
		emitLogTopic8.publish();
		EmitLogTopic emitLogTopic9 = new EmitLogTopic("lazy.orange.male.rabbit", "message nine");
		emitLogTopic9.publish();
		receiveLogsTopic1.consume();
		receiveLogsTopic2.consume();
		receiveLogsTopic3.consume();
		Thread.sleep(5000);
		 Assert.assertEquals(9, receiveLogsTopic1.getNbMsgReceived());
		 Assert.assertEquals(3, receiveLogsTopic2.getNbMsgReceived());
		 Assert.assertEquals(5, receiveLogsTopic3.getNbMsgReceived());
		 Assert.assertEquals(17, ReceiveLogsTopic.getNTotalbMsgReceived());
		receiveLogsTopic1.close();
		receiveLogsTopic2.close();
		receiveLogsTopic3.close();
		emitLogTopic1.close();
		emitLogTopic2.close();
		emitLogTopic3.close();
		emitLogTopic4.close();
		emitLogTopic5.close();
		emitLogTopic6.close();
		emitLogTopic7.close();
		emitLogTopic8.close();
		emitLogTopic9.close();
		new ProcessBuilder("docker", "exec", "rabbitmq", "rabbitmqctl", "list_queues").inheritIO().start().waitFor();
	}

	@AfterClass
	public static void tearDown() throws InterruptedException, IOException {
		new ProcessBuilder("docker", "stop", "rabbitmq").inheritIO().start().waitFor();
		new ProcessBuilder("docker", "rm", "rabbitmq").inheritIO().start().waitFor();
	}
}
