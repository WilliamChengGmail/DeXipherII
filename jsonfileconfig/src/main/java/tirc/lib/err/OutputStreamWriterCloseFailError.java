package tirc.lib.err;

public class OutputStreamWriterCloseFailError extends BaseErr {

	public OutputStreamWriterCloseFailError(String errmsg) {
		super("Output stream writer close fail! Exception: " + errmsg);
	}

}
