package me.microcodes.dataMap;

/**
 * Implementation of the HashMap class aimed to work with 
 * Float values. Includes utilitary methods to do
 * basic aritmetic operations, like addition, multiplication, etc.
 * This map never returns null, even if the key does not have a
 * value associated. In that case, it returns zero.
 * 
 * @param <K> The type of the key elements.
 */
public class FloatMap<K> extends AbstractAritmeticMap<K, Float>{
	private static final long serialVersionUID = 5435634221L;

	@Override
	protected Float calcSum(Float a, Float b) {
		return a + b;
	}

	@Override
	protected Float calcMult(Float a, Float b) {
		return a * b;
	}

	@Override
	protected Float calcDiv(Float a, Float b) {
		return a / b;
	}

	@Override
	protected Float calcMod(Float a, Float b) {
		return a % b;
	}

	@Override
	protected Float zero() {
		return 0f;
	}

	@Override
	protected Float one() {
		return 1f;
	}

	@Override
	protected Float minusOne() {
		return -1f;
	}
}
