package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;

@RequestCommand( cmdID="25" )
public class ReadLowByteCalibrationDataRequest extends Command {

	@Override
	public byte[] encode() {
		return new byte[16];
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String attributeDump() {
		// TODO Auto-generated method stub
		return null;
	}

}
