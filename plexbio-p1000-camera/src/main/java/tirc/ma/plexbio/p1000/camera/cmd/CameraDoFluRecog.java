package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.doFluRecog" )
public class CameraDoFluRecog extends Command{

	int errorCode;
	int fluIdx;
	String imagePath;
	int imageBits;
	
	public int getImageBits() {
		return imageBits;
	}

	public void setImageBits(int imageBits) {
		this.imageBits = imageBits;
	}

	public String getImagePath() {
		return imagePath;
	}

	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}	
	
	public int getFluIdx() {
		return fluIdx;
	}

	public void setFluIdx(int fluIdx) {
		this.fluIdx = fluIdx;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override 
	public byte[] encode() {
		return  (" " + fluIdx + " " + imageBits + " " +imagePath).getBytes();
	}

	@Override 
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);	
		if(dataArray.length >= 2)
			this.imagePath = dataArray[1];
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
