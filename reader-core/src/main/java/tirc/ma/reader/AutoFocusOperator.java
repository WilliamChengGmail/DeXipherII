package tirc.ma.reader;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBMotorConst;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorShutterReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckNext;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusEnterDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusEnterReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusExitReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.Feature;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.PixelFormat;

/**
 *  執行自動對焦操作
 *
 */
@Component
public class AutoFocusOperator {
	
	private static final Logger logger = LoggerFactory.getLogger(AutoFocusOperator.class);
	
	/**
	 * 對焦逾期時間
	 */
	public static final long AF_TIMEOUT = 60000; // ms
	
	private int range		=  1200;
	private int minMove 	=  10;
	private int exposure    =  18000;
	private int base	    =  0; 

	@Autowired 
	private ModuleManager mm;
	
	public AutoFocusOperator() {
	}
	/**
	 * 取得標準對焦範圍
	 * @return
	 */
	public int getRange() {
		return range;
	}
	/**
	 * 設定標準對焦範圍
	 * @param range 對焦範圍(單位:步，預設:1200)
	 */
	public void setRange(int range) {
		this.range = range;
	}
	
	/**
	 * 取得最小移動距離
	 * @return
	 */
	public int getMinMove() {
		return minMove;
	}
	/**
	 * 設定最小移動距離 
	 * @param minMove 最小移動距離(單位:步，預設:10)
	 */
	public void setMinMove(int minMove) {
		this.minMove = minMove;
	}
	/**
	 * 取得對焦使用的曝光值
	 * @return
	 */
	public int getExposure() {
		return exposure;
	}
	/**
	 * 設定對焦使用的曝光值
	 * @param exposure 曝光值 (單位:ms, 預設:18000)
	 */
	public void setExposure(int exposure) {
		this.exposure = exposure;
	}
	/**
	 * 取得對焦初始位置
	 * @return
	 */
	public int getBase() {
		return base;
	}
	/**
	 * 設定對焦初始位置
	 * @param base 初始位置 (單位:步)
	 */
	public void setBase(int base) {
		this.base = base;
	}
	
	private Observable<ModuleResponse> prepare() {
		
		List<Observable<ModuleResponse>> observables = new ArrayList<>();

		// close flour shutter
		observables.add(mm.execute(new RBSetFluorShutterReq(0)));
		// turn on BrightLED
		observables.add(mm.execute(new RBSetBrightLedReq(1)));
		// set camera parameters 
		RCCameraSetFeatureReq feaReq = new RCCameraSetFeatureReq();
		feaReq.setFeature(Feature.PixelFormat, PixelFormat.Mono8.name()); // 8-bit
		feaReq.setFeature(Feature.ExposureTimeAbs, String.valueOf(exposure)); // exposure 		
		observables.add(mm.execute(feaReq));

		return Observable.concat(observables).takeLast(1);			
	} 
	
	private Observable<Integer> init()  {
				
		RCAutoFocusEnterReq afInitReq = new RCAutoFocusEnterReq();		
		afInitReq.setImgBits(8);
		afInitReq.setBasePos(base);
		afInitReq.setRelativeStartPos(range);
		afInitReq.setRelativeEndPos(range*(-1));
		afInitReq.setMinMoveStep(minMove);
		Observable<ModuleResponse> obInitAutoFocus = mm.execute(afInitReq);
		
		return obInitAutoFocus
				.cast(RCAutoFocusEnterDone.class)
				.map(done->done.getPos());
		
	} 

	private Observable<ModuleResponse> deinit()  {
		
		//restore camera to 12bit
		RCCameraSetFeatureReq feaReq = new RCCameraSetFeatureReq();
		feaReq.setFeature(Feature.PixelFormat, PixelFormat.Mono12.name());
		
		Observable<ModuleResponse> obSetFeature = mm.execute(feaReq);
		Observable<ModuleResponse> obDeinitAutoFocus = mm.execute(new RCAutoFocusExitReq());
		
		return Observable.concat(obSetFeature, obDeinitAutoFocus).takeLast(1);

	}

