package me.microcodes.dataMap;

import java.lang.reflect.Constructor;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;

/**
 * An extension of the HashMap class with 
 * utilitary methods to read the raw values 
 * stored in the map as typed, applying some
 * convertions and inferences in the process.
 *  
 * @param <K> The type of the key.
 * @param <V> The type of the raw values.
 */
@SuppressWarnings({"rawtypes", "unchecked"})
public class DataMap<K, V> extends HashMap<K, V>{
	private static final long serialVersionUID = 52342341431L;
	
	/**
	 * String values used as references to identify when
	 * a string value of the map is true. Can be customized.
	 */
	private static String[] trueStringValues = {"true", "on", "yes", "1"};
	
	/**
	 * A provider object that creates a default
	 * value when a get is invoked with some K and 
	 * the map does not have a value for such K.
	 */
	private ValueCreator<K, V> valueCreator;

	/**
	 * The constructor of a class to be used 
	 * to instantiate a default value when a 
	 * get is invoked with some K and 
	 * the map does not have a value for such K.
	 */
	private Constructor autoCreatorConstructor;
	
	public DataMap() {
	}

	public DataMap(ValueCreator<K, V> valueCreator) {
		setValueCreator(valueCreator);
	}
	
	public DataMap(Class autoCreatorClass) throws SecurityException{
		try {
			autoCreatorConstructor = autoCreatorClass.getConstructor(null);
		} catch (NoSuchMethodException e) {
			throw new IllegalArgumentException("Class " + autoCreatorClass 
					+ " doesn't have a constructor with no parameters.");
		}
	}
		
	/**
	 * The defaul get method is replaced to use the
	 * autoCreatorConstructor or valueCreator to
	 * get a value, when the map does not have a 
	 * value set fot the key parameter.
	 */
	@Override
	public V get(Object key) {
		V value = super.get(key);
		if (!containsKey(key)) {
			if(valueCreator != null){
				value = valueCreator.createValue((K)key);
				put((K)key, value);
			}
			else if (autoCreatorConstructor != null) {
				try {
					value = (V)autoCreatorConstructor.newInstance();
					put((K)key, value);
				} catch (Exception e) {
					throw new UnsupportedOperationException(
							"Cannot instantiate using default class: " + e.getMessage());
				}
			}
		}
		return value;
	}
	
	/**
	 * {@link #getBoolean(Object, Map)}
	 */
	public boolean getBoolean(K key) {
		return DataMap.getBoolean(key, this);
	}
		
	/**
	 * Gets an instance of Date obtained from the
	 * value associated to the key. If the value is already
	 * a Date it is returned directly. Otherwise it is inferred.
	 * 
	 * @param defaultMillisValue A value in milliseconds 
	 * to be used to instantiate a Date in case that 
	 * the map does not contain an object associated to the key.
	 */
	public Date getDate(K key, long defaultMillisValue) {
		try {
			Object o = get(key);
			if (o == null){
				return new Date(defaultMillisValue);
			}
			if (o instanceof String){
				Long val =  Long.parseLong((String)o); 
				return new Date(val);
			}
			return (Date)o;
		} catch (Exception e) {
			return new Date(defaultMillisValue);
		}
	}

