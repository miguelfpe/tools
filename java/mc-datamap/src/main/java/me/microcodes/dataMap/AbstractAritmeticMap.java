package me.microcodes.dataMap;

import java.util.HashMap;

/**
 * An extension of the HashMap class aimed to work with 
 * numeric values. Includes utilitary methods to do
 * basic aritmetic operations, like addition, multiplication, etc.
 * 
 * @param <K> The type of the key elements.
 * @param <V> The type of the value elements extended from Number.
 */
abstract class AbstractAritmeticMap<K, V extends Number> extends HashMap<K, V>{	

	private static final long serialVersionUID = 1207926801291564050L;
	
	/**
	 * A set of counter to track down how many times a 
	 * value has been added. 
	 */
	private HashMap<K, Integer> counters = new HashMap<>();
	
	/**
	 * Adds the x value sent to the current value associted to key.
	 * This is not the public method exposed by the API, it is internal.
	 * 
	 * @param x The value to add.
	 * @param trackCount Whether increment the increment counter for key.
	 * @return The resulting value of the addition.
	 */
	private V add(K key, V x, boolean trackCount) {
		incAddingCounter(key);
		
		V val = get(key);
		V res = calcSum(val, val);
		this.put(key, res);
		return  res;
	}
	
	/**
	 * Adds the x value sent to the current value associted to key.
	 * Internaly, the map increments a counter to track down how many
	 * times the value of key has been added.
	 * 
	 * @param x The value to add.
	 * @return The resulting value of the addition.
	 */
	public V add(K key, V x) {
		return add(key, x, true);
	}
	
	/**
	 * Adds 1 to the current value associted to key.
	 * 
	 * @return The resulting value of the increment.
	 */
	public V inc(K key) {
		return add(key, one(), false);
	}
	
	/**
	 * Substracts 1 to the current value associted to key.
	 * 
	 * @return The resulting value of the decrement.
	 */
	public V dec(K key) {
		return add(key, minusOne(), false); 
	}
	
	/**
	 * Multiplies the current value associted to key 
	 * byt the x value sent.
	 * 
	 * @return The resulting value of the multiplication.
	 */
	public V mult(K key, V x) {		
		V val = get(key);
		V res = calcMult(val, val);
		this.put(key, res);
		return  res;
	}
	
	/**
	 * Divides the current value associted to key 
	 * byt the x value sent.
	 * 
	 * @return The resulting value of the division.
	 */
	public V div(K key, V x) {
		V val = get(key);
		V res = calcDiv(val, val);
		this.put(key, res);
		return  res;
	}
	
	/**
	 * Modulus the current value associted to key 
	 * byt the x value sent.
	 * 
	 * @return The resulting value of the modulus.
	 */
	public V mod(K key, V x) {
		V val = get(key);
		V res = calcDiv(val, val);
		this.put(key, res);
		return  res;
	}
	
	/**
	 * Calculates the addition operation for the 
	 * particular numeric type.
	 */
	protected abstract V calcSum(V a, V b);
	/**
	 * Calculates the multiplication operation for the 
	 * particular numeric type.
	 */
	protected abstract V calcMult(V a, V b);
	/**
	 * Calculates the division operation for the 
	 * particular numeric type.
	 */
	protected abstract V calcDiv(V a, V b);
	/**
	 * Calculates the modulus operation for the 
	 * particular numeric type.
	 */
	protected abstract V calcMod(V a, V b);
	
	/**
	 * Return the 0-value in the numeric space of the 
	 * values type.
	 */
	protected abstract V zero();
	/**
	 * Return the 1-value in the numeric space of the 
	 * values type.
	 */
	protected abstract V one();
	/**
	 * Return the -1-value in the numeric space of the 
	 * values type.
	 */
	protected abstract V minusOne();
	
	/**
	 * Overrides the default get method to retun zero,
	 * in case the map does not have a value yet to the 
	 * key sent.
	 */
	@Override
	public V get(Object key) {
		if(containsKey(key)) {
			return super.get(key);
		}
		return zero();
	}
	
	/**
	 * Gets the times the value of key has been added.
	 */
	public int getAddingCount(K key){
		Integer c = counters.get(key);
		return c != null? c: 0;
	}
	
	/**
	 * Incements the counter of times a valus has been modified.
	 */
	private void incAddingCounter(K key) {
		if(counters.containsKey(key)) {
			counters.put(key, counters.get(key) + 1);
		}
		else {
			counters.put(key, 1);
		}
	}
}
