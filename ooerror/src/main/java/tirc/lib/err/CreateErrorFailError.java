package tirc.lib.err;

import tirc.lib.err.BaseErr;

public class CreateErrorFailError extends BaseErr{

	public CreateErrorFailError(String msg) {
		super("Create error object fail error! Exception: " + msg);
	}

}
