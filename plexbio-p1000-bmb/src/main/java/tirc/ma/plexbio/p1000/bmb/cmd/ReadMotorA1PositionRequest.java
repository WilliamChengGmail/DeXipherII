package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;

@RequestCommand( cmdID="0E" )
public class ReadMotorA1PositionRequest extends Command {

	@Override
	public byte[] encode() {
		return new byte[16];
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
	}

	@Override
	public String attributeDump() {
		return null;
	}
}
