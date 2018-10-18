package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.setInitialCenterPos" )
public class CameraSetInitialCenterPos extends Command{

	int errorCode;
	int iCenterMotorPosX, iCenterMotorPosY;
	
	public int getiCenterMotorPosX() {
		return iCenterMotorPosX;
	}

	public void setiCenterMotorPosX(int iCenterMotorPosX) {
		this.iCenterMotorPosX = iCenterMotorPosX;
	}

	public int getiCenterMotorPosY() {
		return iCenterMotorPosY;
	}

	public void setiCenterMotorPosY(int iCenterMotorPosY) {
		this.iCenterMotorPosY = iCenterMotorPosY;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override // CAMERA.setCameraShootFolder path
	public byte[] encode() {
		return  (" " + iCenterMotorPosX + " " + iCenterMotorPosY).getBytes();
	}

	@Override // CAMERA.setCameraShootFolder,0 <= 0 means success 目前未等待回應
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
