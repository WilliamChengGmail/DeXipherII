package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.doAutoFocus" )
public class CameraDoAutoFocus extends Command{

	int errorCode;
	int iCurrMotorZPos;
	int iAFProcStatus;
	int iFocusMotorZPos;
	int iFocusStatus;
	
	public int getiCurrMotorZPos() {
		return iCurrMotorZPos;
	}

	public void setiCurrMotorZPos(int iCurrMotorZPos) {
		this.iCurrMotorZPos = iCurrMotorZPos;
	}

	public int getiAFProcStatus() {
		return iAFProcStatus;
	}

	public void setiAFProcStatus(int iAFProcStatus) {
		this.iAFProcStatus = iAFProcStatus;
	}

	public int getiFocusMotorZPos() {
		return iFocusMotorZPos;
	}

	public void setiFocusMotorZPos(int iFocusMotorZPos) {
		this.iFocusMotorZPos = iFocusMotorZPos;
	}

	public int getiFocusStatus() {
		return iFocusStatus;
	}

	public void setiFocusStatus(int iFocusStatus) {
		this.iFocusStatus = iFocusStatus;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override 
	public byte[] encode() {
		return  (" " + iCurrMotorZPos).getBytes();
	}

	@Override 
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
		if(dataArray.length >= 2)
			this.iAFProcStatus = Integer.parseInt(dataArray[1]);
		if(dataArray.length >= 4 ){
			this.iFocusStatus = Integer.parseInt(dataArray[2]);
			this.iFocusMotorZPos = Integer.parseInt(dataArray[3]);
		}
			
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + ", err:" + this.getErrorCode() + ", iAFProcStatus:" + this.getiAFProcStatus()
							 + ", iFocusStatus:" + this.getiFocusStatus() + ", iFocusMotorZPos:" + this.getiFocusMotorZPos();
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
