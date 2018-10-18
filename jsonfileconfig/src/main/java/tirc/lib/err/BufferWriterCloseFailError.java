package tirc.lib.err;

public class BufferWriterCloseFailError extends BaseErr {

	public BufferWriterCloseFailError(String errmsg) {
		super("Buffer writer close fail! Exception: " + errmsg);
	}

}
