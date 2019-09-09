package tirc.ma.plexbio.p1000.camera;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import io.reactivex.Scheduler;
import io.reactivex.exceptions.Exceptions;
import io.reactivex.schedulers.Schedulers;
import tirc.lib.comm.codec.ATCmdCodec;
import tirc.lib.comm.datalink.ByPassDataLink;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.RequestExecuteMethodNotAssigned;
import tirc.ma.modules.reader.camera.ReaderCameraModule;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusEnterDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusEnterReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusExitReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckNext;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusExitDone;
import tirc.ma.modules.reader.camera.intf.RCCameraException;
import tirc.ma.modules.reader.camera.intf.RCCameraGetResolutionDone;
import tirc.ma.modules.reader.camera.intf.RCCameraGetResolutionReq;
import tirc.ma.modules.reader.camera.intf.RCCameraGetStatusDone;
import tirc.ma.modules.reader.camera.intf.RCCameraGetStatusReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetExposureDone;
import tirc.ma.modules.reader.camera.intf.RCCameraSetExposureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureDone;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetImagePathReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.Feature;
import tirc.ma.modules.reader.camera.intf.RCCameraSetImagePathDone;
import tirc.ma.modules.reader.camera.intf.RCCameraSetPreviewDone;
import tirc.ma.modules.reader.camera.intf.RCCameraSetPreviewReq;
import tirc.ma.modules.reader.camera.intf.RCCameraTakeImageDone;
import tirc.ma.modules.reader.camera.intf.RCCameraTakeImageReq;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckFluorImageDone;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckFluorImageReq;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckStdImageDone;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckStdImageReq;
import tirc.ma.modules.reader.camera.intf.RCRecogEnterDone;
import tirc.ma.modules.reader.camera.intf.RCRecogEnterReq;
import tirc.ma.modules.reader.camera.intf.RCRecogExitDone;
import tirc.ma.modules.reader.camera.intf.RCRecogExitReq;
import tirc.ma.modules.reader.camera.intf.RCRecogGetResultDone;
import tirc.ma.modules.reader.camera.intf.RCRecogGetResultReq;
import tirc.ma.modules.reader.camera.intf.RCRecogSetBeadVersionDone;
import tirc.ma.modules.reader.camera.intf.RCRecogSetBeadVersionReq;
import tirc.ma.modules.reader.camera.intf.RCWellCenterCheckReq;
import tirc.ma.modules.reader.camera.intf.RCWellCenterDoneResp;
import tirc.ma.modules.reader.camera.intf.RCWellCenterEnterReq;
import tirc.ma.modules.reader.camera.intf.RCWellCenterEnterResp;
import tirc.ma.modules.reader.camera.intf.RCWellCenterExitReq;
import tirc.ma.modules.reader.camera.intf.RCWellCenterExitResp;
import tirc.ma.plexbio.p1000.camera.Camera.FocusRegionLimitInfo;
import tirc.ma.plexbio.p1000.camera.cmd.BlockMode;
import tirc.ma.plexbio.p1000.camera.cmd.CameraSetBetterIdMode;

@Component
public class P1000CameraModuleEntry extends ReaderCameraModule {
	
	private static final Logger logger = LoggerFactory.getLogger(P1000CameraModuleEntry.class);
	
	private static String settingFilePath = System.getProperty("user.dir") + "\\camera\\camera.properties";
	
	private ZMQCommDispatcher cameraDisp;
	private Camera camera;
	
	private ExecutorService cameraExec = Executors.newFixedThreadPool(2);
	private Scheduler cameraScheduler = Schedulers.from(cameraExec);
	
	private boolean previewEnabled = false;
	
	@Override
	public int init() {
		logger.debug("== enter init == ");
		boolean b_show_keep_alive = true;
		
		Properties setting = new Properties();
		try {
			setting.load(new FileInputStream(settingFilePath));
		} catch (Exception e) {
			logger.warn("load camera setting error, use the default value");
		}
		
		cameraDisp = new ZMQCommDispatcher(new ATCmdCodec("tirc.ma.plexbio.p1000.camera.cmd"), new ByPassDataLink()) ;
				
		String pubPort = setting.getProperty("pms1_config.camera_pub_port");
		String pullPort = setting.getProperty("pms1_config.camera_pull_port");

		if (null==pubPort || pubPort.isEmpty()) pubPort = "38555";
		if (null==pullPort || pullPort.isEmpty()) pullPort = "38554";
		
		cameraDisp.setPubUrl("tcp://*:" + pubPort);
		cameraDisp.setPullUrl("tcp://localhost:" + pullPort);
		cameraDisp.open();
		camera = new CameraWithResetFunction();
		camera.setCommDispatcher(cameraDisp);
		camera.init("d:/experiment/",
				true,
				System.getProperty("user.dir") + "\\camera\\", 
				System.getProperty("user.dir") + "\\camera\\run.bat",
				"PMS1_Camera_no_window");

		logger.debug("== exit init == ");
		return 0;
	}

