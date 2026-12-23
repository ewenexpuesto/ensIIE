package fr.ensiie.rabbitmq.tutorial;

import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.TimeoutException;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ConfirmCallback;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

/**
 * The producer/sender.
 */
public class PublisherConfirms {
	/**
	 * the name of the queue.
	 */
	public static final String QUEUE_NAME = "hello";
	/**
	 * the message to send.
	 */
	public static final String MESSAGE = "Hello World!";
	/**
	 * the connection factory.
	 */
	private ConnectionFactory factory;
	/**
	 * the number of messages produced in an experiment.
	 */
	private static final int MESSAGE_COUNT = 50_000;

	/**
	 * default constructor of the producer.
	 * 
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 */
	public PublisherConfirms() throws IOException, TimeoutException {
		factory = new ConnectionFactory();
		factory.setHost("localhost");
	}

	/**
	 * publishes a message individually. This is the first strategy in the tutorial
	 * page. This is the simplest approach to publishing with confirms, that is,
	 * publishing a message and waiting synchronously for its confirmation
	 * 
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 * @throws InterruptedException timeout elapses.
	 */
	public void publishMessagesIndividually() throws IOException, TimeoutException, InterruptedException {
		try (Connection connection = factory.newConnection(); Channel ch = connection.createChannel()) {
			ch.queueDeclare(QUEUE_NAME, false, false, true, null);
			ch.confirmSelect();
			long start = System.nanoTime();
			for (int i = 0; i < MESSAGE_COUNT; i++) {
				String body = String.valueOf(i);
				ch.basicPublish("", QUEUE_NAME, null, body.getBytes());
				ch.waitForConfirmsOrDie(MESSAGE_COUNT);
			}
			long end = System.nanoTime();
			System.out.format("Published %,d messages individually in %,d ms%n", MESSAGE_COUNT,
					Duration.ofNanos(end - start).toMillis());
		}
	}

	/**
	 * publishes messages in batch. This is the second strategy in the tutorial
	 * page. It consists in publishing a batch of messages and waiting for this
	 * whole batch to be confirmed.
	 * 
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 * @throws InterruptedException timeout elapses.
	 */
	public void publishMessagesInBatch() throws IOException, TimeoutException, InterruptedException {
		try (Connection connection = factory.newConnection(); Channel ch = connection.createChannel()) {
			ch.queueDeclare(QUEUE_NAME, false, false, true, null);
			ch.confirmSelect();
			final int batchSize = 100;
			int outstandingMessageCount = 0;
			long start = System.nanoTime();
			for (int i = 0; i < MESSAGE_COUNT; i++) {
				String body = String.valueOf(i);
				ch.basicPublish("", QUEUE_NAME, null, body.getBytes());
				outstandingMessageCount++;
				if (outstandingMessageCount == batchSize) {
					ch.waitForConfirmsOrDie(MESSAGE_COUNT);
					outstandingMessageCount = 0;
				}
			}
			if (outstandingMessageCount > 0) {
				ch.waitForConfirmsOrDie(MESSAGE_COUNT);
			}
			long end = System.nanoTime();
			System.out.format("Published %,d messages in batch in %,d ms%n", MESSAGE_COUNT,
					Duration.ofNanos(end - start).toMillis());
		}
	}

	/**
	 * publishes and handles publish confirms asynchronously. This is the third
	 * strategy in the tutorial page. It is the most advanced form.
	 * 
	 * @throws IOException      the communication problems.
	 * @throws TimeoutException broker to long to connect to.
	 * @throws InterruptedException timeout elapses.
	 */
	public void publishAndHandlePublishConfirmsAsynchronously() throws IOException, TimeoutException, InterruptedException {
		try (Connection connection = factory.newConnection(); Channel ch = connection.createChannel()) {
			ch.queueDeclare(QUEUE_NAME, false, false, true, null);
			ch.confirmSelect();
			ConcurrentNavigableMap<Long, String> outstandingConfirms = new ConcurrentSkipListMap<>();
			ConfirmCallback cleanOutstandingConfirms = (sequenceNumber, multiple) -> {
				if (multiple) {
					ConcurrentNavigableMap<Long, String> confirmed = outstandingConfirms.headMap(sequenceNumber, true);
					confirmed.clear();
				} else {
					outstandingConfirms.remove(sequenceNumber);
				}
			};
			ch.addConfirmListener(cleanOutstandingConfirms, (sequenceNumber, multiple) -> {
				String body = outstandingConfirms.get(sequenceNumber);
				System.err.format("Message with body %s has been nack-ed. Sequence number: %d, multiple: %b%n", body,
						sequenceNumber, multiple);
				cleanOutstandingConfirms.handle(sequenceNumber, multiple);
			});
			long start = System.nanoTime();
			for (int i = 0; i < MESSAGE_COUNT; i++) {
				String body = String.valueOf(i);
				outstandingConfirms.put(ch.getNextPublishSeqNo(), body);
				ch.basicPublish("", QUEUE_NAME, null, body.getBytes());
			}
			final int duration = 60;
			int waited = 0;
			while (!outstandingConfirms.isEmpty() && waited < Duration.ofSeconds(duration).toMillis()) {
				final long shortDuration = 100;
				Thread.sleep(shortDuration);
				waited += shortDuration;
			}
			if (!outstandingConfirms.isEmpty()) {
				throw new IllegalStateException("All messages could not be confirmed in 60 seconds");
			}
			long end = System.nanoTime();
			System.out.format("Published %,d messages and handled confirms asynchronously in %,d ms%n", MESSAGE_COUNT,
					Duration.ofNanos(end - start).toMillis());
		}
	}

	/**
	 * the main method of the example.
	 * 
	 * @param argv there is no command line arguments.
	 * @throws Exception communication problem with the broker.
	 */
	public static void main(final String[] argv) throws Exception {
		PublisherConfirms publisher = new PublisherConfirms();
		publisher.publishMessagesIndividually();
		publisher.publishMessagesInBatch();
		publisher.publishAndHandlePublishConfirmsAsynchronously();
	}
}
