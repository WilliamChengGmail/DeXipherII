package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;

@RequestCommand( cmdID="13" )
public class WriteMotorMaximumStepSearchRequest extends Command{

	private byte MotorMaximumSearch_Flag = 1;
	
	public void setMotorMaximumStepSearch(boolean val) {
		if(val)
			MotorMaximumSearch_Flag = 1;
		else
			MotorMaximumSearch_Flag = 0;
	}
	private byte getMotorMaximumStepSearch() {
		return MotorMaximumSearch_Flag;
	}
	
	@Override
	public byte[] encode() {
		byte[] data_write = new byte[16];
		data_write[0] = getMotorMaximumStepSearch();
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
