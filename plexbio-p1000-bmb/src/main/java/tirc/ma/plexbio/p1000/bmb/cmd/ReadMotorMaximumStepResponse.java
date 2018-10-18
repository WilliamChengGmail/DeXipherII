package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="0D" )
public class ReadMotorMaximumStepResponse extends Command {

	private int MotorMaximumStep_X;
	private int MotorMaximumStep_Y;
	private int MotorMaximumStep_Z;
	
	private int ByteComposeFunc(byte[] buf, int offset, int len) {
		int ret = 0;
		for(int i=(offset+len-1); i>(offset-1); i--){
			ret <<= 8;
            ret |= (buf[i] & 0x000000ff);
		}
		return ret;
	}
	
	private void setMotorMaximumStepX(int val) {
		MotorMaximumStep_X = val;
	}
	public int getMotorMaximumStepX() {
		return MotorMaximumStep_X;
	}
	
	private void setMotorMaximumStepY(int val) {
		MotorMaximumStep_Y = val;
	}
	public int getMotorMaximumStepY() {
		return MotorMaximumStep_Y;
	}
	
	private void setMotorMaximumStepZ(int val) {
		MotorMaximumStep_Z = val;
	}
	public int getMotorMaximumStepZ() {
		return MotorMaximumStep_Z;
	}
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		setMotorMaximumStepX(ByteComposeFunc(buf, offset + 0, 4));
		setMotorMaximumStepY(ByteComposeFunc(buf, offset + 4, 4));
		setMotorMaximumStepZ(ByteComposeFunc(buf, offset + 8, 4));
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "MotorMaximumStep_X=" + MotorMaximumStep_X );
		sb.append( " ,MotorMaximumStep_Y=" + MotorMaximumStep_Y );
		sb.append( " ,MotorMaximumStep_Z=" + MotorMaximumStep_Z );
		return sb.toString();
	}

}
