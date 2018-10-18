package tirc.lib.err;

import tirc.lib.err.BaseErr;

/**
 * Only error object that contains error code.
 * @author Jim
 *
 */
public class CommonError extends BaseErr {
	public int errcode;
	public CommonError(int errcode, String errmsg) {
		super(errmsg);
		this.errcode = errcode;
	}
	
	public int getErrcode() {
		return errcode;
	}
	public void setErrcode(int errcode) {
		this.errcode = errcode;
	}
	
	public String toString() {
		return "[" + errcode + "] " + this.getErrmsg();
	}

}
