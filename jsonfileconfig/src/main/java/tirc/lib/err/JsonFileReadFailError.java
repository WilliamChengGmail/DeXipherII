package tirc.lib.err;

public class JsonFileReadFailError extends BaseErr {

	public JsonFileReadFailError(String errmsg) {
		super("Json file read fail! Exception: " + errmsg);
	}

}
