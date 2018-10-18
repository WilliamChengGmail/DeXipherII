package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.setSequenceInput" )
public class CameraSetSequenceInput extends Command{

	int errorCode;
	int iSequenceNum, iCurMotorPosX, iCurMotorPosY;
	boolean need_save_img = false;
	String imagePath;

	public int getiSequenceNum() {
		return iSequenceNum;
	}

	public void setiSequenceNum(int iSequenceNum) {
		this.iSequenceNum = iSequenceNum;
	}
	
	public String getImagePath() {
		return imagePath;
	}

	public void setImagePath(String imagePath) {
		this.imagePath = imagePath;
	}	

	public int getiCurMotorPosX() {
		return iCurMotorPosX;
	}

	public void setiCurMotorPosX(int iCurMotorPosX) {
		this.iCurMotorPosX = iCurMotorPosX;
	}

	public int getiCurMotorPosY() {
		return iCurMotorPosY;
	}

	public void setiCurMotorPosY(int iCurMotorPosY) {
		this.iCurMotorPosY = iCurMotorPosY;
	}

	public boolean isNeed_save_img() {
		return need_save_img;
	}

	public void setNeed_save_img(boolean need_save_img) {
		this.need_save_img = need_save_img;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override // CAMERA.setCameraShootFolder path
	public byte[] encode() {
		int i_need_save = 0;
		if(need_save_img)
			i_need_save = 1;
		return  (" " + iSequenceNum + " " + iCurMotorPosX + " " + iCurMotorPosY + " " + i_need_save).getBytes();
	}

	@Override // CAMERA.setCameraShootFolder,0 <= 0 means success 目前未等待回應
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
		String dumpStr = getClass().getSimpleName() + ", err:" + this.getErrorCode() + ", path:"+ this.getImagePath();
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
