package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="18" )
public class WriteA1PositionRequest extends Command {

	private int A1Position_X = 0;
	private int A1Position_Y = 0;
	private int A1Position_Z = 0;
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	public WriteA1PositionRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
			
			// initial parameter
			A1Position_X = Bmb_Device_DataStore.getA1Position(Bmb_Device_DataStore.Motor_X);
			A1Position_Y = Bmb_Device_DataStore.getA1Position(Bmb_Device_DataStore.Motor_Y);
			A1Position_Z = Bmb_Device_DataStore.getA1Position(Bmb_Device_DataStore.Motor_Z);
		}
	}
	
	public void setA1PositionX(int val) {
		A1Position_X = val;
	}
	
	public void setA1PositionY(int val) {
		A1Position_Y = val;
	}
	
	public void setA1PositionZ(int val) {
		A1Position_Z = val;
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
		setWriteBuf(A1Position_X, Write_Buf, 0, 4);
		setWriteBuf(A1Position_Y, Write_Buf, 4, 4);
		setWriteBuf(A1Position_Z, Write_Buf, 8, 4);
		
		if(Bmb_Device_DataStore!=null)
			Bmb_Device_DataStore.setA1Position(A1Position_X, A1Position_Y, A1Position_Z);
		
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
