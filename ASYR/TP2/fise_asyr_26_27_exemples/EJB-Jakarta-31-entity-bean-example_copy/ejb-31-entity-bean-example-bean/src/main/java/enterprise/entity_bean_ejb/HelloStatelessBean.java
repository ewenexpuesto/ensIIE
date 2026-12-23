package enterprise.entity_bean_ejb;

import java.util.Collection;
import java.util.List;
import java.util.Iterator;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

import enterprise.entity_bean_entity.Customer;
import enterprise.entity_bean_entity.Order;

import enterprise.entity_bean_api.HelloStateless;

/**
 * The stateless session bean.
 */
@Stateless
public class HelloStatelessBean implements HelloStateless {

	/**
	 * the reference to the entity manager, which persistence context is "pu1".
	 */
	@PersistenceContext(unitName = "pu1")
	private EntityManager em;

	@Override
	public String testInsert() {
		// Create 2 customers, each with 2 different orders

		// -- 1 -- Create a new customer
		Customer customer1 = new Customer();
		customer1.setId(1);
		customer1.setName("Bat Man");
		// Persist the customer
		em.persist(customer1);
		// Create 2 orders
		Order order1 = new Order();
		order1.setId(1);
		order1.setAddress("1 Champs-Elysees, Paris, France");
		Order order2 = new Order();
		order2.setId(2);
		order2.setAddress("99 Main Street, London, UK");
		// Associate orders with the customers. The association
		// must be set on both sides of the relationship: on the
		// customer side for the orders to be persisted when
		// transaction commits, and on the order side because it
		// is the owning side.
		customer1.getOrders().add(order1);
		order1.setCustomer(customer1);
		customer1.getOrders().add(order2);
		order2.setCustomer(customer1);


		// -- 2 -- Create a new customer
		Customer customer2 = new Customer();
		customer2.setId(2);
		customer2.setName("Cat Woman");
		// Persist the customer
		em.persist(customer2);
		// Create 2 orders
		Order order3 = new Order();
		order3.setId(3);
		order3.setAddress("1 Champs-Elysees, Evry, France");
		Order order4 = new Order();
		order4.setId(4);
		order4.setAddress("99 Main Street, New York, USA");
		// Associate orders with the customers. The association
		// must be set on both sides of the relationship: on the
		// customer side for the orders to be persisted when
		// transaction commits, and on the order side because it
		// is the owning side.
		customer2.getOrders().add(order3);
		order3.setCustomer(customer2);
		customer2.getOrders().add(order4);
		order4.setCustomer(customer2);

		return "OK";
	}

	@Override
	public String verifyInsert() {
		Customer c;
		Collection<Order> orders;

		c = findCustomer("Bat Man");
		orders = c.getOrders();
		if (orders == null || orders.size() != 2) {
			throw new RuntimeException(
					"Unexpected number of orders: " + ((orders == null) ? "null" : "" + orders.size()));
		}

		c = findCustomer("Cat Woman");
		orders = c.getOrders();
		if (orders == null || orders.size() != 2) {
			throw new RuntimeException(
					"Unexpected number of orders: " + ((orders == null) ? "null" : "" + orders.size()));
		}
		return "OK";
	}

	public String testUpdate() {
		Customer c = findCustomer("Bat Man");
		if (c == null) {
			throw new RuntimeException("Customer not found");
		}
		// Update customer c
		c.setName("Robin");
		return "OK";
	}

	public String verifyUpdate() {
		Customer c = findCustomer("Robin");
		if (c == null) {
			throw new RuntimeException("Customer not found");
		}
		else {
			return "OK";
		}
	}

	@Override
	public String testDelete() {
		// Delete all Customers.
		Customer c;
		Query q = em.createQuery("select c from Customer c");
		List results = q.getResultList();

		for (Iterator iterator = results.iterator(); iterator.hasNext();) {
                	c = (Customer)iterator.next();
			em.remove(c);
	 	}
		return "OK";
	}

	@Override
	public String verifyDelete() {
		Query q = em.createQuery("select c from Customer c");
		@SuppressWarnings("rawtypes")
		List results = q.getResultList();
		if (results == null || results.size() != 0) {
			throw new RuntimeException("Unexpected number of customers after delete results : " + results.size());
		}
		q = em.createQuery("select o from Order o");
		results = q.getResultList();
		if (results == null || results.size() != 0) {
			throw new RuntimeException("Unexpected number of orders after delete");
		}
		return "OK";
	}

	@Override
	public Customer findCustomer(final String name) {
		Query q = em.createQuery("select c from Customer c where c.name = :name");
		q.setParameter("name", name);
		return (Customer) q.getSingleResult();
	}
}
