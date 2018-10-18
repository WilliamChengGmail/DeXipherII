package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.KEEPALIVE" )
public class CameraKeepAlive extends Command{

	int errorCode;
	int camera_on_line = 0;
	int sn = 0;

	@Override
	public byte[] encode() {
		return ("").getBytes();
	}
	
	public int getErrorCode(){
		return this.errorCode;
	}
	
	public boolean CameraIsOn(){
		if(this.camera_on_line == 1)
			return true;
		else
			return false;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
		this.camera_on_line = Integer.parseInt(dataArray[1]);
		if(dataArray.length >= 3)
			this.sn = Integer.parseInt(dataArray[2]);
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + " err:" + errorCode + " CameraIsOn:"+ this.camera_on_line + " sn:" + sn;
		return dumpStr;
	}

	@Override
	public int getPriority() {
		return 0;
	}
	
	@Override
	public boolean allowPacketLoss() {
		return false;
	}

}
