package tirc.lib.err;

public class JsonFileWriteFailError extends BaseErr {

	public JsonFileWriteFailError(String errmsg) {
		super("Json file write fail! Exception: " + errmsg);
	}

}
