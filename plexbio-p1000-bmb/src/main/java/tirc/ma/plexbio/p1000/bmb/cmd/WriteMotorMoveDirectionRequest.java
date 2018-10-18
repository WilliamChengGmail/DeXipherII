package tirc.ma.plexbio.p1000.bmb.cmd;

import javax.annotation.Resource;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="11" )
public class WriteMotorMoveDirectionRequest extends Command {

	private int MoveDirection_X;
	private int MoveDirection_Y;
	private int MoveDirection_Z;
	private int MoveDirection_DC;
	
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	public WriteMotorMoveDirectionRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
		}
	}
	
	public void setMotorMoveDirectionX(int val) {
		if(val>0) {
			MoveDirection_X = 1;
			Bmb_Device_DataStore.setMotorMoveDir(Bmb_Device_DataStore.Motor_X, true);
		}
		else if(val==0) {
			MoveDirection_X = 0;
			Bmb_Device_DataStore.setMotorMoveDir(Bmb_Device_DataStore.Motor_X, false);
		}
		else if(val<0) {
			if(Bmb_Device_DataStore.getMotorMoveDir(Bmb_Device_DataStore.Motor_X))
				MoveDirection_X = 1;
			else
				MoveDirection_X = 0;
		}
	}
	public void setMotorMoveDirectionY(int val) {
		if(val>0) {
			MoveDirection_Y = 1;
			Bmb_Device_DataStore.setMotorMoveDir(Bmb_Device_DataStore.Motor_Y, true);
		}
		else if(val==0) {
			MoveDirection_Y = 0;
			Bmb_Device_DataStore.setMotorMoveDir(Bmb_Device_DataStore.Motor_Y, false);
		}
		else if(val<0) {
			if(Bmb_Device_DataStore.getMotorMoveDir(Bmb_Device_DataStore.Motor_Y))
				MoveDirection_Y = 1;
			else
				MoveDirection_Y = 0;
		}
	}
	public void setMotorMoveDirectionZ(int val) {
		if(val>0) {
			MoveDirection_Z = 1;
			Bmb_Device_DataStore.setMotorMoveDir(Bmb_Device_DataStore.Motor_Z, true);
		}
		else if(val==0) {
			MoveDirection_Z = 0;
			Bmb_Device_DataStore.setMotorMoveDir(Bmb_Device_DataStore.Motor_Z, false);
		}
		else if(val<0) {
			if(Bmb_Device_DataStore.getMotorMoveDir(Bmb_Device_DataStore.Motor_Z))
				MoveDirection_Z = 1;
			else
				MoveDirection_Z = 0;
		}
	}
	public void setMotorMoveDirectionDC(int val) {
		if(val>0) {
			MoveDirection_DC = 1;
			Bmb_Device_DataStore.setMotorMoveDir(Bmb_Device_DataStore.Motor_DC, true);
		}
		else if(val==0) {
			MoveDirection_DC = 0;
			Bmb_Device_DataStore.setMotorMoveDir(Bmb_Device_DataStore.Motor_DC, false);
		}
		else if(val<0) {
			if(Bmb_Device_DataStore.getMotorMoveDir(Bmb_Device_DataStore.Motor_DC))
				MoveDirection_DC = 1;
			else
				MoveDirection_DC = 0;
		}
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
		setWriteBuf(MoveDirection_X, Write_Buf, 0, 1);
		setWriteBuf(MoveDirection_Y, Write_Buf, 1, 1);
		setWriteBuf(MoveDirection_Z, Write_Buf, 2, 1);
		setWriteBuf(MoveDirection_DC, Write_Buf, 3, 1);
		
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
