package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="06" )
public class ReadXMotorLifeResponse extends Command {

	private long MotorMoveDistance_X = 0;
	
	private void setMotorMoveDistance_X(long val) {
		MotorMoveDistance_X = val;
	}
	public long getMotorMoveDistance_X() {
		return MotorMoveDistance_X;
	}
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		
		// compose the byte array
		long ret =0;
		for (int i = 7; i >= 0; i--) {
			ret <<= 8;
			ret |= (buf[i+offset] & 0x000000ff);
		}
				
		setMotorMoveDistance_X(ret);
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "MotorMoveDistance_X=" + MotorMoveDistance_X );
		return sb.toString();
	}

}
