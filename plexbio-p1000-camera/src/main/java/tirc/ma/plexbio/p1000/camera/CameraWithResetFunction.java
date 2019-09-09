package tirc.ma.plexbio.p1000.camera;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.ma.plexbio.p1000.camera.cmd.BlockMode;

public class CameraWithResetFunction extends Camera {
	
	private static Logger logger = LoggerFactory.getLogger(CameraWithResetFunction.class) ;
	
	private final static int MAX_RESET_TIME = 100;
	private final static int CAMERA_SW_RESET_INTERVAL = 1000;
	private final static int CAMERA_SW_RESET_TIMEOUT = 60000;
	private final static int CAMERA_BUSY_WAIT_TIME = 5000;
	private static int ret = 0;
	
	private int doResetCamera(){		
		b_doing_reset = true;
//		this.b_camera_initial_done = false;
		
		Map<String, String> configs = getCacheFeatureCopy();
				
//		int ret = doSWReset();
//		if(checkError(ret)) return ret;
		
//		ret = waitForResetDone(CAMERA_SW_RESET_TIMEOUT);
//		if(checkError(ret)) return ret;
		
		ret = doResetVimba();
		if(checkError(ret)) { 
			logger.error("doResetVimba fail {}", ret);
			return ret;		
		}
		
		ret = reloadConfig(configs);
		if(checkError(ret)) { 
			logger.error("reloadConfig fail {}", ret);
			return ret;}
		
		ret = super.setCameraShootFolder(last_camera_shooting_folder);
		if(checkError(ret)) {
			logger.error("setCameraShootFolder fail {}", ret);
			return ret;
		}
		
		if(b_previewing) {
			ret = super.startPreview();
			if(checkError(ret)) {
				logger.error("startPreview fail {}", ret);
				return ret;
			}
		}
		
		b_doing_reset = false;
		return ret;
	}
	
	private int doSWReset(){
		if(cameraProcessController == null)
			return CAMERA_SW_RESET_FAIL;
		
		cameraProcessController.shutdown();
		try {
			Thread.sleep(CAMERA_SW_RESET_INTERVAL);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		cameraProcessController.open();
		return SUCCESS;
	}
	
	private int doResetVimba(){
		return super.resetCamera();
	}
	
	private int waitForResetDone(int timeout){
		long startTime = System.currentTimeMillis();	
		while(!this.b_camera_initial_done){
			if ( System.currentTimeMillis() - startTime >= timeout) return TIMEOUT_EXCEPTION;
			try {
				Thread.sleep(100);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		return SUCCESS;
	}
	
	public int doSoftWareResetCamera() {
		b_doing_reset = true;
		b_camera_initial_done = false;
		int ret = doSWReset();
		if(checkError(ret)) return ret;
		
		ret = waitForResetDone(CAMERA_SW_RESET_TIMEOUT);
		if(checkError(ret)) return ret;
		b_doing_reset = false;
		return SUCCESS;
	}
	
	private int reloadConfig(Map<String, String> configs){
		super.cleanFeatureValueCache();
		//再用super的setFeature把快取的feature設定回去
		return super.loadConfig(configs);
	}
	
	public boolean checkError(int ret) {
		if(ret != SUCCESS){ 
			b_doing_reset = false; 
			return true; 
		}
		return false;
	}
	
	public void executeCmd(Runnable runnable){
		int repeat = 0;
		runnable.run();
		while( ret == TIMEOUT_EXCEPTION || ret == CAMERA_CAPTURE_FAIL || ret == CAMERA_BUSY){
			if(repeat == MAX_RESET_TIME)
				break;
			
			if( ret == CAMERA_BUSY ) {
				logger.error("== CameraBusy wait start ==");
				sleep(CAMERA_BUSY_WAIT_TIME);
				logger.error("== CameraBusy wait end ==");
			}else {
				logger.error("== ResetCamera start ==");
				if(doResetCamera() != SUCCESS){
					ret = CAMERA_SW_RESET_FAIL;
					logger.error("== ResetCamera fail ==");
					break;
				}
				logger.error("== ResetCamera end ==");
			}
			
			runnable.run();
			repeat++;
		}
	}
	
	private void sleep(int time){
		try {
			Thread.sleep(time);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public synchronized int shoot(){
		executeCmd(() -> ret = super.shoot());
		return ret;
	}
	
	@Override 
	public synchronized int doAutoFocus(int currMotorZPos){
		executeCmd(() -> ret = super.doAutoFocus(currMotorZPos));
		return ret;
	}

	@Override
	public synchronized int setSingleFeatureValue(String feature, String value, BlockMode blockMode) {
		executeCmd(() -> ret = super.setSingleFeatureValue(feature, value, blockMode));
		return ret;
	}

	@Override
	public synchronized int startPreview() {
		executeCmd(() -> ret = super.startPreview());
		return ret;
	}

	@Override
	public synchronized int stopPreview() {
		executeCmd(() -> ret = super.stopPreview());
		return ret;
	}

	@Override
	public synchronized int initAutoFocus(int iImgWidth, int iImgHeight, int iImgBits, int iMotorZBasePos,
			int iRelativeStartPos, int iRelativeEndPos, int iMotorMinMoveStep) {
		executeCmd(() -> ret = super.initAutoFocus(iImgWidth, iImgHeight, iImgBits, iMotorZBasePos, iRelativeStartPos, iRelativeEndPos,
				iMotorMinMoveStep));
		return ret;
	}

	@Override
	public synchronized int exitAutoFocus() {
		executeCmd(() -> ret = super.exitAutoFocus());
		return ret;
	}

	@Override
	public synchronized int initWellCenterDet(int iImgWidth, int iImgHeight, int iImgBit, int iWellDiameter_Micrometer,
			float fImage_MicrometerPerPixel, float fMotor_MicrometerPerStep) {
		executeCmd(() -> ret = super.initWellCenterDet(iImgWidth, iImgHeight, iImgBit, iWellDiameter_Micrometer, fImage_MicrometerPerPixel,
				fMotor_MicrometerPerStep));
		return ret;
	}

	@Override
	public synchronized int exitWellCenterDet() {
		executeCmd(() -> ret = super.exitWellCenterDet());
		return ret;
	}

	@Override
	public synchronized int setInitialCenterPos(int iCenterMotorPosX, int iCenterMotorPosY) {
		executeCmd(() -> ret = super.setInitialCenterPos(iCenterMotorPosX, iCenterMotorPosY));
		return ret;
	}

	@Override
	public synchronized int setSequenceInput(int iSequenceNum, int iCurMotorPosX, int iCurMotorPosY,
			boolean bNeedSave) {
		executeCmd(() -> ret = super.setSequenceInput(iSequenceNum, iCurMotorPosX, iCurMotorPosY, bNeedSave));
		return ret;
	}

	@Override
	public synchronized int reqNextMotorZPos() {
		executeCmd(() -> ret = super.reqNextMotorZPos());
		return ret;
	}

	public synchronized int setFeatureValueWithRetry(String feature, String value, BlockMode blockMode) {
		executeCmd(() -> ret = super.setFeatureValue(feature, value, blockMode));
		return ret;
	}

	public synchronized int prepareToSetFeatureValueWithRetry(BlockMode blockMode) {
		executeCmd(() -> ret = super.prepareToSetFeatureValue(blockMode));
		return ret;
	}

	public synchronized int afterSetFeatureValueDoneWithRetry(BlockMode blockMode) {
		executeCmd(() -> ret = super.afterSetFeatureValueDone(blockMode));
		return ret;
	}
	
	
	
	
}
