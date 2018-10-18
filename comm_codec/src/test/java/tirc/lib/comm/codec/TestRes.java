package tirc.lib.comm.codec;

import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand(cmdID = "01")
public class TestRes extends Command {
	private String msg ;

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	@Override
	public byte[] encode() {
		return msg.getBytes();
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		msg = new String( buf, offset, size ) ;

	}

	@Override
	public String attributeDump() {
		return "msg:"+msg;
	}
}
