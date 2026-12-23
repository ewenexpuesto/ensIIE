package enterprise.hello_stateful_client;

import javax.naming.InitialContext;

import enterprise.hello_stateful_api.HelloStateful;

/**
 * The client of the stateful bean.
 */
public final class HelloStatefulJavaClient {
	/**
	 * the private constructor to avoid the instantiation of the class.
	 */
	private HelloStatefulJavaClient() {
	}

	/**
	 * the main.
	 * 
	 * @param args
	 *            there is no command line arguments.
	 */
	public static void main(final String[] args) {
		System.out.println("HelloStateful bean says : " + returnMessage());
	}

	/**
	 * gets the message.
	 * 
	 * @return the message.
	 */
	public static String returnMessage() {
		try {
			InitialContext ic = new InitialContext();
			HelloStateful sful = (HelloStateful) ic.lookup("enterprise.hello_stateful_api.HelloStateful");
			sful.setId("duke");
			return (sful.getId());
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
}
