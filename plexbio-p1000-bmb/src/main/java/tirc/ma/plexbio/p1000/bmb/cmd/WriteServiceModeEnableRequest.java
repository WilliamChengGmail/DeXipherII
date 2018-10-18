package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="17" )
public class WriteServiceModeEnableRequest extends Command {

	private byte ServiceMode_Enable = 1;
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	public WriteServiceModeEnableRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
			
			// initial parameter
			if(Bmb_Device_DataStore.getSerialModeEnable())
				ServiceMode_Enable = 1;
			else
				ServiceMode_Enable = 0;
		}
	}
	
	public void setServiceModeEnable(boolean Flag) {
		Bmb_Device_DataStore.setServiceModeEnable(Flag);
		if(Flag)
			ServiceMode_Enable = 1;
		else
			ServiceMode_Enable = 0;
	}
	private byte getServiceModeEnable() {
		return ServiceMode_Enable;
	}
	
	@Override
	public byte[] encode() {
		byte[] Data_Write = new byte[16];
		Data_Write[0] = getServiceModeEnable();
		return Data_Write;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
	}

	@Override
	public String attributeDump() {
		return null;
	}

}
