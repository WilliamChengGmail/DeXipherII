package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.enableShareMemory" )
public class CameraEnableShareMemory extends Command{

	int errorCode;
	int iImgWidth;
	int iImgHeight;
	String memName;
	
	public int getImgWidth() {
		return iImgWidth;
	}

	public void setImgWidth(int iImgWidth) {
		this.iImgWidth = iImgWidth;
	}

	public int getImgHeight() {
		return iImgHeight;
	}

	public void setImgHeight(int iImgHeight) {
		this.iImgHeight = iImgHeight;
	}
	
	public void setMemName(String name) {
		this.memName = name;
	}
	
	public String getMemName() {
		return memName;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override
	public byte[] encode() {
		return  (" " + iImgWidth + " " + iImgHeight + " " + memName).getBytes();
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

}
