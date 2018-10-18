package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="14" )
public class WriteMotorHomeRequest extends Command {

	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	private byte MotorHome_Flag = 1;
	
	public WriteMotorHomeRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
			Bmb_Device_DataStore.setMotorLocation_fromHome(0, 0, 0);
		}
	}
	
	public void setMotorHome(boolean Flag) {
		if(Flag)
			MotorHome_Flag = 1;
		else
			MotorHome_Flag = 0;
	}
	private byte getMotorHome() {
		return MotorHome_Flag;
	}
	
	@Override
	public byte[] encode() {
		byte[] data_write = new byte[16];
		data_write[0] = getMotorHome();
		
		return data_write;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
	}

	@Override
	public String attributeDump() {
		return null;
	}

}
