package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.setBetterIdMode" )
public class CameraSetBetterIdMode extends Command{

	public final static int BOTH = 0;
	public final static int V6 = 6;
	public final static int V7 = 7;
	
	int errorCode;
	int type; 
	
	public void setEngineType(int type){
		this.type = type;
	}
	
	public int getEngineType() {
		return this.type;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override 
	public byte[] encode() {
		return  (" " + type).getBytes();
	}

	@Override 
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + ", err:" + this.getErrorCode();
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
