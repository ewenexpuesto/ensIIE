package enterprise.hello_stateful_api;

import jakarta.ejb.Remote;

/**
 * the API.
 */
@Remote
public interface HelloStateful {
	/**
	 * sets the string identifier.
	 * 
	 * @param id the new identifier.
	 */
	void setId(String id);
	/**
	 * gets the string identifier.
	 * 
	 * @return the identifier.
	 */
	String getId();
	
    void add(double value);
    void substract(double value);
    void multiply(double value);
    void divide(double value);
    double getResult();
    void reset();
}
