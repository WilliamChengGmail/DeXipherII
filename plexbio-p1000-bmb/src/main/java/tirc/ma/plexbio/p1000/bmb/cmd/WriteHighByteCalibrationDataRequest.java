package tirc.ma.plexbio.p1000.bmb.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="24" )
public class WriteHighByteCalibrationDataRequest extends Command {

	private byte[] CalibrayionData = new byte[6];
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	public WriteHighByteCalibrationDataRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
			
			// initial parameter
			setCalibrationData(Bmb_Device_DataStore.getCalibrationData());
		}
	}
	
	public void setCalibrationData(byte[] Data) {
		if(Data.length>=36) {
			for(int i=0;i<6;i++)
				CalibrayionData[i] = Data[30+i];
			
			// write to record
			Bmb_Device_DataStore.setLowByteCalibrationData(CalibrayionData);
		}
	}
	
	@Override
	public byte[] encode() {
		byte[] Data_Write = Arrays.copyOf(CalibrayionData, 16);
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
