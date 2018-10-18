package tirc.lib.err.ui;

import tirc.lib.err.BaseErr;

public class IntOutOfRangeError extends BaseErr{
	
	int input, lowerbound, upperbound;
	public IntOutOfRangeError(int input, int lowerbound, int upperbound) {
		this("Input number %d is out of range [%d, %d]");
		this.input = input;
		this.lowerbound = lowerbound;
		this.upperbound = upperbound;
	}
	
	public IntOutOfRangeError(String string) {
		super(string);
	}
	
	public Object[] getParams() {
		return new Object[] {input, lowerbound, upperbound};
	}
}
