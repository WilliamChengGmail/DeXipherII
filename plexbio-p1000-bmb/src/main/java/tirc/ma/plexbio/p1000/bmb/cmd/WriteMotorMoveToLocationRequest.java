package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;

@RequestCommand( cmdID="10" )
public class WriteMotorMoveToLocationRequest extends Command {

	private int MoveLocation_X = 0;
	private int MoveLocation_Y = 0;
	private int MoveLocation_Z = 0;
	
	public void setMotorMoveLocationX(int val) {
		MoveLocation_X = val;
	}
	
	public void setMotorMoveLocationY(int val) {
		MoveLocation_Y = val;
	}
	
	public void setMotorMoveLocationZ(int val) {
		MoveLocation_Z = val;
	}
	
	private void setWriteBuf(int val, byte[] buf, int offset, int len) {
		for(int i=offset; i<(offset+len); i++) {
			buf[i] = (byte) (val & 0x000000FF);
			val >>= 8;
		}
	}
	
	@Override
	public byte[] encode() {
		byte[] Write_Buf = new byte[16];
		setWriteBuf(MoveLocation_X, Write_Buf, 0, 4);
		setWriteBuf(MoveLocation_Y, Write_Buf, 4, 4);
		setWriteBuf(MoveLocation_Z, Write_Buf, 8, 4);
		return Write_Buf;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		
	}

	@Override
	public String attributeDump() {
		
		return null;
	}

}
