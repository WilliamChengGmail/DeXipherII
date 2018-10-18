package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.setFocusAndGetEdgeValue" )
public class CameraSetFocusAndGetEdgeValueCmd extends Command{

	int focusValue;
	int errorCode;
	
	public void setFocusValue(int focusValue){
		this.focusValue = focusValue;
	}
	
	@Override
	public byte[] encode() {
		return String.format(" %d", focusValue).getBytes();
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
		if(dataArray.length >= 2)
			this.focusValue = Integer.parseInt(dataArray[1]);
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + " focusValue: "+ focusValue;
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
