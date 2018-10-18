package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="EF" )
public class WriteCommandResponse extends Command {

	byte[] data_rec = new byte[16];
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		for(int i=0;i<size;i++)
			data_rec[i] = buf[offset+i];
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "get buf : ");
		for(int i=0;i<data_rec.length;i++)
			sb.append( " " + data_rec[i]);
		return sb.toString();
	}

}
