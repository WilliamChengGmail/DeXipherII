package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="0C" )
public class ReadMotorMovedStepResponse extends Command {

	private int MotorMovedStep_X;
	private int MotorMovedStep_Y;
	private int MotorMovedStep_Z;
	
	private int ByteComposeFunc(byte[] buf, int offset, int len) {
		int ret = 0;
		for(int i=(offset+len-1); i>(offset-1); i--){
			ret <<= 8;
            ret |= (buf[i] & 0x000000ff);
		}
		return ret;
	}
	
	private void setMotorMovedStepX(int val) {
		MotorMovedStep_X = val;
	}
	public int getMotorMovedStepX() {
		return MotorMovedStep_X;
	}
	
	private void setMotorMovedStepY(int val) {
		MotorMovedStep_Y = val;
	}
	public int getMotorMovedStepY() {
		return MotorMovedStep_Y;
	}
	
	private void setMotorMovedStepZ(int val) {
		MotorMovedStep_Z = val;
	}
	public int getMotorMovedStepZ() {
		return MotorMovedStep_Z;
	}
	
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		setMotorMovedStepX(ByteComposeFunc(buf, offset + 0, 4));
		setMotorMovedStepY(ByteComposeFunc(buf, offset + 4, 4));
		setMotorMovedStepZ(ByteComposeFunc(buf, offset + 8, 4));
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "MotorMovedStep_X=" + MotorMovedStep_X );
		sb.append( " ,MotorMovedStep_Y=" + MotorMovedStep_Y );
		sb.append( " ,MotorMovedStep_Z=" + MotorMovedStep_Z );
		return sb.toString();
	}
}
