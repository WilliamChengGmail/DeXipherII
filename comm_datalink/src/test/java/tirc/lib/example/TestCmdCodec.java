package tirc.lib.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.CmdCodec;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.datalink.ByteUtils;

public class TestCmdCodec extends CmdCodec {

	private static final Logger logger = LoggerFactory.getLogger( TestCmdCodec.class ) ;

	public TestCmdCodec(String prefix) {
		super(prefix);
	}

	@Override
	public Command decode(byte[] packet, int offset, int size) {
		//System.out.println(offset+ "," + size + ":" +ByteUtils.dumpBytes(packet, offset, size));
		String msg = new String(packet, offset, size);
		//System.out.println(msg);
		int separator = msg.indexOf(",");
		if(separator == -1){
			logger.warn("Decode failed! Wrong format!");
			return null;
		}

		String cmdID = msg.substring(0, separator);

		int payloadLength = msg.length()-cmdID.length()-1;

		byte[] payload = new byte[payloadLength];
		System.arraycopy(packet, separator + 1 + offset, payload, 0, payloadLength);
		//System.out.println(separator + "," + message);
		Command cmd = newCommand( cmdID, payload, 0, payload.length ) ;
		return cmd;
	}

	@Override
	public byte[] encode(Command command) {
		String cmdID = command.getCmdID() + ",";
		byte[] cmdIDByte = cmdID.getBytes();
		byte[] payloadByte = command.encode();
		byte[] out = new byte[cmdIDByte.length + payloadByte.length];
		System.arraycopy(cmdIDByte, 0, out, 0, cmdIDByte.length);
		System.arraycopy(payloadByte, 0, out, cmdIDByte.length, payloadByte.length);
		return out;
	}

}
