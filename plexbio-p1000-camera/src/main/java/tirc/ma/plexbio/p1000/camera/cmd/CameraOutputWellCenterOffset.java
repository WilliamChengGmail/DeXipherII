package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.outputWellCenterOffset" )
public class CameraOutputWellCenterOffset extends Command{

	int errorCode;
	float iCenterMotorOffsetX, iCenterMotorOffsetY;	

	public float getiCenterMotorOffsetX() {
		return iCenterMotorOffsetX;
	}

	public void setiCenterMotorOffsetX(float iCenterMotorOffsetX) {
		this.iCenterMotorOffsetX = iCenterMotorOffsetX;
	}

	public float getiCenterMotorOffsetY() {
		return iCenterMotorOffsetY;
	}

	public void setiCenterMotorOffsetY(float iCenterMotorOffsetY) {
		this.iCenterMotorOffsetY = iCenterMotorOffsetY;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override 
	public byte[] encode() {
		return  (" ").getBytes();
	}

	@Override 
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
		this.iCenterMotorOffsetX = Float.parseFloat(dataArray[1]);
		this.iCenterMotorOffsetY = Float.parseFloat(dataArray[2]);			
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + ", err:" + this.getErrorCode() + ", iCenterMotorOffsetX:" + this.iCenterMotorOffsetX
							 + ", iCenterMotorOffsetY:" + this.iCenterMotorOffsetY;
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
