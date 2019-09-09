package tirc.ma.plexbio.p1000.camera;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.plexbio.p1000.camera.cmd.BlockMode;
import tirc.ma.plexbio.p1000.camera.cmd.CameraAbortShoot;
import tirc.ma.plexbio.p1000.camera.cmd.CameraAfterSetFeatureValueDone;
import tirc.ma.plexbio.p1000.camera.cmd.CameraCaptureTest;
import tirc.ma.plexbio.p1000.camera.cmd.CameraChangeAlgo;
import tirc.ma.plexbio.p1000.camera.cmd.CameraCloseAlgoView;
import tirc.ma.plexbio.p1000.camera.cmd.CameraDisableShareMemory;
import tirc.ma.plexbio.p1000.camera.cmd.CameraDoAutoFocus;
import tirc.ma.plexbio.p1000.camera.cmd.CameraDoFluRecog;
import tirc.ma.plexbio.p1000.camera.cmd.CameraDoWhiteRecog;
import tirc.ma.plexbio.p1000.camera.cmd.CameraEnableShareMemory;
import tirc.ma.plexbio.p1000.camera.cmd.CameraExitAutoFocus;
import tirc.ma.plexbio.p1000.camera.cmd.CameraExitBetterId;
import tirc.ma.plexbio.p1000.camera.cmd.CameraExitWellCenterDet;
import tirc.ma.plexbio.p1000.camera.cmd.CameraGetEdgeValueCmd;
import tirc.ma.plexbio.p1000.camera.cmd.CameraGetFocusCmd;
import tirc.ma.plexbio.p1000.camera.cmd.CameraGetFocusLimitCmd;
import tirc.ma.plexbio.p1000.camera.cmd.CameraGetImgMaxCmd;
import tirc.ma.plexbio.p1000.camera.cmd.CameraGetNextMotorZPos;
import tirc.ma.plexbio.p1000.camera.cmd.CameraInit;
import tirc.ma.plexbio.p1000.camera.cmd.CameraInitAutoFocus;
import tirc.ma.plexbio.p1000.camera.cmd.CameraInitBetterId;
import tirc.ma.plexbio.p1000.camera.cmd.CameraInitWellCenterDet;
import tirc.ma.plexbio.p1000.camera.cmd.CameraKeepAlive;
import tirc.ma.plexbio.p1000.camera.cmd.CameraOpenAlgoView;
import tirc.ma.plexbio.p1000.camera.cmd.CameraOutputWellCenterOffset;
import tirc.ma.plexbio.p1000.camera.cmd.CameraPrepareToSetFeatureValue;
import tirc.ma.plexbio.p1000.camera.cmd.CameraQueryBetterIdResult;
import tirc.ma.plexbio.p1000.camera.cmd.CameraResetCamera;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetAutoFocusMode;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetBetterIdMode;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetCameraShootFolderCmd;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetFeatureValue;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetFocusAndGetEdgeValueCmd;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetFocusRegionCmd;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetInitialCenterPos;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetSequenceInput;
import tirc.ma.plexbio.p1000.camera.cmd.CameraShootCmd;
import tirc.ma.plexbio.p1000.camera.cmd.CameraShutdown;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSingleSetFeatureValue;
import tirc.ma.plexbio.p1000.camera.cmd.CameraStartNonStop;
import tirc.ma.plexbio.p1000.camera.cmd.CameraStartPreview;
import tirc.ma.plexbio.p1000.camera.cmd.CameraStopNonStop;
import tirc.ma.plexbio.p1000.camera.cmd.CameraStopPreview;
import tirc.memoryshare.MemoryShareJNI;
import tirc.memoryshare.ImageMemoryReader;

public class Camera extends PeripheralObject implements IOnlineListener {
	public static int RESOLUTION_WIDTH = 1388;
	public static int RESOLUTION_HEIGHT = 1038;
	
	private static Logger logger = LoggerFactory.getLogger(Camera.class) ;
	
	private double edgeValue;
	private String cameraShootPath;	
	private BoundLimitInfo boundInfo = new BoundLimitInfo();
	private FocusRegionLimitInfo focusRegionLimitInfo = new FocusRegionLimitInfo();
	private int nextMotorZPos;
	private int iAFProcStatus;
	private int iFocusMotorZPos;
	private int iFocusStatus;
	private long v6_lNumOfBeads;
	private long v7_lNumOfBeads;
	private List<BeadInfo> beadInfoList;
	float iCenterMotorOffsetX, iCenterMotorOffsetY;
	
	private int focusValue;
	private String cameraShootFolder;
	private final static int KEEPALIVE_CHECK_INTERVAL = 1000;
	private final static int KEEPALIVE_TIMEOUT = 6000; // <== 三秒才傳一次 這個改成4,5,6秒好了
	private KeepAliveReceiver keepAliveReceiver 
		= new KeepAliveReceiver(this.getClass().getSimpleName() + "_system", KEEPALIVE_CHECK_INTERVAL, KEEPALIVE_TIMEOUT);
	private boolean b_is_camera_online = false;
	
	private Map<String, String> cache_feature_value = new HashMap<String, String>();
	
	public final static int SUCCESS = 0;
	public final static int TIMEOUT_EXCEPTION = -2;
	public final static int CAMERA_INIT_FAIL = 10001;
	public final static int CAMERA_CAPTURE_FAIL = 10002;
	public final static int CAMERA_BAD_PARAMETER = 10003;
	public final static int CAMERA_CLOSE_FAIL = 10004;
	public final static int CAMERA_WRONG_ALGORITHM_TYPE_ERROR = 10005;
	public final static int CAMERA_FATAL_ERROR = 10006;
	public final static int CAMERA_WRONG_CAMERA_TYPE_ERROR = 10007;
	public final static int CAMERA_CREATE_FOLDER_FAIL = 10008;
	public final static int CAMERA_BUSY = 10009;
	public final static int CAMERA_UNKNOWN = 77777;
	