	/**
	 * Gets an instance of Date obtained from the
	 * value associated to the key. If the value is already
	 * a Date it is returned directly. Otherwise it is inferred.
	 * 
	 * @param formatter A formatter to be used to parse a date,
	 * in case the map has associated a string to the key.
	 * @param defaultValue The value to return in case 
	 * the map does not contain an object associated to the key.
	 */
	public Date getDate(K key, DateFormat formatter, Date defaultValue) {
		try {
			Object o = get(key);
			if (o == null){
				return defaultValue;
			}
			if (o instanceof String){
				String val = (String)get(key); 
				return formatter.parse(val);
			}
			return (Date)o;
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * {@link #getDouble(Object, Map, Double)}
	 */
	public double getDouble(K key, double defaultValue) {
		return DataMap.getDouble(key, this, defaultValue);
	}
	
	/**
	 * {@link #getFloat(Object, Map, Float)}
	 */
	public float getFloat(K key, float defaultValue) {
		return DataMap.getFloat(key, this, defaultValue);
	}
	
	/**
	 * {@link #getInteger(Object, Map, Integer)}
	 */
	public int getInteger(K key, int defaultValue) {
		return DataMap.getInteger(key, this, defaultValue);
	}
	
	/**
	 * {@link #getLong(Object, Map, Long)}
	 */
	public long getLong(K key, long defaultValue) {
		return DataMap.getLong(key, this, defaultValue);
	}
	
	/**	 * 
	 * 
	 * @param defaultValue  The value to return in case 
	 * the map does not contain an object associated to the key.
	 */
	public String getString(K key, String defaultValue) {
		return getString(key, defaultValue, true);
	}
	
	public String getString(K key, String defaultValue, boolean trimmed) {
		try {
			Object o = get(key);
			if (o == null){
				return defaultValue;
			}
			if (o instanceof String){
				String val = (String)o; 
				if(trimmed) {
					val = val.trim();
				}
				return val;
			}
			return String.valueOf(o);
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * Builds an list of String values parsed from a string
	 * with the format v1,v2,v3... No exception is thrown, 
	 * even if the string does not have the requiered format.
	 * 
	 * @param separator The string used as separator of the elements.
	 * @param defaultValue The default list to be returned in case that
	 * the value cannot be parsed. 
	 * @return The array of values obtained.
	 */	
	public List<String> getStringList(K key, String separator, List<String> defaultValue){
		try {
			StringTokenizer toks = new StringTokenizer(getString(key, null, true), separator);
			List<String> res = new ArrayList<String>(toks.countTokens());
		
			for (int i = 0; i < res.size(); i++) {
				res.add(toks.nextToken());
			}
			return res;
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * Builds an array of String values parsed from a string
	 * with the format v1,v2,v3... No exception is thrown, 
	 * even if the string does not have the requiered format.
	 * 
	 * @param separator The string used as separator of the elements.
	 * @param defaultValue The default array to be returned in case that
	 * the value cannot be parsed. 
	 * @return The array of values obtained.
	 */	
	public String[] getStringArray(K key, String separator, String[] defaultValue){
		try {
			StringTokenizer toks = new StringTokenizer(getString(key, null, true), separator);
			String[] res = new String[toks.countTokens()];
		
			for (int i = 0; i < res.length; i++) {
				res[i] = toks.nextToken();
			}
			return res;
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * Builds an list of Float values parsed from a string
	 * with the format v1,v2,v3... No exception is thrown, 
	 * even if the string does not have the requiered format.
	 * 
	 * @param separator The string used as separator of the elements.
	 * @param defaultValue The default list to be returned in case that
	 * the value cannot be parsed. 
	 * @return The array of values obtained.
	 */		
	public List<Float> getFloatList(K key, String separator, List<Float> defaultValue){
		try {
			StringTokenizer toks = new StringTokenizer(getString(key, null, true), separator);
			List<Float> res = new ArrayList<Float>(toks.countTokens());
		
			for (int i = 0; i < res.size(); i++) {
				res.add(Float.parseFloat(toks.nextToken()));
			}
			return res;
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * Builds an array of float values parsed from a string
	 * with the format v1,v2,v3... No exception is thrown, 
	 * even if the string does not have the requiered format.
	 * 
	 * @param separator The string used as separator of the elements.
	 * @param defaultValue The default array to be returned in case that
	 * the value cannot be parsed. 
	 * @return The array of values obtained.
	 */	
	public float[] getFloatArray(K key, String separator, float[] defaultValue){
		try {
			StringTokenizer toks = new StringTokenizer(getString(key, null, true), separator);
			float[] res = new float[toks.countTokens()];
		
			for (int i = 0; i < res.length; i++) {
				res[i] = Float.parseFloat(toks.nextToken());
			}
			return res;
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * Builds an list of Long values parsed from a string
	 * with the format v1,v2,v3... No exception is thrown, 
	 * even if the string does not have the requiered format.
	 * 
	 * @param separator The string used as separator of the elements.
	 * @param defaultValue The default list to be returned in case that
	 * the value cannot be parsed. 
	 * @return The array of values obtained.
	 */	
	public List<Long> getLongList(K key, String separator, List<Long> defaultValue){
		try {
			StringTokenizer toks = new StringTokenizer(getString(key, null, true), separator);
			List<Long> res = new ArrayList<Long>(toks.countTokens());
		
			for (int i = 0; i < toks.countTokens(); i++) {
				res.add(Long.parseLong(toks.nextToken()));
			}
			return res;
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * Builds an array of long values parsed from a string
	 * with the format v1,v2,v3... No exception is thrown, 
	 * even if the string does not have the requiered format.
	 * 
	 * @param separator The string used as separator of the elements.
	 * @param defaultValue The default array to be returned in case that
	 * the value cannot be parsed. 
	 * @return The array of values obtained.
	 */
	public long[] getLongArray(K key, String separator, long[] defaultValue){
		try {
			StringTokenizer toks = new StringTokenizer(getString(key, null, true), separator);
			long[] res = new long[toks.countTokens()];
		
			for (int i = 0; i < res.length; i++) {
				res[i] = Long.parseLong(toks.nextToken());
			}
			return res;
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * Creates a new instance of a DataMap and inserts all
	 * the key-values from the curren map that start
	 * with a certain prefix.
	 * 
	 * @param keyPrefix The prefix of the keys.
	 * @return
	 */
	public DataMap<String, V> mapKeyValsWithPrefix(String keyPrefix) {
		DataMap<String, V> map = new DataMap<>();
		Iterator<K> names = keySet().iterator();
		Object k;
		String s;
		while (names.hasNext()) {
			k = names.next();
			if (k == null){
				continue;
			}
			s = k.toString();
			if (s.startsWith(keyPrefix)) {
				map.put(s.substring(keyPrefix.length()), get(k));
			}
		}
		return map;
	}	
	
	/**
	 * Builds a list with the collection of all the
	 * values of the map associated to keys that
	 * start with a certain prefix.
	 * 
	 * @param keyPrefix The prefix of the keys.
	 * @return
	 */
	public List<V> listValues(String keyPrefix) {
		ArrayList<V> vals = new ArrayList<>();
		Iterator<K> names = keySet().iterator();
		Object k;
		String s;
		while (names.hasNext()) {
			k = names.next();
			if (k == null){
				continue;
			}
			s = k.toString();
			if (s.startsWith(keyPrefix)) {
				vals.add(get(k));
			}
		}
		return vals;
	}
	
	/**
	 * Builds a list with the collection of all the
	 * values in the map.
	 * @return
	 */
	public List<V> listValues() {
		ArrayList<V> vals = new ArrayList<>();
		vals.addAll(this.values());
		return vals;
	}	
	
	/**
	 * Builds a list with the collection of all the
	 * keys in the map.
	 * @return
	 */
	public List<K> listKeys(){
		ArrayList<K> keys = new ArrayList<>();
		keys.addAll(this.keySet());
		return keys;
	}
	
	
	/**
	 * Builds a list of Strings with all the keys that
	 * start with a certain prefix.
	 * @param keyPrefix The prefix of the keys.
	 */
	public List<String> listKeysWithPrefix(String keyPrefix) {
		ArrayList<String> vals = new ArrayList<>();
		Iterator<K> names = keySet().iterator();
		Object k;
		String s;
		while (names.hasNext()) {
			k = names.next();
			if (k == null){
				continue;
			}
			s = k.toString();
			if (s.startsWith(keyPrefix)) {
				vals.add(s);
			}
		}
		return vals;
	}
	
	/**
	 * Puts all the key-values from the sourceMap into 
	 * the current DataMap instance.
	 * @param otherMap
	 */
	public void copy(Map<K, V> sourceMap) {
		Iterator<K> keys = sourceMap.keySet().iterator();
		K k;
		V v;
		while (keys.hasNext()) {
			k = keys.next();
			v = sourceMap.get(k);
			
			put(k, v);
		}
	}
		
	/**
	 * Puts into the current map all the key, values
	 * sent. 
	 * @param keyValPairs An even number of elements
	 * arranged as key1, val1, key2, val2...
	 * @return
	 */
	public void putThese(Object...keyValPairs) {
		for (int i = 0; i < keyValPairs.length / 2; i++) {
			this.put((K)keyValPairs[i * 2], (V)keyValPairs[i * 2 + 1]);
		}
	}
	
	/**
	 * Creates an instance of DataMap containing all the
	 * key, values sent. Analog to the Map.of method.
	 * @param keyValPairs An even number of elements
	 * arranged as key1, val1, key2, val2...
	 * @return
	 */
	public static DataMap mapThese(Object...keyValPairs) {
		DataMap map = new DataMap<>();
		map.putThese(keyValPairs);
		return map;
	}
	
	/**
	 * Gets a boolean value obtained from the
	 * value associated to the key in the map. 
	 * If the value is already a Boolean it is returned 
	 * unboxed.
	 * is returned. If it is an string, it will be tried to
	 * match with the true string values. 
	 * 
	 * @param map The map from which the value will be obtained.
	 * @param defaultValue  The value to return in case 
	 * the map does not contain an object associated to the key.
	 * @return The boolean value obtained.
	 */
	public static boolean getBoolean(Object key, Map map) {
		try {
			Object o = map.get(key);
			if (o == null){
				return false;
			}
			if (o instanceof String){
				String s = (String )o;
				for (String bv : trueStringValues) {
					if (s.equalsIgnoreCase(bv)){
						return true;
					}
				}
				return Boolean.parseBoolean(s);	
			}
			return ((Boolean)o);
		} catch (Exception e) {
			return false;
		}
	}
	
	/**
	 * Gets a Double value obtained from the
	 * value associated to the key in the map. 
	 * If the value is already a Double it is returned directly.
	 * If the value is an instance of a Number, the doubleValue
	 * is returned. If it is an string, it will tryed to be
	 * parsed on base-10 (no exception thrown on error). 
	 * 
	 * @param map The map from which the value will be obtained.
	 * @param defaultValue  The value to return in case 
	 * the map does not contain an object associated to the key.
	 * @return The Double value obtained.
	 */
	public static Double getDouble(Object key, Map map, Double defaultVal) {
		Object val = map.get(key);
		if(val instanceof Double) {
			return (Double)val;
		}
		
		if(val instanceof Number) {
			return ((Double)val).doubleValue();
		}
		
		if(val instanceof String) {
			try {
				return Double.parseDouble((String)val);
			} catch (Exception e) {}
		}
		
		return defaultVal;
	}
	
	/**
	 * Gets an Integer value obtained from the
	 * value associated to the key in the map. 
	 * If the value is already a Integer it is returned directly.
	 * If the value is an instance of a Number, the intValue
	 * is returned. If it is an string, it will tryed to be
	 * parsed on base-10 (no exception thrown on error). 
	 * 
	 * @param map The map from which the value will be obtained.
	 * @param defaultValue  The value to return in case 
	 * the map does not contain an object associated to the key.
	 * @return The Integer value obtained.
	 */
	public static Integer getInteger(Object key, Map map, Integer defaultVal) {
		Object val = map.get(key);
		if(val instanceof Integer) {
			return (Integer)val;
		}
		
		if(val instanceof Number) {
			return ((Integer)val).intValue();
		}
		
		if(val instanceof String) {
			try {
				return Integer.parseInt((String)val);
			} catch (Exception e) {}
		}
		
		return defaultVal;
	}
		
	/**
	 * Gets a Float value obtained from the
	 * value associated to the key in the map. 
	 * If the value is already a Float it is returned directly.
	 * If the value is an instance of a Number, the floatValue
	 * is returned. If it is an string, it will tryed to be
	 * parsed on base-10 (no exception thrown on error). 
	 * 
	 * @param map The map from which the value will be obtained.
	 * @param defaultValue  The value to return in case 
	 * the map does not contain an object associated to the key.
	 * @return The Float value obtained.
	 */
	public static Float getFloat(Object key, Map map, Float defaultVal) {
		Object val = map.get(key);
		if(val instanceof Float) {
			return (Float)val;
		}
		
		if(val instanceof Number) {
			return ((Float)val).floatValue();
		}
		
		if(val instanceof String) {
			try {
				return Float.parseFloat((String)val);
			} catch (Exception e) {}
		}
		
		return defaultVal;
	}
	
	/**
	 * Gets a Long value obtained from the
	 * value associated to the key in the map. 
	 * If the value is already a Long it is returned directly.
	 * If the value is an instance of a Number, the longValue
	 * is returned. If it is an string, it will tryed to be
	 * parsed on base-10 (no exception thrown on error). 
	 * 
	 * @param map The map from which the value will be obtained.
	 * @param defaultValue  The value to return in case 
	 * the map does not contain an object associated to the key.
	 * @return The Long value obtained.
	 */
	public static Long getLong(Object key, Map map, Long defaultVal) {
		Object val = map.get(key);
		if(val instanceof Long) {
			return (Long)val;
		}
		
		if(val instanceof Number) {
			return ((Number)val).longValue();
		}
		
		if(val instanceof String) {
			try {
				return Long.parseLong((String)val);
			} catch (Exception e) {}
		}
		
		return defaultVal;
	}
	
	/**
	 * Gets a String value obtained from the
	 * value associated to the key in the map. 
	 * If the value is already a String it is returned directly.
	 * Otherwise the native string representation of the value is returned.
	 * 
	 * @param map The map from which the value will be obtained.
	 * @param defaultValue  The value to return in case 
	 * the map does not contain an object associated to the key.
	 * @param trimmed A boolean indicating whether the string value
	 * will be trimmed before returning it.
	 * @return The String value obtained.
	 */
	public String getString(K key, Map map, String defaultValue, boolean trimmed) {
		try {
			Object o = get(key);
			if (o == null){
				return defaultValue;
			}
			if (o instanceof String){
				String val = (String)o; 
				if(trimmed) {
					val = val.trim();
				}
				return val;
			}
			return String.valueOf(o);
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	/**
	 * Defines the string values that can be used to 
	 * inffer if a String value in the map means true.
	 */
	public static void setBooleanTrueValues(String... values){
		trueStringValues = values;
	}
	
	public void setValueCreator(ValueCreator<K, V> valueCreator) {
		this.valueCreator = valueCreator;
	}
	
	public ValueCreator<K, V> getValueCreator() {
		return valueCreator;
	}
	
	/**
	 * Utilitary class to create values from a map
	 * when a get method is invoked and the key does 
	 * not have an associated value.
	 * @param <K> The Key type
	 * @param <V> The Value type
	 */
	public static interface ValueCreator<K, V>{
		public V createValue(K key);
	}
	
	public static DataMap fromMap(Map map) {
		DataMap dmap = new DataMap();
		dmap.copy(map);
		return dmap;
	}
}
