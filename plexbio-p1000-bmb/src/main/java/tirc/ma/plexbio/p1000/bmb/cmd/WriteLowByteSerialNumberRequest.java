package tirc.ma.plexbio.p1000.bmb.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="15" )
public class WriteLowByteSerialNumberRequest extends Command {

	private byte[] WriteLowByteSerialNumber = new byte[15];
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	public WriteLowByteSerialNumberRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
			
			// initial parameter
			setWriteLowByteSerialNumber(Bmb_Device_DataStore.getSerialNumber());
		}
	}
	
	public void setWriteLowByteSerialNumber(byte[] SerialNumber) {
		if(SerialNumber.length>=24) {
			for(int i=0;i<15;i++)
				WriteLowByteSerialNumber[i] = SerialNumber[i];
			
			// write to record
			Bmb_Device_DataStore.setSerialNumberLowByte(WriteLowByteSerialNumber);
		}
	}
	private byte[] getWriteLowByteSerialNumber() {
		return WriteLowByteSerialNumber;
	}
	
	@Override
	public byte[] encode() {
		byte[] Data_Write = Arrays.copyOf(WriteLowByteSerialNumber, 16);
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
