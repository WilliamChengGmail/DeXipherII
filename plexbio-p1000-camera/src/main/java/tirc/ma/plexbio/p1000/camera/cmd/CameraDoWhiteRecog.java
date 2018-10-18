package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.doWhiteRecog" )
public class CameraDoWhiteRecog extends Command{

	int errorCode;
	int isCountMode;
	int isCheckFloArea;
	int isFineDet;
	int detRadius;
	float detRadiusRatio;
	long v6_lNumOfBeads;
	long v7_lNumOfBeads;
	int imageBits;
	String imagePath;
	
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

	public int getIsCountMode() {
		return isCountMode;
	}

	public void setIsCountMode(int isCountMode) {
		this.isCountMode = isCountMode;
	}

	public int getIsCheckFloArea() {
		return isCheckFloArea;
	}

	public void setIsCheckFloArea(int isCheckFloArea) {
		this.isCheckFloArea = isCheckFloArea;
	}

	public int getIsFineDet() {
		return isFineDet;
	}

	public void setIsFineDet(int isFineDet) {
		this.isFineDet = isFineDet;
	}

	public int getDetRadius() {
		return detRadius;
	}

	public void setDetRadius(int detRadius) {
		this.detRadius = detRadius;
	}

	public float getDetRadiusRatio() {
		return detRadiusRatio;
	}

	public void setDetRadiusRatio(float detRadiusRatio) {
		this.detRadiusRatio = detRadiusRatio;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	public long getV6lNumOfBeads(){
		return v6_lNumOfBeads;
	}
	
	public long getV7lNumOfBeads(){
		return v7_lNumOfBeads;
	}
	
	@Override
	public byte[] encode() {
		return  (" " + isCountMode + " " + isCheckFloArea + " " + isFineDet
				+" " + detRadius + " " + detRadiusRatio + " " + imageBits + " " + imagePath).getBytes();
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
		if(dataArray.length >= 2)
			this.v6_lNumOfBeads = Long.parseLong(dataArray[1]);
		if(dataArray.length >= 3)
			this.v7_lNumOfBeads = Long.parseLong(dataArray[2]);
		if(dataArray.length >= 4)
			this.imagePath = dataArray[3];
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + ", err:" + this.getErrorCode() + ", v6 lNumOfBeads:" + v6_lNumOfBeads+ ", v7 lNumOfBeads:" + v7_lNumOfBeads;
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
