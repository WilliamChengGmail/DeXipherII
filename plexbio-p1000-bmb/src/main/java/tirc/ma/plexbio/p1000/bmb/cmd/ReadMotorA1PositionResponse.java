package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="0E" )
public class ReadMotorA1PositionResponse extends Command {

	private int MotorA1Position_X;
	private int MotorA1Position_Y;
	private int MotorA1Position_Z;
	
	private int ByteComposeFunc(byte[] buf, int offset, int len) {
		int ret = 0;
		for(int i=(offset+len-1); i>(offset-1); i--){
			ret <<= 8;
            ret |= (buf[i] & 0x000000ff);
		}
		return ret;
	}
	
	private void setMotorA1PositionX(int val) {
		MotorA1Position_X = val;
	}
	public int getMotorA1PositionX() {
		return MotorA1Position_X;
	}
	
	private void setMotorA1PositionY(int val) {
		MotorA1Position_Y = val;
	}
	public int getMotorA1PositionY() {
		return MotorA1Position_Y;
	}
	
	private void setMotorA1PositionZ(int val) {
		MotorA1Position_Z = val;
	}
	public int getMotorA1PositionZ() {
		return MotorA1Position_Z;
	}
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		setMotorA1PositionX(ByteComposeFunc(buf, offset + 0, 4));
		setMotorA1PositionY(ByteComposeFunc(buf, offset + 4, 4));
		setMotorA1PositionZ(ByteComposeFunc(buf, offset + 8, 4));
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "MotorA1Position_X=" + MotorA1Position_X );
		sb.append( " ,MotorA1Position_Y=" + MotorA1Position_Y );
		sb.append( " ,MotorA1Position_Z=" + MotorA1Position_Z );
		return sb.toString();
	}
}
