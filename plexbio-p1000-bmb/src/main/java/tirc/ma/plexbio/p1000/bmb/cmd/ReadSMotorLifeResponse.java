package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="09" )
public class ReadSMotorLifeResponse extends Command {

	private long MotorMoveDistance_S = 0;
	
	private void setMotorMoveDistance_S(long val) {
		MotorMoveDistance_S = val;
	}
	public long getMotorMoveDistance_S() {
		return MotorMoveDistance_S;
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
						
		setMotorMoveDistance_S(ret);		
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "MotorMoveDistance_S=" + MotorMoveDistance_S );
		return sb.toString();
	}
}
