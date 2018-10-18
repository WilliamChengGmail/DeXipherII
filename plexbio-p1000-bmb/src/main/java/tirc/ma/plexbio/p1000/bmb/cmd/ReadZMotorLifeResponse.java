package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="08" )
public class ReadZMotorLifeResponse extends Command {

	private long MotorMoveDistance_Z = 0;
	
	private void setMotorMoveDistance_Z(long val) {
		MotorMoveDistance_Z = val;
	}
	public long getMotorMoveDistance_Z() {
		return MotorMoveDistance_Z;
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
						
		setMotorMoveDistance_Z(ret);		
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "MotorMoveDistance_Z=" + MotorMoveDistance_Z );
		return sb.toString();
	}

}
