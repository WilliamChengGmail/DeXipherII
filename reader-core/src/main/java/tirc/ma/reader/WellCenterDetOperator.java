package tirc.ma.reader;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleException;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBMotorConst;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetCurStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoUnitFromA1Req;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorShutterReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetExposureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetImagePathReq;
import tirc.ma.modules.reader.camera.intf.RCWellCenterCheckReq;
import tirc.ma.modules.reader.camera.intf.RCWellCenterDoneResp;
import tirc.ma.modules.reader.camera.intf.RCWellCenterEnterReq;
import tirc.ma.modules.reader.camera.intf.RCWellCenterEnterResp;
import tirc.ma.modules.reader.camera.intf.RCWellCenterExitReq;
import tirc.ma.modules.reader.camera.intf.RCWellCenterExitResp;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.Feature;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.PixelFormat;
/**
 * 執行圓心辨識操作 
 */
@Component
public class WellCenterDetOperator {

	private static final Logger logger = LoggerFactory.getLogger(WellCenterDetOperator.class);
	
	@Autowired 
	private ModuleManager mm;
	
	@Autowired 
	private Plate96Info defaultPlateInfo;
	
	private FramePattern pattern;
	
	public static int WELL_DIAMETER 		= 6000;		  
	public static float UM_PER_IMG_PIXEL 	= 1.058820f;  
	public static float UM_PER_MOTOR_STEP 	= 0.3125f;  
	
	//private int pre_orilocX;
	//private int pre_orilocY;
		
	//private int startStepX = 0;
	//private int startStepY = 0;
	//private int startStepZ = 0;
	
	private int a1StepX = 0;
	private int a1StepY = 0;
	private int a1StepZ = 0;
	
	private int blExpTime = 0;
	
	private int wellIdx;
	private Plate96Info plateInfo;
	
	public WellCenterDetOperator() {
	}
	
	public WellCenterDetOperator(FramePattern pattern_set) {
		this.pattern = pattern_set;
	}
	
	/**
	 * 設定well的直徑參數
	 * <BR>
	 * 預設值為6000
	 * @param value
	 */
	public void setWellDiameter(int value) {
		WELL_DIAMETER = value;
	}
	/**
	 * 設定照片中的一個像素(pixel)相當於多少micrometer(um)
	 * <BR>
	 * 預設值為1.058820f
	 * @param value
	 */
	public void setImgumperPixel(int value) {
		UM_PER_IMG_PIXEL = value;
	}
	/**
	 * 設定圓心辨識所需要的拍照模版
	 * @param pattern
	 */
	public void setPattern(FramePattern pattern) {
		this.pattern = pattern;
	}
	
	private Observable<ModuleResponse> gotoFrame(int frameIdx) {
		return Observable.defer(()->{
			LocationInPlate loc = pattern.getLocationByFrameIdx(frameIdx);
			RBMotorGotoUnitFromA1Req moveReq = new RBMotorGotoUnitFromA1Req(loc.getX(), loc.getY(), RBMotorConst.BYPASS_VALUE);
			logger.debug("****frame idx:{} - loc:({},{})", frameIdx, loc.getX(), loc.getY());
			return mm.execute(moveReq);
		});
	}
	
	private Observable<ModuleResponse> capturephoto(int frameIdx) {
		return Observable.defer(()->{
			return mm.execute(new RBMotorGetCurStepReq())
					.flatMap(resp -> {
						RBMotorStepInfoResp Resp = (RBMotorStepInfoResp) resp;
						RCWellCenterCheckReq req = new RCWellCenterCheckReq(frameIdx,
								Resp.getValue(RBMotorStepInfoResp.Type.CurPos_X_fromHome), 
								Resp.getValue(RBMotorStepInfoResp.Type.CurPos_Y_fromHome),
								true);
						
						return mm.execute(req);
					});
		});
	}
	
	private Observable<WellCenterDetInfo> initWellCenterDetParam(int stepX, int stepY)  {
		return Observable.defer(()->{

			// set parameters to the well-center algorithm
			RCWellCenterEnterReq req = new RCWellCenterEnterReq();
			req.setcenterMotorPosX(stepX);
			req.setcenterMotorPosY(stepY);
			req.setwellDiameter(WELL_DIAMETER);
			req.setmotorumperStep(UM_PER_MOTOR_STEP);
			req.setimgumperPixel(UM_PER_IMG_PIXEL);
			req.setimgBit(8);

			return mm.execute(req)
				.filter(item->item instanceof RCWellCenterEnterResp)
				.map(resp->new WellCenterDetInfo(WellCenterDetInfo.Type.DET_INIT));
			
		});

	}
	
	private Observable<WellCenterDetInfo> scanphoto() {
		
		return Observable.defer(()->{
			
			Observable<WellCenterDetInfo> obPhotoWell = Observable.range(0, pattern.size())
			.flatMap(seqIdx->{
					
				int frameIdx = pattern.getSequence()[seqIdx];
					
				return gotoFrame(frameIdx)
						.flatMap(m->{ 
							logger.debug("PhotoThread frame:{}", frameIdx);
							return capturephoto(frameIdx);
						})
						.flatMap(resp -> {
							RCWellCenterDoneResp Resp = (RCWellCenterDoneResp) resp;
							
							WellCenterDetInfo Info = new WellCenterDetInfo(WellCenterDetInfo.Type.PHOTO_CAPTURE);
							Info.setFrameIdx(frameIdx);
							Info.setphotoSaveFlag(Resp.getPhotoSave());
							Info.setphotoPath(Resp.getPhotoSave()?Resp.getPhotoPath():null);
							
							return Observable.just(Info);
						});
			},1);  // max concurrency = 1
		
			return obPhotoWell;	
		});

	}
	
