package tirc.lib.err;

public class JsonNoContentError extends BaseErr {

	public JsonNoContentError(String errmsg) {
		super("Json no content error! Msg: " + errmsg);
	}

}
