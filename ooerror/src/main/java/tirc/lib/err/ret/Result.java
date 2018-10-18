package tirc.lib.err.ret;

import tirc.lib.err.BaseErr;
import tirc.lib.err.BaseErrInterpreter;

public class Result<T> {
	
	private BaseErr err = null;
	private T data = null;
	
	public Result() {}
	
	public Result(T t) {
		data = t;
	}
	
	public Result(BaseErr err) {
		this.err = err;
	}
	
	public Result(T t, BaseErr err) {
		this.data = t;
		this.err = err;
	}
	
	public boolean isSuccess() {
		if(err == null)
			return true;
		else
			return false;
	}
	
	public T getData() {
		return data;
	}
	
	public BaseErr getError() {
		return err;
	}
	
	public int getErrCode() {
		return BaseErrInterpreter.getErrCode(err);
	}
	
	public String getErrMsg() {
		return BaseErrInterpreter.getErrMsg(err);
	}
	
	public String getErrToString() {
		return BaseErrInterpreter.toString(err);
	}
	
	// ======== static method ================
	
	public static Result getEmptyObj() {
		return new Result();
	}
	
}
