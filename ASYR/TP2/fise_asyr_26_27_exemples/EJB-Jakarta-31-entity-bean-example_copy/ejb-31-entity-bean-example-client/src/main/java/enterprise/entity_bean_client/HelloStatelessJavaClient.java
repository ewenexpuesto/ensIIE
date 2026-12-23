
package enterprise.entity_bean_client;

import javax.naming.InitialContext;

import enterprise.entity_bean_entity.Customer;

import enterprise.entity_bean_api.HelloStateless;

/**
 * The class of the client.
 */
public final class HelloStatelessJavaClient {
	/**
	 * utility class with no instance.
	 */
	private HelloStatelessJavaClient() {
	}

	/**
	 * the main of the client.
	 * 
	 * @param args
	 *            no command line arguments.
	 */
	public static void main(final String[] args) {
		HelloStateless sb;
		Customer c;
		try {
			InitialContext ic = new InitialContext();
			sb = (HelloStateless) ic.lookup("enterprise.entity_bean_api.HelloStateless");
			// Insert and verify
			System.out.println("Inserting Customers and Orders...   " + sb.testInsert());
			System.out.println("Verifying that all are inserted... " + sb.verifyInsert());

			// Update and verify
			System.out.println("Test update...      " + sb.testUpdate());
			System.out.println("Verifying update... " + sb.verifyUpdate());

			// Remove and verify
			System.out.println("Removing customers...             " + sb.testDelete());
			System.out.println("Verifying that all are removed... " + sb.verifyDelete());

		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
