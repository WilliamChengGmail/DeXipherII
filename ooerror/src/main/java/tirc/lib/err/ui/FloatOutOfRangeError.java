package tirc.lib.err.ui;

import tirc.lib.err.BaseErr;

public class FloatOutOfRangeError extends BaseErr{
	
	float input, lowerbound, upperbound;
	public FloatOutOfRangeError(float input, float lowerbound, float upperbound) {
		this("Input number %.2f is out of range [%.2f, %.2f]");
		this.input = input;
		this.lowerbound = lowerbound;
		this.upperbound = upperbound;
	}
	
	public FloatOutOfRangeError(String string) {
		super(string);
	}
	
	public Object[] getParams() {
		return new Object[] {input, lowerbound, upperbound};
	}
}
