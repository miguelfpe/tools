package me.microcodes.dataMap;

/**
 * Implementation of the HashMap class aimed to work with 
 * Double values. Includes utilitary methods to do
 * basic aritmetic operations, like addition, multiplication, etc.
 * This map never returns null, even if the key does not have a
 * value associated. In that case, it returns zero.
 * 
 * @param <K> The type of the key elements.
 */
public class DoubleMap<K> extends AbstractAritmeticMap<K, Double>{
	private static final long serialVersionUID = 5442324221L;

	@Override
	protected Double calcSum(Double a, Double b) {
		return a + b;
	}

	@Override
	protected Double calcMult(Double a, Double b) {
		return a * b;
	}

	@Override
	protected Double calcDiv(Double a, Double b) {
		return a / b;
	}

	@Override
	protected Double calcMod(Double a, Double b) {
		return a % b;
	}

	@Override
	protected Double zero() {
		return 0d;
	}

	@Override
	protected Double one() {
		return 1d;
	}

	@Override
	protected Double minusOne() {
		return -1d;
	}
}