	@Override
	public int destroy() {
		logger.debug("== enter clear == ");
		camera.deinit();
		cameraDisp.close();
		
		cameraExec.shutdownNow();
		
		logger.debug("== exit clear == ");
		return 0;
	}

	@Override
	public Observable<ModuleResponse> execute(ModuleRequest request) throws RequestExecuteMethodNotAssigned {
		Observable<ModuleResponse> obCameraResp = super.execute(request);				
		return obCameraResp.subscribeOn(cameraScheduler);
	}

	
	public P1000CameraModuleEntry() {
		logger.debug("set request execute method....");
		RCAutoFocusEnterReq.executeMethod 	= this::autofocus_enter;
		RCAutoFocusExitReq.executeMethod 	= this::autofocus_exit;
		RCAutoFocusCheckReq.executeMethod 	= this::autofocus_check;
		
		RCRecogEnterReq.executeMethod 			= this::recog_enter;
		RCRecogExitReq.executeMethod 			= this::recog_exit;
		RCRecogCheckStdImageReq.executeMethod 	= this::recog_check_std_image;
		RCRecogCheckFluorImageReq.executeMethod	= this::recog_check_fluor_image;
		RCRecogGetResultReq.executeMethod		= this::recog_get_result;
		RCRecogSetBeadVersionReq.executeMethod     = this::recog_set_bead_version;
		
		RCWellCenterEnterReq.executeMethod	= this::wellcenter_enter;
		RCWellCenterExitReq.executeMethod 	= this::wellcenter_exit;
		RCWellCenterCheckReq.executeMethod 	= this::wellcenter_CaptureandCheck;
		
		RCCameraTakeImageReq.executeMethod	= this::camera_take_image;
		RCCameraSetPreviewReq.executeMethod = this::camera_set_preview;
		RCCameraSetFeatureReq.executeMethod = this::camera_set_feature;
		RCCameraGetStatusReq.executeMethod  = this::camera_get_status;
		RCCameraSetExposureReq.executeMethod = this::camera_set_exposure;
		RCCameraSetImagePathReq.executeMethod = this::camera_set_image_path;
		RCCameraGetResolutionReq.executeMethod = this::camera_get_resolution;
	}
	
	
	private RCCameraException createCameraException(int err) {
		
		if (Camera.SUCCESS==err) return null;
		
		RCCameraException.Reason reason = RCCameraException.Reason.CAMERA_ERROR;
		switch (err) {		
		case Camera.CAMERA_BAD_PARAMETER:
			reason = RCCameraException.Reason.CAMERA_BAD_PARAMETER; 
			break;
		case Camera.CAMERA_CAPTURE_FAIL:
			reason = RCCameraException.Reason.CAMERA_CAPTURE_FAIL; 
			break;
		case Camera.CAMERA_COMM_FAIL:
			reason = RCCameraException.Reason.CAMERA_COMM_FAIL; 
			break;
		case Camera.CAMERA_COMM_INIT_FAIL:
			reason = RCCameraException.Reason.CAMERA_COMM_INIT_FAIL; 
			break;
		case Camera.CAMERA_OFF_LINE:
			reason = RCCameraException.Reason.CAMERA_OFF_LINE;
			break;
		case Camera.CAMERA_INIT_FAIL:
			reason = RCCameraException.Reason.CAMERA_INIT_FAIL;
			break;
		case Camera.TIMEOUT_EXCEPTION:
			reason = RCCameraException.Reason.CAMERA_TIMEOUT_EXCEPTION;
			break;		
		default:			
			if (err<=-10000 && err>=-19999) {
				reason = RCCameraException.Reason.BEAD_DET_RECOG_ERROR;
			} else if (err<=-20000 && err>=-29999) {
				reason = RCCameraException.Reason.WELL_CENTER_DET_ERROR;
			} else if (err<=-30000 && err>=-39999) {
				reason = RCCameraException.Reason.AUTOFOCUS_ERROR;				
			} else {
				reason = RCCameraException.Reason.CAMERA_ERROR;
			}
			break;
		}
		
		RCCameraException exception = new RCCameraException(reason, err);
		
		return exception;
	}
	
