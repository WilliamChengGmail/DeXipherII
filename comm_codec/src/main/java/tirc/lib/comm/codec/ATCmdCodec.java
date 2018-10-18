package tirc.lib.comm.codec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ATCmdCodec extends CmdCodec {

	private static final Logger logger = LoggerFactory.getLogger( ATCmdCodec.class ) ;

	public ATCmdCodec(String packageName) {
		super(packageName);
	}

	@Override
	public Command decode(byte[] packet, int offset, int size) {
		String msg = new String(packet, offset, size);
		int separator = msg.indexOf(",");
		if(separator == -1){
			logger.warn("Decode failed! Wrong format!");
			return null;
		}

		String cmdID = msg.substring(0, separator);
		int payloadLength = msg.length()-cmdID.length()-1;
		byte[] payload = new byte[payloadLength];
		System.arraycopy(packet, separator + 1 + offset, payload, 0, payloadLength);

		Command cmd = newCommand( cmdID, payload, 0, payload.length ) ;
		if(cmd != null)
			logger.debug( "[{}] decode : CmdID=({}) " , packageName, cmd.getCmdID() );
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
