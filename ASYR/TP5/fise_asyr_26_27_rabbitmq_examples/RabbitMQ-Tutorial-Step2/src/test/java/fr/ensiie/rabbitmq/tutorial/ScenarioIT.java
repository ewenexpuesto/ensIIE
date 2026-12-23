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
		Worker worker1 = new Worker("Worker 1");
		Worker worker2 = new Worker("Worker 2");
		Assert.assertNotNull(c.getQueues().stream().filter(q -> q.getName().equals(NewTask.TASK_QUEUE_NAME)));
		NewTask task1 = new NewTask("wait one   second .");
		task1.publish();
		NewTask task2 = new NewTask("wait two   seconds..");
		task2.publish();
		NewTask task3 = new NewTask("wait three seconds...");
		task3.publish();
		NewTask task4 = new NewTask("wait four  seconds....");
		task4.publish();
		NewTask task5 = new NewTask("wait five  seconds.....");
		task5.publish();
		worker1.consume();
		worker2.consume();
		Thread.sleep(15000);
		Assert.assertEquals(5, Worker.getWorkDone());
		Assert.assertEquals(15, Worker.getDurationWork());
		worker1.close();
		worker2.close();
		task1.close();
		task2.close();
		task3.close();
		task4.close();
		task5.close();
		new ProcessBuilder("docker", "exec", "rabbitmq", "rabbitmqctl", "list_queues").inheritIO().start().waitFor();
	}

	@AfterClass
	public static void tearDown() throws InterruptedException, IOException {
		new ProcessBuilder("docker", "stop", "rabbitmq").inheritIO().start().waitFor();
		new ProcessBuilder("docker", "rm", "rabbitmq").inheritIO().start().waitFor();
	}
}
