package enterprise.entity_bean_entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

/**
 * The order of the customers.
 */
@Entity
@Table(name = "ORDER_TABLE")
public class Order {
	/**
	 * the identifier.
	 */
	@Id
	@Column(name = "ORDER_ID")
	@GeneratedValue(strategy=GenerationType.AUTO)
	private String id;
	/**
	 * the shipping address.
	 */
	private String address;
	/**
	 * the corresponding customer.
	 */
	private Customer customer;

	/**
	 * gets the identifier.
	 * 
	 * @return the identifier.
	 */
	public String getId() {
		return id;
	}

	/**
	 * sets the identifier.
	 * 
	 * @param id
	 *            the new identifier.
	 */
	public void setId(final String id) {
		this.id = id;
	}

	/**
	 * gets the shipping address.
	 * 
	 * @return the shipping address.
	 */
	@Column(name = "SHIPPING_ADDRESS")
	public String getAddress() {
		return address;
	}

	/**
	 * sets the shipping address.
	 * 
	 * @param address
	 *            the new address.
	 */
	public void setAddress(final String address) {
		this.address = address;
	}

	/**
	 * gets the customer.
	 * 
	 * @return the customer.
	 */
	@ManyToOne()
	@JoinColumn(name = "CUSTOMER_ID")
	public Customer getCustomer() {
		return customer;
	}

	/**
	 * sets the customer.
	 * 
	 * @param customer
	 *            the customer.
	 */
	public void setCustomer(final Customer customer) {
		this.customer = customer;
	}
}
