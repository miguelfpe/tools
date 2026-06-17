package me.microcodes.dataMap;

/**
 * Implementation of the HashMap class aimed to work with 
 * Long values. Includes utilitary methods to do
 * basic aritmetic operations, like addition, multiplication, etc.
 * This map never returns null, even if the key does not have a
 * value associated. In that case, it returns zero.
 * @param <K> The type of the key elements.
 */
public class LongMap<K> extends AbstractAritmeticMap<K, Long>{
	private static final long serialVersionUID = 5753264578587283998L;

	@Override
	protected Long calcSum(Long a, Long b) {
		return a + b;
	}

	@Override
	protected Long calcMult(Long a, Long b) {
		return a * b;
	}

	@Override
	protected Long calcDiv(Long a, Long b) {
		return a / b;
	}

	@Override
	protected Long calcMod(Long a, Long b) {
		return a % b;
	}

	@Override
	protected Long zero() {
		return 0l;
	}

	@Override
	protected Long one() {
		return 1l;
	}

	@Override
	protected Long minusOne() {
		return -1l;
	}
}
