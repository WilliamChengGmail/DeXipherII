package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="05" )
public class ReadLowByteSerialNumberResponse extends Command {

	private byte[] SerialNumber_LowByte = new byte[15];
	
	private void setSerialNumberLowByte(byte[] Data_Buf, int offset) {
		for(int i=0;i<15;i++)
			SerialNumber_LowByte[i] = Data_Buf[i+offset];
	}
	public byte[] getSerialNumberLowByte() {
		return SerialNumber_LowByte;
	}
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		setSerialNumberLowByte(buf, offset);
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "SerialNumber_LowByte= " );
		for(int i=0;i<15; i++)
			sb.append(String.format(" %X", SerialNumber_LowByte[i]));
		return sb.toString();
	}

}
