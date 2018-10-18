package tirc.lib.err;

public class JsonMappingExceptionError extends BaseErr {

	public JsonMappingExceptionError(String errmsg) {
		super("Json mapping exception error! Msg: " + errmsg);
	}

}
