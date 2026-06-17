package me.microcodes.dataMap;

/**
 * Implementation of the HashMap class aimed to work with 
 * Integer values. Includes utilitary methods to do
 * basic aritmetic operations, like addition, multiplication, etc.
 * This map never returns null, even if the key does not have a
 * value associated. In that case, it returns zero.
 * 
 * @param <K> The type of the key elements.
 */
public class IntegerMap<K> extends AbstractAritmeticMap<K, Integer>{
	private static final long serialVersionUID = 5753264578587283998L;

	@Override
	protected Integer calcSum(Integer a, Integer b) {
		return a + b;
	}

	@Override
	protected Integer calcMult(Integer a, Integer b) {
		return a * b;
	}

	@Override
	protected Integer calcDiv(Integer a, Integer b) {
		return a / b;
	}

	@Override
	protected Integer calcMod(Integer a, Integer b) {
		return a % b;
	}

	@Override
	protected Integer zero() {
		return 0;
	}

	@Override
	protected Integer one() {
		return 1;
	}

	@Override
	protected Integer minusOne() {
		return -1;
	}
}
