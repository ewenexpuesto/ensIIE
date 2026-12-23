package enterprise.hello_stateful_ejb;

import jakarta.ejb.Stateful;

import enterprise.hello_stateful_api.HelloStateful;

/**
 * The stateful bean.
 */
@Stateful
public class HelloStatefulBean implements HelloStateful {
	/**
	 * the default value at instantiation.
	 */
	private String myId = "unknown";

	/**
	 * sets a new value.
	 * 
	 * @param id
	 *            the new identifier.
	 */
	@Override
	public void setId(final String id) {
		myId = id;
	}

	/**
	 * gets the current value.
	 * 
	 * @return the identifier.
	 */
	@Override
	public String getId() {
		return myId;
	}
}
