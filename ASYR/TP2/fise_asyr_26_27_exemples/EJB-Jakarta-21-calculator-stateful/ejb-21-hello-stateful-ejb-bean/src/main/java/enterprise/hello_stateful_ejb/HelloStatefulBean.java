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
	private double result;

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
	
    public void add(final double value) 
	{
        result += value;
    }
    public void substract(final double value) 
	{
        result -= value;
    }
    public void multiply(final double value) 
	{
        result *= value;
    }
    public void divide(final double value) 
	{
        if (value == 0.0) 
		{
            throw new ArithmeticException("Cannot divide by zero");
        }
        result /= value;
    }

    public double getResult() {
        return result;
    }

    public void reset() {
        result = 0.0;
    }
}