	private Observable<AutoFocusProgress> check(int pos) {

		AtomicInteger nextPos = new AtomicInteger(pos);
		AtomicLong startTime = new AtomicLong(0);
		AtomicLong executeTime = new AtomicLong(0);
		
		Observable<ModuleResponse> obGotoZ = Observable.fromCallable(()->nextPos.get())
				.flatMap(z->{
					RBMotorGotoFromHomeReq moveReq = new RBMotorGotoFromHomeReq(
							RBMotorConst.BYPASS_VALUE, 
							RBMotorConst.BYPASS_VALUE, 
							z);
					return mm.execute(moveReq);
				});
		
		Observable<ModuleResponse> obAFCheck =  Observable.fromCallable(()->nextPos.get())
				.flatMap(z->{
					return mm.execute(new RCAutoFocusCheckReq(z));
				});

		List<Observable<ModuleResponse>> observables = new ArrayList<>();		
		observables.add(obGotoZ);
		observables.add(obAFCheck);
		
		return Observable.concat(observables)
			.doOnSubscribe(d->{ 				
				if (0==startTime.get()) startTime.set(System.currentTimeMillis());
			})
			.repeatWhen(completed->completed.delay(0,TimeUnit.MILLISECONDS))  //repeat 
			.takeUntil(resp->{
				// check finished
				if (resp instanceof RCAutoFocusCheckDone) return true;
				// check timeout				
				if (executeTime.get()>AF_TIMEOUT) {
					logger.error("run autofocus timeout");
					return true;
				} else {
					return false;
				}
			})  //stop condition
			.flatMap(resp->{				
				AutoFocusProgress ret = null;
				
				// check timeout
				if (!(resp instanceof RCAutoFocusCheckDone)) {
					executeTime.set(System.currentTimeMillis()-startTime.get()); // update execute time
					//logger.debug("focus time:"+executeTime.get());
					if (executeTime.get()>AF_TIMEOUT) {					
						ret = new AutoFocusProgress(AutoFocusProgress.Type.FAILED, -2);
					};
				}	
				
				if (null==ret) {
					// emit autofocus progress event
					if (resp instanceof RCAutoFocusCheckNext) {
						RCAutoFocusCheckNext chkResp = (RCAutoFocusCheckNext)resp;
						nextPos.set(chkResp.getPos());  // set next position
						ret = new AutoFocusProgress(AutoFocusProgress.Type.SEARCHING, chkResp.getPos());
					} else if (resp instanceof RCAutoFocusCheckDone) {
						RCAutoFocusCheckDone doneResp = (RCAutoFocusCheckDone)resp;
						if (doneResp.getStatus()>0) { //success
							ret = new AutoFocusProgress(AutoFocusProgress.Type.SUCCESS, doneResp.getPos());
						} else { //failed
							logger.error("autofocus failed");
							ret = new AutoFocusProgress(AutoFocusProgress.Type.FAILED, -1);
						}
					} 
				}
				
				if (null==ret) {
					return Observable.empty();
				} else {
					if (AutoFocusProgress.Type.SUCCESS==ret.getType()){
						nextPos.set(ret.getPos());
						//goto the best z position
						return Observable.concat(obGotoZ, Observable.just(ret))
								.filter(n -> n instanceof AutoFocusProgress)
								.cast(AutoFocusProgress.class);
					} else {
						return Observable.just(ret);
					}
				}

			});

	}
	/**
	 * 執行對焦操作
	 * @return 對焦進度回報
	 * 
	 * @see AutoFocusProgress
	 */
	public Observable<AutoFocusProgress> execute()  {
		
		return prepare()
			.flatMap(m->init())
			.flatMap(pos->check(pos))
			.flatMap(resp->{
					switch(resp.getType()){
					case FAILED:
					case SUCCESS:
						return deinit().flatMap(m->Observable.just(resp));
					default:
						return Observable.just(resp);
					}
				});
				
	}

}