	public final static int CAMERA_OFF_LINE = 20001;
	public final static int CAMERA_COMM_INIT_FAIL = 20002;
	public final static int CAMERA_COMM_FAIL = 20003;
	
	public final static String PixelFormat_Mono8 = "17301505";
	public final static String PixelFormat_Mono12 = "17825797";
	public final static String PixelFormat_Mono14 = "17825829";
	
	// "for camera reset"
	public final static int CAMERA_SW_RESET_FAIL = 10201;
	protected boolean b_camera_initial_done = false;
	protected String last_camera_shooting_folder;
	protected boolean b_doing_reset = false;
	protected boolean b_previewing = false;
	protected boolean b_is_CameraWithResetFunction = false;
	// end of "for camera reset"
	
	// "for memory share"
	private boolean b_mem_share = true;
	// end of "for memory share"
	
	public class BoundLimitInfo{
		public int lowerBoundFocusValue = -9999;
		public int upperBoundFocusValue = -9999;
		public int errorCode;
	}
	
	public class FocusRegionLimitInfo{
		public int img_width_max = 0;
		public int img_height_max = 0;
	}
	
	//private boolean b_exit = false;
	
	private QueryExecutor queryExecutor = new QueryExecutor();
	private AbortExecutor abortExecutor = new AbortExecutor();
	private BetterIDExecutor betterIDExecutor = new BetterIDExecutor();
	
	protected CameraProcessController cameraProcessController;
	
	public Camera() {
		keepAliveReceiver.setListener(this);
	}
	
	public void init(String cameraShootFolder, boolean b_enable_control_camera, String workingDir, String exePath, String imageName) {
		super.init();
		this.cameraShootFolder = cameraShootFolder;
		this.last_camera_shooting_folder = cameraShootFolder;
		keepAliveReceiver.open();
		if(b_enable_control_camera) {
			cameraProcessController = new CameraProcessController();
			cameraProcessController.init(workingDir, exePath, imageName);
		}
	}
	
	public void deinit(){
		//b_exit = true;
		if(cameraProcessController!=null)
			cameraProcessController.deinit();
		keepAliveReceiver.close();
		this.reqShutDown();
	}
	
	public synchronized int setCameraShootFolder(String folder) {
		return setCameraShootFolder(folder, BlockMode.NonBlock);
	}
	
	public synchronized int setCameraShootFolder(String folder, BlockMode blockMode) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		File f = new File(folder);
		if(!f.exists())
			f.mkdirs();
		
		CameraSetCameraShootFolderCmd setCameraShootFolder = new CameraSetCameraShootFolderCmd();
		setCameraShootFolder.setPath(folder);
		setCameraShootFolder.setBlockMode(blockMode);
		int ret = commDisp.send(setCameraShootFolder);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		if(blockMode == BlockMode.Block){
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
		}
		
		this.last_camera_shooting_folder = folder;
		
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public String getCacheFeatureValue(String feature){
		return cache_feature_value.get(feature);
	}
	
	public Map<String, String> getCacheFeatureCopy(){
		return copy(cache_feature_value);
	}
	
	public void cleanFeatureValueCache(){
		cache_feature_value.clear();
	}
	
	public static Map<String, String> copy(Map<String, String> original){
	    Map<String, String> copy = new HashMap<String, String>();
	    for (Map.Entry<String, String> entry : original.entrySet()) {
	        copy.put(entry.getKey(), entry.getValue());
	    }
	    return copy;
	}
	
	public synchronized int setSingleFeatureValue(String feature, String value, BlockMode blockMode) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraSingleSetFeatureValue setFeatureValue = new CameraSingleSetFeatureValue();
		setFeatureValue.setFeature(feature);
		setFeatureValue.setValue(value);
		setFeatureValue.setBlockMode(blockMode);
		int ret = commDisp.send(setFeatureValue);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		if(blockMode == BlockMode.Block){
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
		}

		cache_feature_value.put(feature,  value);
		
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int setFeatureValueWithRetry(String feature, String value, BlockMode blockMode) {
		return this.setFeatureValue(feature, value, blockMode);
	}

	public synchronized int prepareToSetFeatureValueWithRetry(BlockMode blockMode) {
		return this.prepareToSetFeatureValue(blockMode);
	}

	public synchronized int afterSetFeatureValueDoneWithRetry(BlockMode blockMode) {
		return this.afterSetFeatureValueDone(blockMode);
	}
	
	public synchronized int setFeatureValue(String feature, String value, BlockMode blockMode) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraSetFeatureValue setFeatureValue = new CameraSetFeatureValue();
		setFeatureValue.setFeature(feature);
		setFeatureValue.setValue(value);
		setFeatureValue.setBlockMode(blockMode);
		int ret = commDisp.send(setFeatureValue);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		if(blockMode == BlockMode.Block){
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
		}

