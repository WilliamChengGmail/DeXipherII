package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="27" )
public class ReadHighByteCalibrationDataResponse extends Command {

private byte[] CalibrationData = new byte[6];
	
	private void setCalibrationData(byte[] Data_Buf, int offset) {
		for(int i=0;i<6;i++)
			CalibrationData[i] = Data_Buf[i+offset];
	}
	public byte[] getCalibrationData() {
		return CalibrationData;
	}
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		setCalibrationData(buf, offset);
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "CalibrationData_HighByte= " );
		for(int i=0;i<6; i++)
			sb.append(String.format(" %X", CalibrationData[i]));
		return sb.toString();
	}
}
