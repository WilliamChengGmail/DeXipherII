package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.initWellCenterDet" )
public class CameraInitWellCenterDet extends Command{

	int errorCode;
	int iImgWidth, iImgHeight, iImgBit, iWellDiameter_Micrometer;
	float fImage_MicrometerPerPixel, fMotor_MicrometerPerStep;	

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

	public int getiImgBit() {
		return iImgBit;
	}

	public void setiImgBit(int iImgBit) {
		this.iImgBit = iImgBit;
	}

	public int getiWellDiameter_Micrometer() {
		return iWellDiameter_Micrometer;
	}

	public void setiWellDiameter_Micrometer(int iWellDiameter_Micrometer) {
		this.iWellDiameter_Micrometer = iWellDiameter_Micrometer;
	}

	public float getfImage_MicrometerPerPixel() {
		return fImage_MicrometerPerPixel;
	}

	public void setfImage_MicrometerPerPixel(float fImage_MicrometerPerPixel) {
		this.fImage_MicrometerPerPixel = fImage_MicrometerPerPixel;
	}

	public float getfMotor_MicrometerPerStep() {
		return fMotor_MicrometerPerStep;
	}

	public void setfMotor_MicrometerPerStep(float fMotor_MicrometerPerStep) {
		this.fMotor_MicrometerPerStep = fMotor_MicrometerPerStep;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override // CAMERA.setCameraShootFolder path
	public byte[] encode() {
		return  (" " + iImgWidth + " " + iImgHeight + " " + iImgBit
				+" " + iWellDiameter_Micrometer + " " + fImage_MicrometerPerPixel + " " 
				+" " + fMotor_MicrometerPerStep).getBytes();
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