		cache_feature_value.put(feature,  value);
		
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int prepareToSetFeatureValue(BlockMode blockMode) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraPrepareToSetFeatureValue prepareToSetFeatureValue = new CameraPrepareToSetFeatureValue();
		prepareToSetFeatureValue.setBlockMode(blockMode);
		int ret = commDisp.send(prepareToSetFeatureValue);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		if(blockMode == BlockMode.Block){
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
		}
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int afterSetFeatureValueDone(BlockMode blockMode) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraAfterSetFeatureValueDone afterSetFeatureValueDown = new CameraAfterSetFeatureValueDone();
		afterSetFeatureValueDown.setBlockMode(blockMode);
		int ret = commDisp.send(afterSetFeatureValueDown);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		if(blockMode == BlockMode.Block){
			waitForReady(60000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
		}
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int setFocusRegion(int offset_x, int offset_y, int width, int height){
		return setFocusRegion(offset_x, offset_y, width, height, BlockMode.NonBlock);
	}
	
	public synchronized int setFocusRegion(int offset_x, int offset_y, int width, int height, BlockMode blockMode) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraSetFocusRegionCmd setFocusRegion = new CameraSetFocusRegionCmd();
		setFocusRegion.setOffset_x(offset_x);
		setFocusRegion.setOffset_y(offset_y);
		setFocusRegion.setWidth(width);
		setFocusRegion.setHeight(height);
		setFocusRegion.setBlockMode(blockMode);
		int ret = commDisp.send(setFocusRegion);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		if(blockMode == BlockMode.Block){
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
		}
		
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
//	public synchronized int initAutoFocusMode() {
//		return initAutoFocusMode( BlockMode.NonBlock );
//	}
	
//	public synchronized int initAutoFocusMode( BlockMode blockMode) {
//		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
//		if (!isCameraOnline()) return CAMERA_OFF_LINE;
//		initExecution(SUCCESS);
//		
//		CameraSetAutoFocusMode cameraInitAutoFocusMode = new CameraSetAutoFocusMode();
//		cameraInitAutoFocusMode.setBlockMode(blockMode);
//		int ret = commDisp.send(cameraInitAutoFocusMode);
//		if(ret != SUCCESS){
//			logger.trace("zmq has problem! errorCode:" + ret);
//			setState(E_STATE.READY);
//			return CAMERA_COMM_FAIL;
//		}
//		
//		if(blockMode == BlockMode.Block){
//			waitForReady(1000, null); // 如果 timeout 則狀態會保持在BUSY
//			if(getState() == E_STATE.BUSY)
//				return TIMEOUT_EXCEPTION;
//		}
//		
//		setState(E_STATE.READY);
//		return this.getErrorCode();
//	}
	
	private void removeConsistentParam(Map<String, String> configs){
		
		for (Map.Entry<String, String> entry : cache_feature_value.entrySet()) {
			String value = configs.get(entry.getKey());
			if(value != null && value.equals(entry.getValue())){
				configs.remove(entry.getKey());
				logger.trace("remove param: " + entry.getKey() + "," + value);
			}
	    }
	}
	
	public synchronized int loadConfig(Map<String, String> configs){
		Map<String, String> inputConfigs = copy(configs);
		removeConsistentParam(inputConfigs);
		if(inputConfigs.size() == 0) return SUCCESS;
		
		int errcode;
		errcode = this.prepareToSetFeatureValue(BlockMode.Block);
		if(errcode != SUCCESS) return errcode;
		
		Set<String> keyset = configs.keySet();
		for(String feature : keyset){
			String value = configs.get(feature);
			errcode = this.setFeatureValue(feature, value, BlockMode.Block);
			if(errcode != Camera.SUCCESS){ 
				this.afterSetFeatureValueDone(BlockMode.Block);//失敗也要還原原本的樣子
				return errcode;
			}
		}
		
		errcode = this.afterSetFeatureValueDone(BlockMode.Block);
		return errcode;
		
//		int ret = this.prepareToSetFeatureValue(BlockMode.Block);
//		if(ret != SUCCESS) return ret;
//		ret = this.setFeatureValue("PixelFormat", "17301505", BlockMode.Block);
//		if(ret != SUCCESS) return ret;
//		ret = this.setFeatureValue("ExposureTimeAbs", "15000", BlockMode.Block);
//		if(ret != SUCCESS) return ret;
//		ret = this.setFeatureValue("Gain", "20", BlockMode.Block);
//		if(ret != SUCCESS) return ret;
//		ret = this.afterSetFeatureValueDone(BlockMode.Block);
//		return ret;
	}
	
//	public synchronized int setBestResolution(){
//		int ret = this.prepareToSetFeatureValue(BlockMode.Block);
//		if(ret != SUCCESS) return ret;
//		ret = this.setFeatureValue("PixelFormat", "17825829", BlockMode.Block); // Mono14
//		if(ret != SUCCESS){
//			this.afterSetFeatureValueDone(BlockMode.Block);
//			return ret;
//		}
//		ret = this.afterSetFeatureValueDone(BlockMode.Block);
//		return ret;
//	}
	
	public synchronized int cameraShootTest() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraCaptureTest cameraShootTest = new CameraCaptureTest();
		cameraShootTest.setBlockMode(BlockMode.Block);
		int ret = commDisp.send(cameraShootTest);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(15000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int shoot() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		cameraShootPath = null;
		initExecution(SUCCESS);
		
		CameraShootCmd cameraShoot = new CameraShootCmd();
		int ret = commDisp.send(cameraShoot);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(10000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int reqEdgeValue() {
		return this.reqEdgeValue(1000);
	}
	
	public synchronized int reqEdgeValue(int time_out) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		edgeValue = 0;
		initExecution(SUCCESS);
		
		CameraGetEdgeValueCmd getEdgeValueCmd = new CameraGetEdgeValueCmd();
		int ret = commDisp.send(getEdgeValueCmd);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(time_out, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int setFocusAndGetEdgeValue(int focusValue) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraSetFocusAndGetEdgeValueCmd setFocusAndGetEdgeValueCmd = new CameraSetFocusAndGetEdgeValueCmd();
		setFocusAndGetEdgeValueCmd.setFocusValue(focusValue);
		int ret = commDisp.send(setFocusAndGetEdgeValueCmd);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int reqFocusLimit() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		if (boundInfo.upperBoundFocusValue != -9999) return 0; // 假設focus上下界是不會變的
		initExecution(SUCCESS);
		
		CameraGetFocusLimitCmd getFocusLimit = new CameraGetFocusLimitCmd();
		int ret = commDisp.send(getFocusLimit);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int resetCamera() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraResetCamera resetCamera = new CameraResetCamera();
		resetCamera.setBlockMode(BlockMode.Block);
		int ret = commDisp.send(resetCamera);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(120000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int startPreview() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraStartPreview startPreview = new CameraStartPreview();
		startPreview.setBlockMode(BlockMode.Block);
		int ret = commDisp.send(startPreview);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(60000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		
		b_previewing = true;
		
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int stopPreview() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraStopPreview stopPreview = new CameraStopPreview();
		stopPreview.setBlockMode(BlockMode.Block);
		int ret = commDisp.send(stopPreview);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		
		b_previewing = false;
		
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int changeAlgo(String algoName) {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraChangeAlgo changeAlgo = new CameraChangeAlgo();
		changeAlgo.setAlgoName(algoName);
		int ret = commDisp.send(changeAlgo);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int startNonStop() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraStartNonStop cameraStartNonStop = new CameraStartNonStop();
		int ret = commDisp.send(cameraStartNonStop);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int stopNonStop() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraStopNonStop cameraStopNonStop = new CameraStopNonStop();
		int ret = commDisp.send(cameraStopNonStop);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int closeAlgoView() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraCloseAlgoView cameraCloseAlgoView = new CameraCloseAlgoView();
		int ret = commDisp.send(cameraCloseAlgoView);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int openAlgoView() {
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraOpenAlgoView cameraOpenAlgoView = new CameraOpenAlgoView();
		int ret = commDisp.send(cameraOpenAlgoView);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	private class QueryExecutor extends CmdExecutor{
		
		public synchronized int reqImgMax() {
			if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
			if (!isCameraOnline()) return CAMERA_OFF_LINE;
			if (focusRegionLimitInfo.img_width_max != 0) return SUCCESS; // 假設最大圖片大小是不會變的
			this.initExecution(SUCCESS);
			
			CameraGetImgMaxCmd getImgMax = new CameraGetImgMaxCmd();
			int ret = commDisp.send(getImgMax);
			if(ret != SUCCESS){
				logger.error("zmq has problem! errorCode:" + ret);
				this.setState(E_STATE.READY);
				return CAMERA_COMM_FAIL;
			}
			
			this.waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(this.getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
			return this.getErrorCode();
		}
		
	}
	
	public int reqImgMax() {
		return queryExecutor.reqImgMax();
	}
	
	private class AbortExecutor extends CmdExecutor{
		
		public synchronized int abortShoot() {
			if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
			if (!isCameraOnline()) return CAMERA_OFF_LINE;
			initExecution(SUCCESS);
			
			CameraAbortShoot cameraAbortShoot = new CameraAbortShoot();
			cameraAbortShoot.setBlockMode(BlockMode.Block);
			int ret = commDisp.send(cameraAbortShoot);
			if(ret != SUCCESS){
				logger.error("zmq has problem! errorCode:" + ret);
				setState(E_STATE.READY);
				return CAMERA_COMM_FAIL;
			}
			
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
			
			setState(E_STATE.READY);
			return this.getErrorCode();
		}
	}
	
	public int abortShoot(){
		return abortExecutor.abortShoot();
	}
	
	public synchronized int reqFocus(){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraGetFocusCmd getFocus = new CameraGetFocusCmd();
		int ret = commDisp.send(getFocus);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	/**
	 * @param iImgWidth Specifies the desired width of the input image
	 * @param iImgHeight Specifies the desired height of the input image
	 * @param iImgBits Specifies the desired bits of the input image
	 * @param iMotorZBasePos Specifies current motor z-axis position before applying the autofocus process. unit:step
	 * @param iRelativeStartPos Specifies the start z-axis position relative to the base z-axis position for the autofocus process. unit:step
	 * @param iRelativeEndPos Specifies the end z-axis position relative to the base z-axis position for the autofocus process. unit:step
	 * @param iMotorMinMoveStep
	 * @return
	 */
	public synchronized int initAutoFocus(int iImgWidth, int iImgHeight, int iImgBits,
			int iMotorZBasePos, int iRelativeStartPos, int iRelativeEndPos,	int iMotorMinMoveStep){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraInitAutoFocus initAutoFocus = new CameraInitAutoFocus();
		initAutoFocus.setiImgWidth(iImgWidth);
		initAutoFocus.setiImgHeight(iImgHeight);
		initAutoFocus.setiImgBits(iImgBits);
		initAutoFocus.setiMotorZBasePos(iMotorZBasePos);
		initAutoFocus.setiRelativeStartPos(iRelativeStartPos);
		initAutoFocus.setiRelativeEndPos(iRelativeEndPos);
		initAutoFocus.setiMotorMinMoveStep(iMotorMinMoveStep);
		int ret = commDisp.send(initAutoFocus);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int exitAutoFocus(){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraExitAutoFocus exitAutoFocus = new CameraExitAutoFocus();
		int ret = commDisp.send(exitAutoFocus);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int reqNextMotorZPos(){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraGetNextMotorZPos getNextMotorZPos = new CameraGetNextMotorZPos();
		int ret = commDisp.send(getNextMotorZPos);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int doAutoFocus(int currMotorZPos){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraDoAutoFocus doAutoFocus = new CameraDoAutoFocus();
		doAutoFocus.setiCurrMotorZPos(currMotorZPos);
		int ret = commDisp.send(doAutoFocus);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	private class BetterIDExecutor extends CmdExecutor {		
		public synchronized int initBetterId(int iImgWidth, int iImgHeight){
			if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
			if (!isCameraOnline()) return CAMERA_OFF_LINE;
			initExecution(SUCCESS);
			
			CameraInitBetterId initBetterId = new CameraInitBetterId();
			initBetterId.setiImgWidth(iImgWidth);
			initBetterId.setiImgHeight(iImgHeight);
			int ret = commDisp.send(initBetterId);
			if(ret != SUCCESS){
				logger.error("zmq has problem! errorCode:" + ret);
				setState(E_STATE.READY);
				return CAMERA_COMM_FAIL;
			}
			
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
			return this.getErrorCode();
		}
		
		public synchronized int exitBetterId(){
			if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
			if (!isCameraOnline()) return CAMERA_OFF_LINE;
			initExecution(SUCCESS);
			
			CameraExitBetterId exitBetterId = new CameraExitBetterId();
			int ret = commDisp.send(exitBetterId);
			if(ret != SUCCESS){
				logger.error("zmq has problem! errorCode:" + ret);
				setState(E_STATE.READY);
				return CAMERA_COMM_FAIL;
			}
			
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
			return this.getErrorCode();
		}
		
		public synchronized int setBetterIdMode(int type){
			if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
			if (!isCameraOnline()) return CAMERA_OFF_LINE;
			initExecution(SUCCESS);
			
			CameraSetBetterIdMode setBetterIdMode = new CameraSetBetterIdMode();
			setBetterIdMode.setEngineType(type);
			int ret = commDisp.send(setBetterIdMode);
			if(ret != SUCCESS){
				logger.error("zmq has problem! errorCode:" + ret);
				setState(E_STATE.READY);
				return CAMERA_COMM_FAIL;
			}
			
			waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
			return this.getErrorCode();
		}
		
		/**
		 * 官方建議參數似乎為：0, 1, 1, 27, 0.95f
		 * @param isCountMode			: [0]-> 檢測模式, [1]-> 計數模式
		 * @param isCheckFloArea		: [0]-> 忽略中間螢光區域瑕疵. [1]->檢測中間螢光區域瑕疵
		 * @param isFineDet				: [0]-> 不使用二次定位. [1]->使用二次定位
		 * @param detRadius				: [BMB1]->27, 可調整此參數因應
		 * @param detRadiusRatio		: [BMB1]-> 建議值為 0.9 - 0.95
		 * @return
		 */
		public synchronized int doWhiteRecog(int isCountMode, int isCheckFloArea, int isFineDet, int detRadius, float detRadiusRatio, int imageBits, String imagePath){
			if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
			if (!isCameraOnline()) return CAMERA_OFF_LINE;
			initExecution(SUCCESS);
			
			CameraDoWhiteRecog doWhiteRecog = new CameraDoWhiteRecog();
			doWhiteRecog.setIsCountMode(isCountMode);
			doWhiteRecog.setIsCheckFloArea(isCheckFloArea);
			doWhiteRecog.setIsFineDet(isFineDet);
			doWhiteRecog.setDetRadius(detRadius);
			doWhiteRecog.setDetRadiusRatio(detRadiusRatio);
			doWhiteRecog.setImagePath(imagePath);
			doWhiteRecog.setImageBits(imageBits);
			int ret = commDisp.send(doWhiteRecog);
			if(ret != SUCCESS){
				logger.error("zmq has problem! errorCode:" + ret);
				setState(E_STATE.READY);
				return CAMERA_COMM_FAIL;
			}
			
			waitForReady(60000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
			return this.getErrorCode();
		}
		
		public synchronized int doFluRecog(int fluIdx, int imageBits, String imagePath){
			if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
			if (!isCameraOnline()) return CAMERA_OFF_LINE;
			initExecution(SUCCESS);
			
			CameraDoFluRecog doFluRecog = new CameraDoFluRecog();
			doFluRecog.setFluIdx(fluIdx);
			doFluRecog.setImageBits(imageBits);
			doFluRecog.setImagePath(imagePath);;
			int ret = commDisp.send(doFluRecog);
			if(ret != SUCCESS){
				logger.error("zmq has problem! errorCode:" + ret);
				setState(E_STATE.READY);
				return CAMERA_COMM_FAIL;
			}
			
			waitForReady(60000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
			return this.getErrorCode();
		}
		
		public synchronized int queryBetterIdResult(){
			if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
			if (!isCameraOnline()) return CAMERA_OFF_LINE;
			initExecution(SUCCESS);
			
			CameraQueryBetterIdResult cameraQueryBetterIdResult = new CameraQueryBetterIdResult();
			int ret = commDisp.send(cameraQueryBetterIdResult);
			if(ret != SUCCESS){
				logger.error("zmq has problem! errorCode:" + ret);
				setState(E_STATE.READY);
				return CAMERA_COMM_FAIL;
			}
			
			waitForReady(60000, null); // 如果 timeout 則狀態會保持在BUSY
			if(getState() == E_STATE.BUSY)
				return TIMEOUT_EXCEPTION;
			return this.getErrorCode();
		}
	}
	
	public int initBetterId(int iImgWidth, int iImgHeight){
		return betterIDExecutor.initBetterId(iImgWidth, iImgHeight);
	}
	
	public int exitBetterId(){
		return betterIDExecutor.exitBetterId();
	}
	
	public int setBetterIdMode(int type) {
		return betterIDExecutor.setBetterIdMode(type);
	}
	
	public int doWhiteRecog(int isCountMode, int isCheckFloArea, int isFineDet, int detRadius, float detRadiusRatio, int imageBits, String imagePath){
		return betterIDExecutor.doWhiteRecog(isCountMode, isCheckFloArea, isFineDet, detRadius, detRadiusRatio, imageBits, imagePath);
	}
	
	public int doFluRecog(int fluIdx, int imageBits, String imagePath){
		return betterIDExecutor.doFluRecog(fluIdx, imageBits, imagePath);
	}
	
	public int queryBetterIdResult(){
		return betterIDExecutor.queryBetterIdResult();
	}
	
	public synchronized int initWellCenterDet(int iImgWidth, int iImgHeight, int iImgBit, int iWellDiameter_Micrometer,
			float fImage_MicrometerPerPixel, float fMotor_MicrometerPerStep){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraInitWellCenterDet wellCenterDet = new CameraInitWellCenterDet();
		wellCenterDet.setiImgWidth(iImgWidth);
		wellCenterDet.setiImgHeight(iImgHeight);
		wellCenterDet.setiImgBit(iImgBit);
		wellCenterDet.setiWellDiameter_Micrometer(iWellDiameter_Micrometer);
		wellCenterDet.setfImage_MicrometerPerPixel(fImage_MicrometerPerPixel);
		wellCenterDet.setfMotor_MicrometerPerStep(fMotor_MicrometerPerStep);
		int ret = commDisp.send(wellCenterDet);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int exitWellCenterDet(){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraExitWellCenterDet exitWellCenterDet = new CameraExitWellCenterDet();
		int ret = commDisp.send(exitWellCenterDet);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(5000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int setInitialCenterPos(int iCenterMotorPosX, int iCenterMotorPosY){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraSetInitialCenterPos setInitialCenterPos = new CameraSetInitialCenterPos();
		setInitialCenterPos.setiCenterMotorPosX(iCenterMotorPosX);
		setInitialCenterPos.setiCenterMotorPosY(iCenterMotorPosY);
		int ret = commDisp.send(setInitialCenterPos);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(60000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int setSequenceInput(int iSequenceNum, int iCurMotorPosX, int iCurMotorPosY, boolean bNeedSave){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraSetSequenceInput setSequenceInput = new CameraSetSequenceInput();
		setSequenceInput.setiSequenceNum(iSequenceNum);
		setSequenceInput.setiCurMotorPosX(iCurMotorPosX);
		setSequenceInput.setiCurMotorPosY(iCurMotorPosY);
		setSequenceInput.setNeed_save_img(bNeedSave);
		int ret = commDisp.send(setSequenceInput);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(60000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int outputWellCenterOffset(){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraOutputWellCenterOffset outputWellCenterOffset = new CameraOutputWellCenterOffset();
		int ret = commDisp.send(outputWellCenterOffset);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(60000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	// ==== 下列為Camera系統打開後即可執行 ====
	
	public synchronized int reqShutDown(){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraSystemOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraShutdown shutDown = new CameraShutdown();
		int ret = commDisp.send(shutDown);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return ret;
		}
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int reqInit(){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraSystemOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraInit initCmd = new CameraInit();
		int ret = commDisp.send(initCmd);
		if(ret != SUCCESS){
			logger.error("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return ret;
		}
		setState(E_STATE.READY);
		return this.getErrorCode();
	}
	
	public synchronized int enableShareMemory(int width, int height, String name){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraSystemOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraEnableShareMemory cmd = new CameraEnableShareMemory();
		cmd.setImgWidth(width);
		cmd.setImgHeight(height);
		cmd.setMemName(name);
		int ret = commDisp.send(cmd);
		if(ret != SUCCESS){
			logger.trace("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(1000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public synchronized int disableShareMemory(){
		if (null==commDisp) return CAMERA_COMM_INIT_FAIL;
		if (!isCameraSystemOnline()) return CAMERA_OFF_LINE;
		initExecution(SUCCESS);
		
		CameraDisableShareMemory cmd = new CameraDisableShareMemory();
		int ret = commDisp.send(cmd);
		if(ret != SUCCESS){
			logger.trace("zmq has problem! errorCode:" + ret);
			setState(E_STATE.READY);
			return CAMERA_COMM_FAIL;
		}
		
		waitForReady(1000, null); // 如果 timeout 則狀態會保持在BUSY
		if(getState() == E_STATE.BUSY)
			return TIMEOUT_EXCEPTION;
		return this.getErrorCode();
	}
	
	public BoundLimitInfo getBoundLimitInfo(){
		if(boundInfo.upperBoundFocusValue == -9999){
			reqFocusLimit();
		}
		return boundInfo;
	}
	
	public FocusRegionLimitInfo getFoucsRegionLimitInfo(){
		if(focusRegionLimitInfo.img_width_max == 0){
			reqImgMax();
		}
		return focusRegionLimitInfo;
	}
	
	public double getEdgeValue(){
		return edgeValue;
	}
	
	public String getCameraShootPath(){
		return cameraShootPath;
	}
	
	public Object getFocusValue() {
		return focusValue;
	}
	
	public int getNextMotorZPos() {
		return nextMotorZPos;
	}

	public int getiAFProcStatus() {
		return iAFProcStatus;
	}

	public int getiFocusMotorZPos() {
		return iFocusMotorZPos;
	}

	public int getiFocusStatus() {
		return iFocusStatus;
	}

	public long getV6lNumOfBeads() {
		return v6_lNumOfBeads;
	}
	
	public long getV7lNumOfBeads() {
		return v7_lNumOfBeads;
	}

	public List<BeadInfo> getBeadInfoList() {
		return beadInfoList;
	}

	public float getiCenterMotorOffsetX() {
		return iCenterMotorOffsetX;
	}

	public float getiCenterMotorOffsetY() {
		return iCenterMotorOffsetY;
	}

	private void checkCameraStatus(CameraKeepAlive cmd){
		if(b_is_camera_online == false && cmd.CameraIsOn()){
			b_is_camera_online = true;
			camera_online();
		}
		if(b_is_camera_online == true && cmd.CameraIsOn() == false){
			camera_offline();
			b_is_camera_online = false;
		}
	}


	@Override
	public void onReceive(Command command) {
		keepAliveReceiver.reset();
		if(!(command instanceof CameraKeepAlive)) //不顯示keepalive
			logger.info("onReceive:" + command.attributeDump());
		else{
			logger.trace("***onReceive:" + command.attributeDump());
			checkCameraStatus((CameraKeepAlive)command);
		}
		if( command instanceof CameraGetEdgeValueCmd ){
			CameraGetEdgeValueCmd cmd = (CameraGetEdgeValueCmd) command;
			edgeValue = cmd.getEdgeValue();
			this.finishExecution( cmd.getErrorCode() );
		}else if(command instanceof CameraSetFocusAndGetEdgeValueCmd){
			//系統錯誤中才會從這邊直接回來
			edgeValue = 0;
			this.finishExecution( ((CameraSetFocusAndGetEdgeValueCmd) command).getErrorCode() );
		}else if(command instanceof CameraGetFocusLimitCmd){
			CameraGetFocusLimitCmd getFocusLimit = (CameraGetFocusLimitCmd) command;
			boundInfo.errorCode = getFocusLimit.getErrorCode();
			boundInfo.lowerBoundFocusValue = getFocusLimit.getLowerBound();
			boundInfo.upperBoundFocusValue = getFocusLimit.getUpperBound();
			this.finishExecution( boundInfo.errorCode );
		}else if(command instanceof CameraShootCmd){
			CameraShootCmd cmd = (CameraShootCmd) command;
			cameraShootPath =  cmd.getPath();
			this.finishExecution( cmd.getErrorCode() );
		}else if(command instanceof CameraGetFocusCmd){
			focusValue = ((CameraGetFocusCmd) command).getFocus();
			this.finishExecution(((CameraGetFocusCmd) command).getErrorCode());
		}else if(command instanceof CameraSetCameraShootFolderCmd){
			this.finishExecution(((CameraSetCameraShootFolderCmd) command).getErrorCode());
		}else if(command instanceof CameraSetFocusRegionCmd){
			this.finishExecution(((CameraSetFocusRegionCmd) command).getErrorCode());
		}else if(command instanceof CameraSetAutoFocusMode){
			this.finishExecution(((CameraSetAutoFocusMode) command).getErrorCode());
		}else if(command instanceof CameraGetImgMaxCmd){
			CameraGetImgMaxCmd cmd = (CameraGetImgMaxCmd)command;
			focusRegionLimitInfo.img_height_max = RESOLUTION_HEIGHT;//cmd.getHeightMax();
			focusRegionLimitInfo.img_width_max  = RESOLUTION_WIDTH;//cmd.getWidthMax();
			queryExecutor.finishExecution( cmd.getErrorCode() );
		}else if(command instanceof CameraSetFeatureValue){
			this.finishExecution(((CameraSetFeatureValue) command).getErrorCode());
		}else if(command instanceof CameraSingleSetFeatureValue){
			this.finishExecution(((CameraSingleSetFeatureValue) command).getErrorCode());
		}else if(command instanceof CameraPrepareToSetFeatureValue){
			this.finishExecution(((CameraPrepareToSetFeatureValue) command).getErrorCode());
		}else if(command instanceof CameraAfterSetFeatureValueDone){
			this.finishExecution(((CameraAfterSetFeatureValueDone) command).getErrorCode());
		}else if(command instanceof CameraCaptureTest){
			this.finishExecution(((CameraCaptureTest)command).getErrorCode());
		}else if(command instanceof CameraAbortShoot){
			int errcode = ((CameraAbortShoot) command).getErrorCode();
			abortExecutor.finishExecution(errcode);
			this.finishExecution(errcode);//停止相機
		}else if(command instanceof CameraResetCamera){
			this.finishExecution(((CameraResetCamera)command).getErrorCode());
		}else if(command instanceof CameraStartPreview){
			this.finishExecution(((CameraStartPreview)command).getErrorCode());
		}else if(command instanceof CameraStopPreview){
			this.finishExecution(((CameraStopPreview)command).getErrorCode());
		}else if(command instanceof CameraChangeAlgo){
			this.finishExecution(((CameraChangeAlgo)command).getErrorCode());
		}else if(command instanceof CameraStartNonStop){
			this.finishExecution(((CameraStartNonStop)command).getErrorCode());
		}else if(command instanceof CameraStopNonStop){
			this.finishExecution(((CameraStopNonStop)command).getErrorCode());
		}else if(command instanceof CameraCloseAlgoView){
			this.finishExecution(((CameraCloseAlgoView)command).getErrorCode());
		}else if(command instanceof CameraOpenAlgoView){
			this.finishExecution(((CameraOpenAlgoView)command).getErrorCode());
		}else if(command instanceof CameraInitAutoFocus){
			this.finishExecution(((CameraInitAutoFocus)command).getErrorCode());
		}else if(command instanceof CameraExitAutoFocus){
			this.finishExecution(((CameraExitAutoFocus)command).getErrorCode());
		}else if(command instanceof CameraGetNextMotorZPos){
			CameraGetNextMotorZPos zpos = ((CameraGetNextMotorZPos)command);
			this.nextMotorZPos = zpos.getNextMotorZPos();
			this.finishExecution(zpos.getErrorCode());
		}else if(command instanceof CameraDoAutoFocus){
			CameraDoAutoFocus doAutoFocus = ((CameraDoAutoFocus)command);
			this.iAFProcStatus = doAutoFocus.getiAFProcStatus();
			this.iFocusMotorZPos = doAutoFocus.getiFocusMotorZPos();
			this.iFocusStatus = doAutoFocus.getiFocusStatus();
			this.finishExecution(doAutoFocus.getErrorCode());
		}else if(command instanceof CameraInitBetterId){
			betterIDExecutor.finishExecution(((CameraInitBetterId)command).getErrorCode());
		}else if(command instanceof CameraExitBetterId){
			betterIDExecutor.finishExecution(((CameraExitBetterId)command).getErrorCode());
		}else if(command instanceof CameraSetBetterIdMode){
			betterIDExecutor.finishExecution(((CameraSetBetterIdMode)command).getErrorCode());
		}else if(command instanceof CameraDoWhiteRecog){
			CameraDoWhiteRecog whiteRecog = (CameraDoWhiteRecog)command;
			v6_lNumOfBeads = whiteRecog.getV6lNumOfBeads();
			v7_lNumOfBeads = whiteRecog.getV7lNumOfBeads();
			//cameraShootPath = whiteRecog.getImagePath();
			betterIDExecutor.finishExecution(whiteRecog.getErrorCode());
		}else if(command instanceof CameraDoFluRecog){
			CameraDoFluRecog fluRecog = (CameraDoFluRecog)command;
			//cameraShootPath = fluRecog.getImagePath();
			betterIDExecutor.finishExecution(fluRecog.getErrorCode());
		}else if(command instanceof CameraQueryBetterIdResult){
			CameraQueryBetterIdResult betterIdResult = (CameraQueryBetterIdResult)command;
			beadInfoList = betterIdResult.getBeadInfoList();
			/*
			for(BeadInfo info:beadInfoList){
				System.out.println(info.toString());
			}
			*/
			betterIDExecutor.finishExecution(betterIdResult.getErrorCode());
		}else if(command instanceof CameraInitWellCenterDet){
			this.finishExecution(((CameraInitWellCenterDet)command).getErrorCode());
		}else if(command instanceof CameraExitWellCenterDet){
			this.finishExecution(((CameraExitWellCenterDet)command).getErrorCode());
		}else if(command instanceof CameraSetInitialCenterPos){
			this.finishExecution(((CameraSetInitialCenterPos)command).getErrorCode());
		}else if(command instanceof CameraSetSequenceInput){
			CameraSetSequenceInput setSequenceInput = (CameraSetSequenceInput)command;
			cameraShootPath = setSequenceInput.getImagePath();
			this.finishExecution(setSequenceInput.getErrorCode());
		}else if(command instanceof CameraOutputWellCenterOffset){
			CameraOutputWellCenterOffset outputWellCenterOffset = (CameraOutputWellCenterOffset)command;
			this.iCenterMotorOffsetX = outputWellCenterOffset.getiCenterMotorOffsetX();
			this.iCenterMotorOffsetY = outputWellCenterOffset.getiCenterMotorOffsetY();
			this.finishExecution(outputWellCenterOffset.getErrorCode());
		}else if(command instanceof CameraEnableShareMemory) {
			this.finishExecution(((CameraEnableShareMemory)command).getErrorCode());
		}
	}

	@Override
	public void onEvent(Event event) {
		logger.trace("onEvent:" + event.name());
	}

	@Override
	public void online() { // for camera_system
		if(cameraProcessController != null)
			cameraProcessController.setCameraSystemStatus(true);
		if(b_mem_share) {
			new Thread() {
				public void run() {
					logger.trace("enable c++ share memory");
					int ret = enableShareMemory(694, 519, "pms1_preview_mem");
					if(ret == Camera.SUCCESS) {
						logger.trace("start open file mapping");
						ImageMemoryReader.getInstance().openFileMapping(694, 519, "pms1_preview_mem");
						ImageMemoryReader.getInstance().startMonitor();
					}else {
						logger.trace("enable c++ share memory failed! errcode: {}", ret);
					}
				}
			}.start();
		}
	}

	@Override
	public void offline() { // for camera_system
		camera_offline();
		b_is_camera_online = false;
		if(b_mem_share) {
			logger.trace("deinit file mapping");
			ImageMemoryReader.getInstance().deinit();
		}
		if(cameraProcessController != null)
			cameraProcessController.setCameraSystemStatus(false);
	} 
	
	private void camera_online(){ // for camera
		logger.trace("CAMERA online!");
		b_camera_initial_done = true;		
		cleanFeatureValueCache();
		if(!b_doing_reset) {
			new Thread(){
				public void run(){
					try {
						Thread.sleep(1000);
					} catch (InterruptedException e) {
						e.printStackTrace();
					}
					setCameraShootFolder(last_camera_shooting_folder);
					reqImgMax();
					setFocusRegion(0, 0, focusRegionLimitInfo.img_width_max, focusRegionLimitInfo.img_height_max, BlockMode.Block);
				}
			}.start();
		}
	}
	
	private void camera_offline(){ // for camera
		logger.trace("CAMERA offline!");
		b_camera_initial_done = false;
	}
	
	public boolean isCameraSystemOnline(){
		return keepAliveReceiver.isOnline();
	}
	
	public boolean isCameraOnline(){
		return b_is_camera_online;
	}
}