	public Observable<ModuleResponse> autofocus_enter(ModuleRequest request) {
		
		return Observable.fromCallable(()->{

			logger.debug("autofocus_enter....");

			RCAutoFocusEnterReq param = (RCAutoFocusEnterReq)request;
				FocusRegionLimitInfo focusRegionLimitInfo = camera.getFoucsRegionLimitInfo();
				int ret = camera.initAutoFocus(
						focusRegionLimitInfo.img_width_max,
						focusRegionLimitInfo.img_height_max, 
						param.getImgBits(), 
						param.getBasePos(), 
						param.getRelativeStartPos(), 
						param.getRelativeEndPos(),
						param.getMinMoveStep());
				if (Camera.SUCCESS != ret) {
					throw (createCameraException(ret));
				}
				
				ret = camera.reqNextMotorZPos();
				if (Camera.SUCCESS != ret) {
					throw (createCameraException(ret));
				}
				int init_pos = camera.getNextMotorZPos();
				
				RCAutoFocusEnterDone done = new RCAutoFocusEnterDone();
				done.setPos(init_pos);
				
				return done;
			});
	}
	
	public Observable<ModuleResponse> autofocus_exit(ModuleRequest request) {
		
		return Observable.fromCallable(()->{

			logger.debug("autofocus_exit....");
			
			int ret = camera.exitAutoFocus();
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			return new RCAutoFocusExitDone();
		});
	}
	
	public Observable<ModuleResponse> autofocus_check(ModuleRequest request) {
		
		return Observable.fromCallable(()->{

			logger.debug("autofocus_check....");

			int pos = ((RCAutoFocusCheckReq)request).getPos();

			int ret = camera.doAutoFocus(pos);
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			if (1==camera.getiAFProcStatus()) { //focus finished
				RCAutoFocusCheckDone resp = new RCAutoFocusCheckDone();
				resp.setStatus(camera.getiFocusStatus());
				resp.setPos(camera.getiFocusMotorZPos());
				return resp;
			} else {
				ret = camera.reqNextMotorZPos();
				if (Camera.SUCCESS != ret) {
					throw (createCameraException(ret));
				}
				RCAutoFocusCheckNext resp = new RCAutoFocusCheckNext();
				resp.setPos(camera.getNextMotorZPos());
				return resp;
			}
			
		});
	}
	
	
	public Observable<ModuleResponse> recog_enter(ModuleRequest request) {
		
		return Observable.fromCallable(()->{

			logger.debug("recog_enter....");

			FocusRegionLimitInfo focusRegionLimitInfo = camera.getFoucsRegionLimitInfo();
			int ret = camera.initBetterId(
					focusRegionLimitInfo.img_width_max, 
					focusRegionLimitInfo.img_height_max);
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			return new RCRecogEnterDone();
		});

	}

	public Observable<ModuleResponse> recog_exit(ModuleRequest request) {
		
		return Observable.fromCallable(()->{

			logger.debug("recog_exit....");

			int ret = camera.exitBetterId();
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			return new RCRecogExitDone();
		});
	}
	
	public Observable<ModuleResponse> recog_check_std_image(ModuleRequest request) {
		
		return Observable.fromCallable(()->{

			logger.debug("recog_check_std_image....");

			RCRecogCheckStdImageReq param = (RCRecogCheckStdImageReq)request;
			int ret = camera.doWhiteRecog(
					param.getCountMode(), 
					param.getCheckFloArea(), 
					param.getFineDet(), 
					param.getDetRadius(), 
					param.getDetRadiusRatio(),
					param.getImageBits(),
					param.getPath());
			
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			long v6_num = camera.getV6lNumOfBeads();
			long v7_num = camera.getV7lNumOfBeads();
			
			RCRecogCheckStdImageDone imgDone = new RCRecogCheckStdImageDone();
			if (v6_num>0) imgDone.setNumOfBead(BeadVersionEnum.V6, v6_num);
			if (v7_num>0) imgDone.setNumOfBead(BeadVersionEnum.V7, v7_num);
			return imgDone;			
		});
	}
	
