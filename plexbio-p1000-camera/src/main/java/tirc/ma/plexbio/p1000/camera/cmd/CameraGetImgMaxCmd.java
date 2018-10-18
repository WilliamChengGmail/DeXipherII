package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.getImgMax" )
public class CameraGetImgMaxCmd extends Command{

	int width_max;
	int height_max;
	int errorCode;
	
	@Override
	public byte[] encode() {
		return "".getBytes();
	}
	
	public int getWidthMax(){
		return width_max;
	}
	
	public int getHeightMax(){
		return height_max;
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
			this.width_max = Integer.parseInt(dataArray[1]);
			this.height_max = Integer.parseInt(dataArray[2]);
		}
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + " width_max: "+ width_max + " height_max: "+ height_max;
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