	private Observable<WellCenterDetInfo> detresult()  {
		
		return Observable.defer(()->{
			RCWellCenterExitReq req = new RCWellCenterExitReq();

			return mm.execute(req)
					.flatMap(resp -> {
						if(resp instanceof RCWellCenterExitResp) {
							RCWellCenterExitResp Resp = (RCWellCenterExitResp) resp;
							
							WellCenterDetInfo Info = new WellCenterDetInfo(WellCenterDetInfo.Type.DET_RESULT);
							Info.setrealWellCenterX(Resp.getMotorCenterOffsetX());
							Info.setrealWellCenterY(Resp.getMotorCenterOffsetY());
							
							return Observable.just(Info);
						}
						else {
							return Observable.just(new WellCenterDetInfo(WellCenterDetInfo.Type.ERROR));
						}
					});
		});
		

	}
	/**
	 * 執行圓心校正
	 * 
	 * @return 圓心辨識進度
	 * @see WellCenterDetInfo
	 */
	public Observable<WellCenterDetInfo> execute()  {
		return Observable.defer(()-> {
			
			if (null==this.plateInfo)  this.plateInfo = this.defaultPlateInfo;
			
			// 取得well距離原點的step
			LocationInPlate loc = plateInfo.getWell(this.wellIdx); //well距離a1的距離(um)
			int wellStepX = (int)(this.a1StepX+loc.getX()/this.UM_PER_MOTOR_STEP); //轉換為step並加上a1
			int wellStepY = (int)(this.a1StepY+loc.getY()/this.UM_PER_MOTOR_STEP);
			
			// 計算各frame拍照位置(a1為參考原點)
			this.pattern.setCx(loc.getX());
			this.pattern.setCy(loc.getY());
			this.pattern.calculate();
			
			List<Observable<?>> observables = new ArrayList<>();
			
			RCCameraSetFeatureReq setCamFeaReq = new RCCameraSetFeatureReq();
			setCamFeaReq.setFeature(Feature.PixelFormat, PixelFormat.Mono8.name()); // 8-bit
			Observable<ModuleResponse> obSetCamFeature = mm.execute(setCamFeaReq);
	
			RCCameraSetFeatureReq restoreCamFeaReq = new RCCameraSetFeatureReq();
			restoreCamFeaReq.setFeature(Feature.PixelFormat, PixelFormat.Mono12.name()); // 12-bit
			Observable<ModuleResponse> obRestoreCamFeature = mm.execute(restoreCamFeaReq);
	
			observables.add(mm.execute(new RBMotorHomingReq(true)));
			observables.add(obSetCamFeature);
			observables.add(setCondition(0, 1, blExpTime));
			observables.add(mm.execute(new RBMotorGotoUnitFromA1Req(loc.getX(), loc.getY(), RBMotorConst.BYPASS_VALUE)));
			observables.add(mm.execute(new RBMotorGotoFromHomeReq(RBMotorConst.BYPASS_VALUE,RBMotorConst.BYPASS_VALUE, this.a1StepZ)));
			observables.add(initWellCenterDetParam(wellStepX, wellStepY)); 
			observables.add(scanphoto());
			observables.add(detresult());
			observables.add(obRestoreCamFeature);
			observables.add(setCondition(0, 0, blExpTime));			
			observables.add(mm.execute(new RBMotorGoHomeReq()));
					
			return Observable.concat(observables)
					.filter( resp -> resp instanceof WellCenterDetInfo)
					.cast(WellCenterDetInfo.class)
					.doOnComplete(()->{
						logger.info("WellCenterDetOperator stopped");
					})
					.doOnError(e->{
						logger.error("WellCenterDet exception("+e.getMessage()+")");
					})
					.doFinally(()->{
						logger.debug("WellCenterDet finally");
					});
		});
	}
	public void setWellIdx(int wellIdx) {
		this.wellIdx = wellIdx;
	}
	
	public void setA1Home(int stepX, int stepY, int stepZ) {
		this.a1StepX = stepX;
		this.a1StepY = stepY;
		this.a1StepZ = stepZ;
	}

	public void setPlateInfo(Plate96Info plateInfo) {
		this.plateInfo = plateInfo;
	}
	
	public void setExpTime(int expTime) {
		this.blExpTime = expTime;		
	}
	
	public void setImagePath(String path) {
		if (null!=path && !path.isEmpty()) {
			File f = new File(path);
			f.mkdirs();			
			try {
				mm.execute(new RCCameraSetImagePathReq(path+"\\")).blockingSubscribe();
			} catch (ModuleException e) {
				e.printStackTrace();
			}
		}
	}
	
	private Observable<ModuleResponse> setCondition(int flourShutter, int brLed, int expTime) {
		return Observable.defer(()-> {
			List<Observable<ModuleResponse>> observables = new ArrayList<>();
			// close flour shutter
			observables.add(mm.execute(new RBSetFluorShutterReq(flourShutter)));
			// turn on BrightLED
			observables.add(mm.execute(new RBSetBrightLedReq(brLed)));
			// set camera exposure
			observables.add(mm.execute(new RCCameraSetExposureReq(expTime)));
			
			return Observable.concat(observables);
		});
	}

	
}