	public Observable<ModuleResponse> recog_check_fluor_image(ModuleRequest request) {
		
		return Observable.fromCallable(()->{

			logger.debug("recog_check_fluor_image....");

			RCRecogCheckFluorImageReq param = (RCRecogCheckFluorImageReq)request;

			int ret = camera.doFluRecog(
					param.getIndex(), 
					param.getImageBits(), 
					param.getPath());
			
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			} 
			RCRecogCheckFluorImageDone imgDone = new RCRecogCheckFluorImageDone();
			return imgDone;		
		});
	}

	public Observable<ModuleResponse> recog_get_result(ModuleRequest request) {
		
		return Observable.fromCallable(()->{

			logger.debug("recog_get_result....");

			int ret = camera.queryBetterIdResult();
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			List<BeadInfo> infoList = camera.getBeadInfoList();
			RCRecogGetResultDone recogResult = new RCRecogGetResultDone();
			recogResult.setInfoList(infoList);
			return recogResult;
		});
	}
	
	private int getBeadVersionConst(BeadVersionEnum version) {
		int value = CameraSetBetterIdMode.BOTH;
		switch (version) {
		case UNKNOWN:
			value = CameraSetBetterIdMode.BOTH;
			break;
		case V6:
			value = CameraSetBetterIdMode.V6;
			break;
		case V7:
			value = CameraSetBetterIdMode.V7;
			break;
		}
		return value;
	}
	
	private BeadVersionEnum getBeadVersionEnum(int version) {
		BeadVersionEnum value = BeadVersionEnum.UNKNOWN;
		switch (version) {
		case CameraSetBetterIdMode.BOTH:
			value = BeadVersionEnum.UNKNOWN;
			break;
		case CameraSetBetterIdMode.V6:
			value = BeadVersionEnum.V6;
			break;
		case CameraSetBetterIdMode.V7:
			value = BeadVersionEnum.V7;
			break;
		}
		return value;
	}
	
	private Observable<ModuleResponse> recog_set_bead_version(ModuleRequest request) {
		return Observable.fromCallable(()->{
			logger.debug("recog_set_bead_version");
			RCRecogSetBeadVersionReq param = (RCRecogSetBeadVersionReq)request;
			int version = getBeadVersionConst(param.getBeadVersion());
			int ret = camera.setBetterIdMode(version);
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			RCRecogSetBeadVersionDone done = new RCRecogSetBeadVersionDone();
			return done;
		});
	}	
	
	private Observable<ModuleResponse> wellcenter_enter(ModuleRequest request) {
		return Observable.fromCallable(()->{

			logger.debug("wellcenter_enter....");

			RCWellCenterEnterReq param = (RCWellCenterEnterReq)request;
			FocusRegionLimitInfo focusRegionLimitInfo = camera.getFoucsRegionLimitInfo();
			int ret = camera.initWellCenterDet(
					focusRegionLimitInfo.img_width_max,
					focusRegionLimitInfo.img_height_max, 
					param.getimgBit(), 
					param.getwellDiameter(), 
					param.getimgumperPixel(), 
					param.getmotorumperStep());
			
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			
			ret = camera.setInitialCenterPos(
					param.getcenterMotorPosX(),
					param.getcenterMotorPosY());
			
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}

			RCWellCenterEnterResp done = new RCWellCenterEnterResp();
			
			return done;
		});
	}
	
	private Observable<ModuleResponse> wellcenter_CaptureandCheck(ModuleRequest request) {
		return Observable.fromCallable(()->{
			logger.debug("wellcenter_CaptureandCheck....");
			
			RCWellCenterCheckReq param = (RCWellCenterCheckReq)request;
			int ret = camera.setSequenceInput(
					param.getseqNum(), 
					param.getcurMotorPosX(), 
					param.getcurMotorPosY(),
					param.getImgSaveFlag());

			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			
			RCWellCenterDoneResp done = new RCWellCenterDoneResp();
			done.setPhotoSave(param.getImgSaveFlag());
			if(param.getImgSaveFlag())
				done.setPhotoPath(camera.getCameraShootPath());
	
			return done;
		});
	}

	private Observable<ModuleResponse> wellcenter_exit(ModuleRequest request) {
		return Observable.fromCallable(()->{
			logger.debug("wellcenter_exit....");
			
			int ret = camera.outputWellCenterOffset();
			
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			
			RCWellCenterExitResp done = new RCWellCenterExitResp();
			done.setMotorCenterOffsetX(camera.getiCenterMotorOffsetX());
			done.setMotorCenterOffsetY(camera.getiCenterMotorOffsetY());
			
			ret = camera.exitWellCenterDet();
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			
			return done;
		});
	}
	
	
	private Observable<ModuleResponse> camera_take_image(ModuleRequest request) {
		return Observable.fromCallable(()->{
			logger.debug("camera_take_image....");
			
			int ret = Camera.SUCCESS;
			
			ret = camera.shoot();
			
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			
			String path = camera.getCameraShootPath();
			RCCameraTakeImageDone done = new RCCameraTakeImageDone();
			done.setImagePath(path);
			return done;
		});
	}

	private Observable<ModuleResponse> camera_set_preview(ModuleRequest request) {
				
		return Observable.fromCallable(()->{
			
			boolean enable = ((RCCameraSetPreviewReq)request).isEnable();
			
			logger.debug("camera_set_preview({})", enable);
			
			int ret = Camera.SUCCESS;
			
			if (enable) {
				ret =  camera.startPreview();
			} else { 
				ret = camera.stopPreview();
			}
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			
			this.previewEnabled = enable;
			
			return new RCCameraSetPreviewDone();
			
		});
	}

	private Observable<ModuleResponse> camera_set_feature(ModuleRequest request) {
		
		return Observable.fromCallable(()->{
 			// safe version
			logger.debug("camera_set_feature");
			
			int ret = camera.prepareToSetFeatureValueWithRetry(BlockMode.Block);
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			
			Map<RCCameraSetFeatureReq.Feature, String> features = ((RCCameraSetFeatureReq)request).getFeatures();
			
			for (Entry<Feature, String> feature: features.entrySet()) {
				Feature fk = feature.getKey();
				String  fv = feature.getValue();
				
				// handle special features
				if (Feature.PixelFormat==fk) {
					switch(RCCameraSetFeatureReq.PixelFormat.valueOf(fv)){
					case Mono8:
						fv = Camera.PixelFormat_Mono8;
						break;
					case Mono12:
						fv = Camera.PixelFormat_Mono12;
						break;
					case Mono14:
						fv = Camera.PixelFormat_Mono14;
						break;
					}
				} 
				// set feature
				ret = camera.setFeatureValueWithRetry(fk.name(), fv, BlockMode.Block);
				if (Camera.SUCCESS != ret) {
					logger.error("set camera feature error:({},{})(ret:{})", fk, fv, ret);
					break;
				}
			}
			
			ret = camera.afterSetFeatureValueDoneWithRetry(BlockMode.Block);
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			return (ModuleResponse)new RCCameraSetFeatureDone();

		});
	}
	
	private Observable<ModuleResponse> camera_set_exposure(ModuleRequest request) {
		return Observable.fromCallable(()->{
						
			long expTime = ((RCCameraSetExposureReq)request).getTime();		
			logger.debug("camera_set_exposure:"+expTime);
			int	ret = Camera.SUCCESS;
			
			// Jim(20180817):切換之後要照片，但是狀態還沒更新，需要重新設定記憶體，確保照片不會出錯。
			ret = camera.setSingleFeatureValue(RCCameraSetFeatureReq.Feature.ExposureTimeAbs.name(), String.valueOf(expTime), BlockMode.Block);

			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			return new RCCameraSetExposureDone();
		});
	}
	
	private Observable<ModuleResponse> camera_get_status(ModuleRequest request) {
		
		return Observable.fromCallable(()->{
			boolean online = camera.isCameraOnline();
			RCCameraGetStatusDone status = new RCCameraGetStatusDone();
			status.putStatus(RCCameraGetStatusDone.Type.CAMERA_ONLINE, Boolean.valueOf(online));
			return status;
		});
				
	}
	
	private Observable<ModuleResponse> camera_set_image_path(ModuleRequest request) {
		return Observable.fromCallable(()->{
			String path = ((RCCameraSetImagePathReq)request).getImagePath();
			logger.debug("camera_set_image_path:"+path);
			int ret = camera.setCameraShootFolder(path);
			if (Camera.SUCCESS != ret) {
				throw (createCameraException(ret));
			}
			return new RCCameraSetImagePathDone();			
		});
	}
	
	private Observable<ModuleResponse> camera_get_resolution(ModuleRequest request) {
		RCCameraGetResolutionDone resolution = new RCCameraGetResolutionDone();
		FocusRegionLimitInfo info = camera.getFoucsRegionLimitInfo();
		resolution.setWidth(Camera.RESOLUTION_WIDTH);
		resolution.setHeight(Camera.RESOLUTION_HEIGHT);
		resolution.setUm_per_pixel(1.058820f); //1.0369185f
		return Observable.just(resolution);
	}
	
}
