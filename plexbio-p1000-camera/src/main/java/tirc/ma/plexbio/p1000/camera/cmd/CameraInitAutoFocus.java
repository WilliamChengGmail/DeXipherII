package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.initAutoFocus" )
public class CameraInitAutoFocus extends Command{

	int errorCode;
	int iImgWidth;
	int iImgHeight;
	int iImgBits;
	int iMotorZBasePos;
	int iRelativeStartPos;
	int iRelativeEndPos;
	int iMotorMinMoveStep;
	
	public int getiImgWidth() {
		return iImgWidth;
	}

	public void setiImgWidth(int iImgWidth) {
		this.iImgWidth = iImgWidth;
	}

	public int getiImgHeight() {
		return iImgHeight;
	}

	public void setiImgHeight(int iImgHeight) {
		this.iImgHeight = iImgHeight;
	}

	public int getiImgBits() {
		return iImgBits;
	}

	public void setiImgBits(int iImgBits) {
		this.iImgBits = iImgBits;
	}

	public int getiMotorZBasePos() {
		return iMotorZBasePos;
	}

	public void setiMotorZBasePos(int iMotorZBasePos) {
		this.iMotorZBasePos = iMotorZBasePos;
	}

	public int getiRelativeStartPos() {
		return iRelativeStartPos;
	}

	public void setiRelativeStartPos(int iRelativeStartPos) {
		this.iRelativeStartPos = iRelativeStartPos;
	}

	public int getiRelativeEndPos() {
		return iRelativeEndPos;
	}

	public void setiRelativeEndPos(int iRelativeEndPos) {
		this.iRelativeEndPos = iRelativeEndPos;
	}

	public int getiMotorMinMoveStep() {
		return iMotorMinMoveStep;
	}

	public void setiMotorMinMoveStep(int iMotorMinMoveStep) {
		this.iMotorMinMoveStep = iMotorMinMoveStep;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override // CAMERA.setCameraShootFolder path
	public byte[] encode() {
		return  (" " + iImgWidth + " " + iImgHeight + " " + iImgBits
				+" " + iMotorZBasePos + " " + iRelativeStartPos + " " 
				+" " + iRelativeEndPos + " " + iMotorMinMoveStep).getBytes();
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
