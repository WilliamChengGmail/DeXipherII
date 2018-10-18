package tirc.ma.plexbio.p1000.bmb.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="21" )
public class WriteHighByteSerialNumberRequest extends Command {

	private byte[] WriteHighByteSerialNumber = new byte[9];
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	public WriteHighByteSerialNumberRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
			
			// initial parameter
			setWriteHighByteSerialNumber(Bmb_Device_DataStore.getSerialNumber());
		}
	}
	
	public void setWriteHighByteSerialNumber(byte[] SerialNumber) {
		if(SerialNumber.length>=24) {
			for(int i=0;i<9;i++)
				WriteHighByteSerialNumber[i] = SerialNumber[i+15];
			
			// write to record
			Bmb_Device_DataStore.setSerialNumberHighByte(WriteHighByteSerialNumber);
		}
	}
	private byte[] getWriteHighByteSerialNumber() {
		return WriteHighByteSerialNumber;
	}
	
	@Override
	public byte[] encode() {
		byte[] Data_Write = Arrays.copyOf(WriteHighByteSerialNumber, 16);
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
