package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="25" )
public class ReadLowByteCalibrationDataResponse extends Command {

	private byte[] CalibrationData = new byte[15];
	
	private void setCalibrationData(byte[] Data_Buf, int offset) {
		for(int i=0;i<15;i++)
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
		sb.append( "CalibrationData_LowByte= " );
		for(int i=0;i<15; i++)
			sb.append(String.format(" %X", CalibrationData[i]));
		return sb.toString();
	}

}
