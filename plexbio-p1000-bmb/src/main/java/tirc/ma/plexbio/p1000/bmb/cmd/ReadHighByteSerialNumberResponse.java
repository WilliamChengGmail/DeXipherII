package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="0F" )
public class ReadHighByteSerialNumberResponse extends Command {

	private byte[] SerialNumber_HighByte = new byte[9];
	
	private void setSerialNumberHighByte(byte[] Data_Buf, int offset) {
		for(int i=0;i<9;i++)
			SerialNumber_HighByte[i] = Data_Buf[i+offset];
	}
	public byte[] getSerialNumberHighByte() {
		return SerialNumber_HighByte;
	}
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		setSerialNumberHighByte(buf, offset);
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "SerialNumber_HighByte= " );
		for(int i=0;i<9; i++)
			sb.append(String.format(" %X", SerialNumber_HighByte[i]));
		return sb.toString();
	}

}
