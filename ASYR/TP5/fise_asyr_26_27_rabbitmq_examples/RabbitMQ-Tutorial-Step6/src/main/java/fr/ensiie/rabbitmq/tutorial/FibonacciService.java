package fr.ensiie.rabbitmq.tutorial;

/**
 * the API of the service.
 */
public interface FibonacciService {
	/**
	 * computes the fibonacci number of the given number.
	 * 
	 * @param n
	 *            the number.
	 * @return the fibonacci number.
	 */
	int fib(int n);
}
