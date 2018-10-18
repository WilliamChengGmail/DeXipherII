package tirc.lib.comm.codec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ByteCmdCodec extends CmdCodec {

	private static final Logger logger = LoggerFactory.getLogger( ByteCmdCodec.class ) ;

	public ByteCmdCodec(String packageName) {
		super(packageName);
	}

	@Override
	public Command decode(byte[] packet, int offset, int size) {
		Command cmd = newCommand( String.format("%02X", packet[offset]), packet, offset+1, size-1 ) ;
		logger.debug( "[{}] decode : CmdID=({}) " , packageName, cmd.getCmdID() );
		return cmd ;
	}

	@Override
	public byte[] encode(Command command) {
		byte[] payloadByte = command.encode();
		byte[] out = new byte[ payloadByte.length + 1];
		out[0] = (byte) Integer.valueOf( command.getCmdID(), 16 ).intValue() ;
		System.arraycopy(payloadByte, 0, out, 1, payloadByte.length);

		StringBuilder sb = new StringBuilder(256) ;
		for( int i=0; i<out.length; i++ )
			sb.append( String.format("%02X ",out[i]) ) ;
		logger.debug( "{} encode:{}", command.getClass().getSimpleName(), sb.toString() );
		return out;
	}

}
