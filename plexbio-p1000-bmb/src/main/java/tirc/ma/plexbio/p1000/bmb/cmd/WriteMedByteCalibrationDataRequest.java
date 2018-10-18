package tirc.ma.plexbio.p1000.bmb.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="23" )
public class WriteMedByteCalibrationDataRequest extends Command {

	private byte[] CalibrayionData = new byte[15];
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	public WriteMedByteCalibrationDataRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
			
			// initial parameter
			setCalibrationData(Bmb_Device_DataStore.getCalibrationData());
		}
	}
	
	public void setCalibrationData(byte[] Data) {
		if(Data.length>=36) {
			for(int i=0;i<15;i++)
				CalibrayionData[i] = Data[15+i];
			
			// write to record
			Bmb_Device_DataStore.setMedByteCalibrationData(CalibrayionData);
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
