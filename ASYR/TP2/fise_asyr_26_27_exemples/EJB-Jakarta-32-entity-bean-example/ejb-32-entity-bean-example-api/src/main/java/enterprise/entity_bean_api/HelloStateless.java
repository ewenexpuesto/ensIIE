package enterprise.entity_bean_api;

import jakarta.ejb.Remote;

import enterprise.entity_bean_entity.Customer;

/**
 * The API of the entity bean.
 */
@Remote
public interface HelloStateless {
	/**
	 * Insert Customer and Orders.
	 * 
	 * @return the string "OK" if there is no problem.
	 */
	String testInsert();

	/**
	 * verifies the insertion.
	 * 
	 * @return the string "OK" if there is no problem.
	 */
	String verifyInsert();

	/**
	 * Update Orders.
	 * 
	 * @return the string "OK" if there is no problem.
	 */
	String testUpdate();

	/**
	 * verifies the update.
	 * 
	 * @return the string "OK" if there is no problem.
	 */
	String verifyUpdate();


	/**
	 * deletes the customers.
	 * 
	 * @return the string "OK" if there is no problem.
	 */
	String testDelete();

	/**
	 * verifies the deletion.
	 * 
	 * @return the string "OK" if there is no problem.
	 */
	String verifyDelete();

	/**
	 * gets a detached instance of a Customer.
	 * 
	 * @param name
	 *            the name of the customer to search for.
	 * @return the customer object.
	 */
	Customer findCustomer(String name);
}
