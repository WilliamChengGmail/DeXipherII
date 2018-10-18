package tirc.lib.err;

public class PrepareCipherFailError extends BaseErr {

	public PrepareCipherFailError(String errmsg) {
		super("Prepare cipher fail! Exception: " + errmsg);
	}

}
