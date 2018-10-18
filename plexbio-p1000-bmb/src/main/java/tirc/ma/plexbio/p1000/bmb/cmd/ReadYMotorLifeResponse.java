package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="07" )
public class ReadYMotorLifeResponse extends Command {

	private long MotorMoveDistance_Y = 0;
	
	private void setMotorMoveDistance_Y(long val) {
		MotorMoveDistance_Y = val;
	}
	public long getMotorMoveDistance_Y() {
		return MotorMoveDistance_Y;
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
						
		setMotorMoveDistance_Y(ret);		
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "MotorMoveDistance_Y=" + MotorMoveDistance_Y );
		return sb.toString();
	}

}
