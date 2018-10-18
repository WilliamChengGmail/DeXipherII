package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.getFocusLimit" )
public class CameraGetFocusLimitCmd extends Command{

	int low;
	int up;
	int errorCode;
	
	@Override
	public byte[] encode() {
		return "".getBytes();
	}
	
	public int getLowerBound(){
		return low;
	}
	
	public int getUpperBound(){
		return up;
	}
	
	public int getErrorCode(){
		return this.errorCode;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
		if(dataArray.length >= 3){
			this.low = Integer.parseInt(dataArray[1]);
			this.up = Integer.parseInt(dataArray[2]);
		}
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + " low: "+ low + " up: "+ up;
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
