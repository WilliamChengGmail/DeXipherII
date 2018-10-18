package tirc.ma.plexbio.p1000.bmb;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.CmdCodec;
import tirc.lib.comm.codec.Command;


public class P1000CmdCodec extends CmdCodec {

	private static final Logger logger = LoggerFactory.getLogger( P1000CmdCodec.class ) ;

	public P1000CmdCodec() {
		super("tirc.ma.plexbio.p1000.bmb.cmd");
	}

	@Override
	public Command decode(byte[] packet, int offset, int size) {
		Command cmd = newCommand( String.format("%02X", packet[offset]), packet, offset+1, size-1 ) ;
		logger.trace( "[{}] decode : CmdID=({}) " , packageName, cmd.getCmdID() );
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
		logger.trace( "{} encode:{}", command.getClass().getSimpleName(), sb.toString() );
		return out;
	}

}
