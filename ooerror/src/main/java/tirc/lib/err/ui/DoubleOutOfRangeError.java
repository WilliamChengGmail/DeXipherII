package tirc.lib.err.ui;

import tirc.lib.err.BaseErr;

public class DoubleOutOfRangeError extends BaseErr{
	
	double input, lowerbound, upperbound;
	public DoubleOutOfRangeError(double input, double lowerbound, double upperbound) {
		this("Input number %.2f is out of range [%.2f, %.2f]");
		this.input = input;
		this.lowerbound = lowerbound;
		this.upperbound = upperbound;
	}
	
	public DoubleOutOfRangeError(String string) {
		super(string);
	}
	
	public Object[] getParams() {
		return new Object[] {input, lowerbound, upperbound};
	}
}
