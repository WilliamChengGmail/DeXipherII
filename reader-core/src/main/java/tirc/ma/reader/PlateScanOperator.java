package tirc.ma.reader;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.graphhopper.jsprit.analysis.toolbox.Plotter;
import com.graphhopper.jsprit.core.algorithm.VehicleRoutingAlgorithm;
import com.graphhopper.jsprit.core.algorithm.box.Jsprit;
import com.graphhopper.jsprit.core.problem.Location;
import com.graphhopper.jsprit.core.problem.VehicleRoutingProblem;
import com.graphhopper.jsprit.core.problem.job.Service;
import com.graphhopper.jsprit.core.problem.solution.VehicleRoutingProblemSolution;
import com.graphhopper.jsprit.core.problem.solution.route.VehicleRoute;
import com.graphhopper.jsprit.core.problem.solution.route.activity.TourActivity;
import com.graphhopper.jsprit.core.problem.vehicle.VehicleImpl;
import com.graphhopper.jsprit.core.problem.vehicle.VehicleType;
import com.graphhopper.jsprit.core.problem.vehicle.VehicleTypeImpl;
import com.graphhopper.jsprit.core.problem.vehicle.VehicleImpl.Builder;
import com.graphhopper.jsprit.core.util.Solutions;

import io.reactivex.Observable;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.ReplaySubject;
import io.reactivex.subjects.Subject;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBMotorConst;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoUnitFromA1Req;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingReq;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorShutterReq;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;
import tirc.ma.modules.reader.camera.intf.RCCameraException;
import tirc.ma.modules.reader.camera.intf.RCCameraSetExposureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetImagePathReq;
import tirc.ma.modules.reader.camera.intf.RCCameraTakeImageDone;
import tirc.ma.modules.reader.camera.intf.RCCameraTakeImageReq;
import tirc.ma.reader.PlateScanContext.State;

/**
 * 
 * This PlateScanOperator used for scanning wells and recognizing beads.
 * User can prepare a PlateScanSetting to setup this operator.   
 * 
 * @see PlateScanSetting
 * @see PlateScanContext
 * @see PlateScanProgress
 * @see AutoFocusOperator
 * @see RecogOperator
 * @see ModuleManager
 * @see Plate96Info
 */
@Component
public class PlateScanOperator {
	private static Logger logger = LoggerFactory.getLogger(PlateScanOperator.class) ;

	//the estimated time for processing a signal well	 
	private static int WELL_PROCESSING_TIME = 40; //seconds

	// the estimated time for motor homing
	private static int HOMING_TIME = 60; //seconds
	
	@Autowired 
	private ModuleManager mm;
	@Autowired
	private AutoFocusOperator afOperator; 
	@Autowired
	private RecogOperator recogOperator;
	@Autowired 
	private Plate96Info plateInfo;
	@Autowired 
	private PlateScanContext context;
	
	private int prevFocusedWellIdx = -1; 
	private int prevFocusedWellPosZ = -1;
	private boolean reqCancel = false; 
	
	private PlateScanSetting setting;
	
	
	//the following variables are used for checking the well bead version.
	private List<FrameScanResult> unhandled_frame_results = new ArrayList<>();
	private List<List<BeadInfo>> unhandled_frame_beads_v6 = new ArrayList<>();
	private List<List<BeadInfo>> unhandled_frame_beads_v7 = new ArrayList<>();
	private BeadVersionEnum wellBeadVersion = BeadVersionEnum.UNKNOWN;
	
	// event queue for the recognize thread. 	
	private Subject<PlateScanResult> recogSubject; 

	public PlateScanSetting getSetting() {
		return this.setting;
	}
	/**
	 * 設定掃描的參數
	 * 
	 * @param setting 掃描參數
	 */
	public void setSetting(PlateScanSetting setting) {
		this.setting = setting;
	}
	
	// 根據目前要對焦的的well與前一個對焦成功的well的距離，決定適合的對焦範圍
	private int calcFocusRange(int wellIdx) {
		//尚未有well對焦成功，使用預設範圍
		if (prevFocusedWellIdx<0 || prevFocusedWellPosZ<0) 	return setting.getRangeZ();
		
		int prevCol = prevFocusedWellIdx%12;
		int prevRow = prevFocusedWellIdx/12;
		int curCol = wellIdx%12;
		int curRow = wellIdx/12;
		
		//與前一個對焦成功well距離過遠，使用預設範圍
		if (Math.abs(curCol-prevCol)>2 || Math.abs(curRow-prevRow)>2) return setting.getRangeZ();
		
		//與前一個對焦成功well在合理距離內，使用稍小範圍加速對焦
		return this.setting.getAdjRangeZ();
	}
	
	// 移動到well的(x,y)的座標及開始對焦的z軸位置 
	private Observable<ModuleResponse> gotoWell(int index)  {
		return Observable.defer(()-> {
			
			int zstep = setting.getBaseZ();  // first well use standard z-position
			int zrange = setting.getRangeZ();  // first well use standard z-range
			
			// 先前有對焦成功過，調整z對焦位置及對焦範圍
			if (prevFocusedWellIdx>=0 && prevFocusedWellPosZ>0) {  
				zstep = this.prevFocusedWellPosZ;
				zrange = calcFocusRange(index);
			}
			
			// (optional) 移動到開始對焦的位置，減少一次zrange移動的時間
			zstep += zrange; 

			LocationInPlate loc = plateInfo.getWell(index);
			
			// 計算拍照的位置
			setting.getPattern().setCx(loc.getX());
			setting.getPattern().setCy(loc.getY());
			setting.getPattern().calculate();
			
			List<Observable<ModuleResponse>> observables = new ArrayList<>();			
			// goto well (x,y)
			RBMotorGotoUnitFromA1Req xyMoveReq = new RBMotorGotoUnitFromA1Req(loc.getX(), loc.getY(), RBMotorConst.BYPASS_VALUE);
			observables.add(mm.execute(xyMoveReq));

			// goto z step
			RBMotorGotoFromHomeReq zMoveReq = new RBMotorGotoFromHomeReq(RBMotorConst.BYPASS_VALUE,RBMotorConst.BYPASS_VALUE, zstep);
			observables.add(mm.execute(zMoveReq));
			
			return Observable.concat(observables).takeLast(1);
		});
	}
	
	// 移動到指定的拍照位置
	private Observable<ModuleResponse> gotoFrame(int frameIdx) {
		return Observable.defer(()->{
			LocationInPlate loc = setting.getPattern().getLocationByFrameIdx(frameIdx);
			RBMotorGotoUnitFromA1Req moveReq = new RBMotorGotoUnitFromA1Req(loc.getX(), loc.getY(), RBMotorConst.BYPASS_VALUE);
			return mm.execute(moveReq);
		});
	}
	
	// 執行對焦操作
	private Observable<Boolean> doFocus(int wellIdx, int frameIdx, boolean znoise) {
		return Observable.defer(() -> {
			int zstep = setting.getBaseZ();  // first well use standard z-position 
			int zrange = setting.getRangeZ();  // first well use standard z-range
			
			// 先前有對焦成功過，調整z對焦位置及對焦範圍
			if (prevFocusedWellIdx>=0 && prevFocusedWellPosZ>=0) {
				zstep = this.prevFocusedWellPosZ;
				zrange = calcFocusRange(wellIdx);
			} 
		
			if (znoise) {
				int zv = ThreadLocalRandom.current().nextInt(-100, 100);
				logger.info("znoise:{}", zv);
				zstep = zstep + zv;
			}
			
			logger.info("well:{} frame:{} - focus base:{} range:{}",wellIdx, frameIdx, zstep, zrange);
			
			afOperator.setBase(zstep);
			afOperator.setRange(zrange);
			afOperator.setExposure(setting.getStdExpTime());
			
			return afOperator.execute()
				.filter(p->{
					if (reqCancel) { 
						throw new ReaderException(ReaderException.ReasonType.USER_CANCEL); 
					}
					return (AutoFocusProgress.Type.SUCCESS==p.getType())||(AutoFocusProgress.Type.FAILED==p.getType());
				})
				.map(p->{
					if (AutoFocusProgress.Type.SUCCESS==p.getType()) {
						//對焦成功，記錄相關設定值，稍後對焦使用
						prevFocusedWellIdx = wellIdx;
						prevFocusedWellPosZ = p.getPos();
						return true;
					} else {
						return false;
					}
				});
		});

	}
	
	// 執行拍照
	private Observable<FrameScanResult> doShoot() {
		return Observable.defer(()->{
			FrameScanResult frameResult = new FrameScanResult();
			
			return Observable.concat(
					takeStdImage().doOnNext(path->frameResult.setStdImgPath(path)),
					takeFluImage().doOnNext(path->frameResult.addFluImgPath(path)),
					Observable.just(frameResult)
				)
				.filter(resp->{
					if (reqCancel) { 
						throw new ReaderException(ReaderException.ReasonType.USER_CANCEL); 
					}
					return resp instanceof FrameScanResult;
				})
				.cast(FrameScanResult.class);
					
		});
	}
	
	// 拍攝白光相片
	private Observable<String> takeStdImage()  {
		return Observable.defer(()-> {
			List<Observable<ModuleResponse>> observables = new ArrayList<>();
	
			// close flour shutter
			// turn on BrightLED
			// set feature
			observables.add(setCondition(0,1,setting.getStdExpTime()));
			// take image
			RCCameraTakeImageReq takeImgReq = new RCCameraTakeImageReq();
			observables.add(mm.execute(takeImgReq));
			
			return Observable.concat(observables)
					.filter(resp->resp instanceof RCCameraTakeImageDone)
					.cast(RCCameraTakeImageDone.class)
					.map(resp->resp.getImagePath());	
		});
	}
	
	// 拍攝螢光照片 (多張)
	private Observable<String> takeFluImage() {
		return Observable.defer(()->{
			
			return Observable.range(0, setting.getFluorExpTimeList().length)
				.flatMap(idx->{
					// open flour shutter
					// turn off BrightLED
					// set feature
					Observable<ModuleResponse> obSetFeature = setCondition(1,0,setting.getFluorExpTimeList()[idx]);
					// take image
					Observable<ModuleResponse> obTakeImage = mm.execute(new RCCameraTakeImageReq());
					return Observable.concat(obSetFeature,obTakeImage);
				},1)
				.filter(resp->resp instanceof RCCameraTakeImageDone)
				.cast(RCCameraTakeImageDone.class)
				.map(resp->resp.getImagePath());
			
		});
	}
	
	// 拍攝well照片
	private Observable<PlateScanProgress> photoWell(int wellIdx) {

		return Observable.defer(() -> {
			context.setCurPhotoWellIdx(wellIdx);
			
			WellScanResult wellResult = new WellScanResult();
			wellResult.setWellIdx(wellIdx);
			wellResult.setRowNum(setting.getPattern().getRowNum());
			wellResult.setColNum(setting.getPattern().getColNum());

			// next well event 
			PlateScanProgress nextWellProgress = new PlateScanProgress();
			nextWellProgress.setWellIdx(wellIdx);
			nextWellProgress.setType(PlateScanProgress.Type.GOTO_WELL);
			Observable<PlateScanProgress> obNextWell = Observable.just(nextWellProgress);
					
			// goto well
			Observable<PlateScanProgress> obGotoWell = gotoWell(wellIdx)
					.map(m->{
						// emit progress (WELL_READY)
						PlateScanProgress progress = new PlateScanProgress();
						progress.setWellIdx(wellIdx);
						progress.setType(PlateScanProgress.Type.WELL_READY);
						return progress;
					});
			
			// try to find well focus position
			Observable<Boolean> obDoFocus = Observable.range(0, 8)
				.flatMap(count->Observable.defer(()->{
					logger.info("execute autofocus - count:{}", count);
					int seqIdx = count % setting.getPattern().size();
					int frameIdx = setting.getPattern().getSequence()[seqIdx];
					List<Observable<?>> obTasks = new ArrayList<>();
					obTasks.add(gotoFrame(frameIdx));
					obTasks.add(doFocus(wellIdx, frameIdx, (count>4)));
					return Observable.concat(obTasks);
				}),1)
				.filter(result->result instanceof Boolean)
				.cast(Boolean.class)
				.takeUntil(isSuccess->isSuccess)
				.toList()
				.toObservable()
				.map(l->{
					boolean result = l.get(l.size()-1);
					logger.info("well:{} - focus result:{}, count:{}", wellIdx, result, l.size());
					return result;
				});
			
			// goto each frame in pattern to take pictures
			Observable<PlateScanProgress> obPhotoWell = Observable.range(0, setting.getPattern().size())
				.flatMap(seqIdx->{
					
					int frameIdx = setting.getPattern().getSequence()[seqIdx];
										
					return gotoFrame(frameIdx) // move xy to take pic					
						.flatMap(l->{
							logger.debug("PhotoThread well:{}, frame:{}", wellIdx, frameIdx);
							
							List<Observable<?>> obList = new ArrayList<>();

							// shoot pictures
							obList.add(doShoot());
							
							return Observable.concat(obList)
									.filter(resp->resp instanceof FrameScanResult)
									.cast(FrameScanResult.class);
													
						})
						.flatMap(framResult->{
							framResult.setWellIdx(wellIdx);
							framResult.setIdx(frameIdx);
							wellResult.addFrame(framResult);
														
							recogSubject.onNext(framResult);  //send frameResult to RecogSubject
							
							// emit progress (FRAME_PHOTO)
							PlateScanProgress progress = new PlateScanProgress();
							progress.setWellIdx(wellIdx);
							progress.setType(PlateScanProgress.Type.FRAME_PHOTO);
							progress.setFrameResult(framResult);
							return Observable.just(progress);							
							
						});
				},1);  // max concurrency = 1
			
			Observable<?> obDoFocusAndPhotoWell = obDoFocus.flatMap(result->{
				if (result) {
					return obPhotoWell;
				} else {
					logger.warn("PhotoThread well:"+wellIdx+" focus error, goto next well");
					wellResult.setStatus(WellScanResult.Status.NO_FOCUS);  // set focus failed.
					// fix issue #228: - should not report well result here, doComplete() will do it.
					return Observable.empty();  // finish this well task.
				}
			});
			
			List<Observable<?>> obTasks = new ArrayList<>();
			obTasks.add(obNextWell);
			obTasks.add(obGotoWell);
			obTasks.add(obDoFocusAndPhotoWell);
			
			// goto well and photo
			return Observable.concat(obTasks)
					.filter(i->i instanceof PlateScanProgress)
					.cast(PlateScanProgress.class)
					.doOnComplete(()->{
						logger.debug("PhotoThread well:{} finished", wellIdx);
						recogSubject.onNext(wellResult); //send wellResult to RecogSubject, no matter success or failure
					});
		});
	}
	
	private double photoExecuteTime = 0;
	private double recogExecuteTime = 0;
	
	// 依序拍攝所有well的照片
	private Observable<PlateScanProgress> photoAllWells() {
		return Observable.defer(()->{
			//================================
			// TODO: RETRY
			/*
			List<Integer> wellList = new ArrayList<>();
			int completedWellCount = context.getCompletedWells().size();
			if (completedWellCount>0) {
				int fromIndex = completedWellCount-1;
				int toIndex = setting.getWellList().size();
				wellList = setting.getWellList().subList(fromIndex, toIndex);
			} else {
				wellList = setting.getWellList();
			}
			return Observable.fromIterable(wellList)
			*/
			//================================
			return Observable.fromIterable(setting.getWellList())
				.flatMap(wellIdx->{				
					return photoWell(wellIdx);
				},1) // max concurrency = 1
				.doOnSubscribe(d->{
						photoExecuteTime = System.currentTimeMillis();
						logger.debug("PhotoThread starting");
					})
				.doOnComplete(()->{
					photoExecuteTime = System.currentTimeMillis()-photoExecuteTime;
					logger.info("PhotoThread stopped({} ms)", photoExecuteTime);
				})
				.doFinally(()->{				
					logger.debug("PhotoThread finally");
					recogSubject.onComplete();
				});
		});
	}
	
	/**
	 * 將尚未送出的FrameScanResults包裝成ProgressScanProgress陣列, 並將正確的bead結果設定至FrameScanResult中
	 * 
	 * @return
	 */
	private List<PlateScanProgress> prepareProgressForUnhandledFrameResults() {
				
		List<PlateScanProgress> progressList = new ArrayList<>();
		for (int i=0; i<unhandled_frame_results.size(); i++) {
			FrameScanResult frame = unhandled_frame_results.get(i);
			List<BeadInfo> result = new ArrayList<>();
			switch(wellBeadVersion) {
			case V6:
				result = unhandled_frame_beads_v6.get(i); 
				break;
			case V7:
				result = unhandled_frame_beads_v7.get(i);
				break;
			case MIXED: //#364 - v6/v7 coexistence
				result.addAll(unhandled_frame_beads_v6.get(i));
				int v6_beads_num = result.size();
				//pos should be unique
				unhandled_frame_beads_v7.get(i).forEach(bead->bead.setPos(bead.getPos()+v6_beads_num));  
				result.addAll(unhandled_frame_beads_v7.get(i));
				break;
			default:
				break;
			}
			frame.setResult(result);
			
			PlateScanProgress progress = new PlateScanProgress();
			progress.setWellIdx(frame.getWellIdx());
			progress.setType(PlateScanProgress.Type.FRAME_RESULT);
			progress.setFrameResult(frame);
			progressList.add(progress);
		}
		
		// clear unhandled information
		unhandled_frame_results.clear();
		unhandled_frame_beads_v6.clear();
		unhandled_frame_beads_v7.clear();
		
		return progressList;
	}
	/**
	 * 根據指定的版本，計算尚未送出的bead數目
	 * 
	 * @param beadVersion
	 * @return
	 */
	private int calculateUnhandledFrameBeadCount(BeadVersionEnum beadVersion) {
		int count = 0;
		List<List<BeadInfo>> list = new ArrayList<>();
		switch (beadVersion) {
		case UNKNOWN:
			break;
		case V6:
			list = unhandled_frame_beads_v6;
			break;
		case V7:
			list = unhandled_frame_beads_v7;
			break;
		default:
			break;
		}
		for (int i=0;i<list.size(); i++) {
			List<BeadInfo> beads = list.get(i);
			count += beads.size();
		}
		return count;
	}
	/**
	 * 使用指定的辨識版本，辨識照片，並將結果存放至下列變數中:
	 * <BR>
	 * unhandled_frame_results
	 * <BR>
	 * unhandled_frame_beads_v6
	 * <BR>
	 * unhandled_frame_beads_v7
	 * <BR>
	 * 
	 * @param frameResult
	 * @param beadVersion
	 */
	private void recogFramePhotoByBeadVersion(FrameScanResult frameResult, BeadVersionEnum beadVersion) {
		recogOperator.setImagePath(frameResult.getStdImgPath(), frameResult.getFluImgPath().toArray(new String[0]));
		recogOperator.setBeadVersion(beadVersion);
		recogOperator.execute()
			.filter(resp-> (RecogProgress.Type.SUCCES==resp.getType())||(RecogProgress.Type.FAILED==resp.getType()))
			.doOnNext(resp->{
				if (!unhandled_frame_results.contains(frameResult)) {
					unhandled_frame_results.add(frameResult);
				}
				switch(beadVersion) {
				case V6:
					logger.info("recog frame - well:{} frame:{} ver:{} count:{}", 
							frameResult.getWellIdx(),
							frameResult.getIdx(),
							beadVersion.name(),
							resp.getResult().size());
					resp.getResult().forEach(bead->bead.setVersion(BeadVersionEnum.V6)); //#364 - v6/v7 coexistence
					unhandled_frame_beads_v6.add(resp.getResult());
					break;
				case V7:
					logger.info("recog frame - well:{} frame:{} ver:{} count:{}", 
							frameResult.getWellIdx(),
							frameResult.getIdx(),
							beadVersion.name(),
							resp.getResult().size());
					resp.getResult().forEach(bead->bead.setVersion(BeadVersionEnum.V7)); //#364 - v6/v7 coexistence
					unhandled_frame_beads_v7.add(resp.getResult());
					break;
				default:
					break;
				}
			})
			.blockingSubscribe();
	}
	
	// 假如尚未確定bead版本，執行v6，v7辨識
	// 1 檢查累積的v6與v7的數目，若差異大於4個，確認版本，將先前未送出的結果送出
	// 2 若無法比較，保留v6與v7的結果，稍後比較
	private Observable<PlateScanProgress> recogFramePhoto_unknown(FrameScanResult frameResult){
		return Observable.defer(()->{
			recogFramePhotoByBeadVersion(frameResult, BeadVersionEnum.V6);
			recogFramePhotoByBeadVersion(frameResult, BeadVersionEnum.V7);
			
			// move images to well folder
			moveImageFiles2WellFolder(frameResult);			
			// convert tiff to jpg
			convertImageFiles(frameResult, setting.isDeleteRawImage());
			
			int v6_count = calculateUnhandledFrameBeadCount(BeadVersionEnum.V6);
			int v7_count = calculateUnhandledFrameBeadCount(BeadVersionEnum.V7);
			
			if (v6_count>=v7_count+4) wellBeadVersion = BeadVersionEnum.V6;
			else if (v7_count>=v6_count+4) wellBeadVersion = BeadVersionEnum.V7;
			
			logger.info("check well version - well:{} ver:{} v6:{} v7:{}", 
					frameResult.getWellIdx(), 
					wellBeadVersion,
					v6_count,
					v7_count);
		
			if (BeadVersionEnum.UNKNOWN != wellBeadVersion) {
				logger.info("confirm well version - well:{} ver:{}", 
						frameResult.getWellIdx(), 
						wellBeadVersion);
				List<PlateScanProgress> progressList = prepareProgressForUnhandledFrameResults();
				return Observable.fromIterable(progressList);
			} else {
				return Observable.empty();
			}		
		});
	}
	// 假如已經確定bead版本，直接處理
	private Observable<PlateScanProgress> recogFramePhoto_bead(FrameScanResult frameResult) {
		return Observable.defer(()->{
			recogFramePhotoByBeadVersion(frameResult, this.wellBeadVersion);
			
			// move images to well folder
			moveImageFiles2WellFolder(frameResult);			
			// convert tiff to jpg
			convertImageFiles(frameResult, setting.isDeleteRawImage());
			
			List<PlateScanProgress> progressList = prepareProgressForUnhandledFrameResults();
			return Observable.fromIterable(progressList);			
		});
	}
	
	//#364 - v6/v7 coexistence
	// 同時辨識v6,v7資訊，並傳回所有bead資料
	private Observable<PlateScanProgress> recogFramePhoto_mixed(FrameScanResult frameResult) {	
		return Observable.defer(()->{
			recogFramePhotoByBeadVersion(frameResult, BeadVersionEnum.V6);
			recogFramePhotoByBeadVersion(frameResult, BeadVersionEnum.V7);
			
			// move images to well folder
			moveImageFiles2WellFolder(frameResult);			
			// convert tiff to jpg
			convertImageFiles(frameResult, setting.isDeleteRawImage());
			
			List<PlateScanProgress> progressList = prepareProgressForUnhandledFrameResults();
			return Observable.fromIterable(progressList);
		});
	}

	
	// 辨識frame中相片的bead資訊 
	private Observable<PlateScanProgress> recogFramePhoto(FrameScanResult frameResult) {
		
		return Observable.defer(()-> {
			switch (wellBeadVersion) {
			//#364 - v6/v7 coexistence
			//同時辨識v6,v7資訊，並傳回所有bead資料			
			case MIXED: 
				return recogFramePhoto_mixed(frameResult);
			//假如尚未確定bead版本，執行v6，v7辨識，並檢查數目
			case UNKNOWN:
				return recogFramePhoto_unknown(frameResult);
			//假如已經確定bead版本，直接處理
			case V6:
			case V7:
				return recogFramePhoto_bead(frameResult);
			default:
				return Observable.empty();
			}
			/**********************************************
			if (BeadVersionEnum.UNKNOWN==wellBeadVersion) {
				recogFramePhotoByBeadVersion(frameResult, BeadVersionEnum.V6);
				recogFramePhotoByBeadVersion(frameResult, BeadVersionEnum.V7);
				
				// move images to well folder
				moveImageFiles2WellFolder(frameResult);			
				// convert tiff to jpg
				convertImageFiles(frameResult, setting.isDeleteRawImage());
				
				int v6_count = calculateUnhandledFrameBeadCount(BeadVersionEnum.V6);
				int v7_count = calculateUnhandledFrameBeadCount(BeadVersionEnum.V7);
				
				if (v6_count>=v7_count+4) wellBeadVersion = BeadVersionEnum.V6;
				else if (v7_count>=v6_count+4) wellBeadVersion = BeadVersionEnum.V7;
				
				logger.info("check well version - well:{} ver:{} v6:{} v7:{}", 
						frameResult.getWellIdx(), 
						wellBeadVersion,
						v6_count,
						v7_count);
			
				if (BeadVersionEnum.UNKNOWN != wellBeadVersion) {
					logger.info("confirm well version - well:{} ver:{}", 
							frameResult.getWellIdx(), 
							wellBeadVersion);
					List<PlateScanProgress> progressList = prepareProgressForUnhandledFrameResults();
					return Observable.fromIterable(progressList);
				} else {
					return Observable.empty();
				}
				
			} else {
				recogFramePhotoByBeadVersion(frameResult, this.wellBeadVersion);
				
				// move images to well folder
				moveImageFiles2WellFolder(frameResult);			
				// convert tiff to jpg
				convertImageFiles(frameResult, setting.isDeleteRawImage());
				
				List<PlateScanProgress> progressList = prepareProgressForUnhandledFrameResults();
				return Observable.fromIterable(progressList);
			}
			*******************************************/
		});

	}
	
	private Observable<PlateScanProgress> recogPhoto(PlateScanResult result) {
		return Observable.defer(()->{				
			
			context.setCurRecogWellIdx(result.getWellIdx());				
			
			if (result instanceof FrameScanResult) {
				
				FrameScanResult frameResult = (FrameScanResult)result;
				logger.debug("RecogThread well:{}, frame:{}", frameResult.getWellIdx(), frameResult.getIdx());
				return recogFramePhoto(frameResult);
				
			} else {
				
				WellScanResult wellResult = (WellScanResult)result;
				//wellResult.setBeadVersion(this.recogOperator.getBeadVersion());
				wellResult.setBeadVersion(this.wellBeadVersion);
				
				// 檢查是否有尚未送出的frame result
				List<PlateScanProgress> progressList = this.prepareProgressForUnhandledFrameResults();				
				
				logger.debug("RecogThread well:{} finished, bead type:{}", wellResult.getWellIdx(), wellResult.getBeadVersion().name());
				
				//save wellResult
				context.addCompltedWell(wellResult);

				// 還原預設的bead版本檢查方式
				//this.recogOperator.setBeadVersion(setting.getBeadVersion());
				this.wellBeadVersion = setting.getBeadVersion();
				
				// emit progress (WELL_RESULT)
				PlateScanProgress progress = new PlateScanProgress();
				progress.setWellIdx(wellResult.getWellIdx());
				progress.setType(PlateScanProgress.Type.WELL_RESULT);
				progress.setWellResult(wellResult);
				
				progressList.add(progress);
				return Observable.fromIterable(progressList);
			}
		});		
	}
	
	// recognize photos in recogSubject
	private Observable<PlateScanProgress> recogAllPhoto() {
		return recogSubject
			.observeOn(Schedulers.newThread())   // assign scheduler here
			.filter(result->(result instanceof FrameScanResult)||(result instanceof WellScanResult))
			.flatMap(result->recogPhoto(result),1)
			.doOnSubscribe(d->{
					recogExecuteTime = System.currentTimeMillis();
					logger.debug("RecogThread starting");
				})
			.doOnComplete(()->{
					recogExecuteTime = System.currentTimeMillis()-recogExecuteTime;
					logger.info("RecogThread stopped({} ms)", recogExecuteTime);
				})
			.doFinally(()->logger.debug("RecogThread finally"));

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
	
	/**
	 * 根據設定，開始執行掃描well及辨識bead的操作
	 * @return 掃描進度
	 */
	public Observable<PlateScanProgress> execute() {
		return Observable.defer(() -> {
			
			recogSubject = ReplaySubject.create();
			
			context.reset();
			context.setWellList(setting.getWellList());
			context.setCurState(State.RUNNING);
			this.prevFocusedWellIdx = -1;
			this.prevFocusedWellPosZ = -1;
			this.reqCancel = false;
			
			//設定預設的bead版本檢查方式
			//this.recogOperator.setBeadVersion(setting.getBeadVersion());
			this.wellBeadVersion = setting.getBeadVersion();
			
			// reset unhandled list 
			unhandled_frame_results.clear();
			unhandled_frame_beads_v6.clear();
			unhandled_frame_beads_v7.clear();
						
			// create root folder & set camera image storage path
			String path = setting.getImageFolder();
			if (null!=path && !path.isEmpty()) {
				File f = new File(path);
				f.mkdirs();			
				mm.execute(new RCCameraSetImagePathReq(path+"\\")).blockingSubscribe();
			}
			Observable<PlateScanProgress> obPhotoAllWells = 
					Observable.concat(
							mm.execute(new RBMotorHomingReq(true)), 
							photoAllWells(), 
							mm.execute(new RBMotorGoHomeReq()))
					.filter(item->item instanceof PlateScanProgress)
					.cast(PlateScanProgress.class);
			
			// all photo already recognized done
			PlateScanProgress scanDoneProgress = new PlateScanProgress();
			scanDoneProgress.setType(PlateScanProgress.Type.SCAN_DONE);
			
			Observable<PlateScanProgress> obRecogAllPhotos =
					Observable.concat(
							recogAllPhoto(),
							Observable.just(scanDoneProgress));
			
			return Observable.merge(
						obPhotoAllWells,
						obRecogAllPhotos
					)
					.doOnComplete(()->{
						logger.info("PlateScanOperator stopped");
						context.setCurState(State.STOP);
					})
					//==============================
					//TODO: RETRY
					//.retry(this::checkRetryCondition)
					//==============================
					.doOnError(e->{						
						logger.error("failed to execute PlateScanOperator", e);
						
						context.setCurState(State.ERROR);
						context.setLastExcepiotn(e);
					})
					.doFinally(()->{
						logger.info("PlateScanOperator finally");
						setCondition(0,0,18000).subscribe();
					});
		});
	}

	//=============================================
	// TODO: RETRY
	// 執行拍照相關工作
	private Observable<PlateScanProgress> doPhotoTasks() {
		List<Observable<?>> obTasks = new ArrayList<>();
		
		Observable<?> obBeforePhoto = Observable.defer(()->{
			// 當發生相機例外retry時，不需要執行homing的動作
			if (context.getCurRecogWellIdx()<0) {  
				return mm.execute(new RBMotorHomingReq(true));
			} else {
				return Observable.empty();
			}
		});
		Observable<?> obDoPhoto = photoAllWells();		
		Observable<?> obAfterPhoto = Observable.defer(()->mm.execute(new RBMotorGoHomeReq()));
		
		obTasks.add(obBeforePhoto);
		obTasks.add(obDoPhoto);
		obTasks.add(obAfterPhoto);
		
		return  Observable.concat(obTasks)
				.filter(item->item instanceof PlateScanProgress)
				.cast(PlateScanProgress.class);		
	}
	// 執行辨識相關工作
	private Observable<PlateScanProgress> doRecogTasks() {
		List<Observable<PlateScanProgress>> obTasks = new ArrayList<>();
		
		Observable<PlateScanProgress> obRecog = recogAllPhoto();
		Observable<PlateScanProgress> obAfterRecog = Observable.fromCallable(()->{
			// all photo already recognized done
			PlateScanProgress progress = new PlateScanProgress();
			progress.setType(PlateScanProgress.Type.SCAN_DONE);
			return progress;
		});
		obTasks.add(obRecog);
		obTasks.add(obAfterRecog);
		
		return Observable.concat(obTasks);
	}
	// 檢查重試條件
	private boolean checkRetryCondition(int counter, Throwable e) {
		if (e instanceof RCCameraException) {
			RCCameraException camEx = (RCCameraException)e;
			switch(camEx.getReason()) {
			case CAMERA_CAPTURE_FAIL:
			case CAMERA_TIMEOUT_EXCEPTION:
				if (counter>=3) {
					logger.error("exceed maximum retry attempt.");
					return false;   
				} else {
					logger.warn("retry:{}, restart camera service", counter);
					//rebuild event queue.
					recogSubject = ReplaySubject.create(); 
					//設定預設的bead版本檢查方式
					//this.recogOperator.setBeadVersion(setting.getBeadVersion());
					this.wellBeadVersion = setting.getBeadVersion();
					//TODO: restart camera
					return true;
				}
			default:
				break;			
			}
		}		
		return false;
	}
	//=====================================================
	
	/**
	 * cancel the current operation.
	 */
	public void cancel() {
		logger.info("cancel the plate scanning operation");
		this.reqCancel = true;
	}
	
	private String moveImageFile(String origPath, String rootPath, int wellIdx, String newName) throws IOException {
		
		File wellFolder = new File(rootPath, Plate96Info.Index2Name(wellIdx));
		
		//System.out.println("####:"+wellFolder.exists());
		
		if (!wellFolder.exists()) wellFolder.mkdirs();

		File origFile = new File(origPath);
		File newFile  = new File(wellFolder, newName);
		
		origFile.renameTo(newFile);
		
		return newFile.getCanonicalPath();
	}

	private void moveImageFiles2WellFolder(FrameScanResult frameResult) throws IOException {
		String rootPath = setting.getImageFolder();
		if (rootPath != null && !rootPath.isEmpty()) {
			
			//move bright image
			String stdImgPath = moveImageFile(frameResult.getStdImgPath(), rootPath, frameResult.getWellIdx(), frameResult.getIdx()+".tiff");
			System.out.println("std image:"+stdImgPath);
			frameResult.setStdImgPath(stdImgPath);
			
			//move flu images					
			int fluIdx = 1;
			List<String> newFluImgList = new ArrayList<>();
			for (String path:frameResult.getFluImgPath()) {
				String fluImgPath = moveImageFile(path, rootPath, frameResult.getWellIdx(), frameResult.getIdx()+"_"+fluIdx+"_FL.tiff");
				System.out.println("flu image:"+fluImgPath);
				newFluImgList.add(fluImgPath);
				fluIdx++;
			};	
			frameResult.setFluImgPath(newFluImgList);
		}		
	}	
	
	

	private void convertImageFiles(FrameScanResult frameResult, boolean delRawImage){
		//convert bright image
		// #375 - when the dexipher_delete_raw_image option is false, the raw images are still deleted.   
		String stdImgPath = ImageUtil.tiff2Jpg(frameResult.getStdImgPath(), delRawImage, setting.getJpgQuality());
		System.out.println("new std image:"+stdImgPath);
		frameResult.setStdImgPath(stdImgPath);
		
		//move flu images					
		int fluIdx = 1;
		List<String> newFluImgList = new ArrayList<>();
		for (String path:frameResult.getFluImgPath()) {
			// #375 - when the dexipher_delete_raw_image option is false, the raw images are still deleted.  
			String fluImgPath = ImageUtil.tiff2Jpg(path, delRawImage, setting.getJpgQuality());
			System.out.println("new flu image "+fluIdx+":"+fluImgPath);
			newFluImgList.add(fluImgPath);
			fluIdx++;
		};	
		frameResult.setFluImgPath(newFluImgList);
	}
	
	/**
	 * 分析掃描路徑
	 * @param wells 需要掃描的wells
	 * @return 相對最短掃描路徑
	 */
	public static List<Integer> analyzeScanPath(List<Integer> wells) {
		return analyzeScanPath(wells, null, null);
	}
	/**
	 * 分析掃描路徑
	 * @param wells 需要掃描的wells
	 * @param debugGraphPath 路徑規劃結果圖片存放位置
	 * @param debugGraphTitle 路徑規劃結果圖片標題文字
	 * @return
	 */
	public static List<Integer> analyzeScanPath(List<Integer> wells, String debugGraphPath, String debugGraphTitle) {
		
		ArrayList<Integer> result = new ArrayList<>();
		
		/*
         * get a vehicle type-builder and build a type with the typeId "vehicleType" and one capacity dimension, i.e. weight, and capacity dimension value of 2
		 */
        final int WEIGHT_INDEX = 0;
        VehicleTypeImpl.Builder vehicleTypeBuilder = VehicleTypeImpl.Builder.newInstance("vehicleType").addCapacityDimension(WEIGHT_INDEX, wells.size());
        VehicleType vehicleType = vehicleTypeBuilder.build();

		/*
         * get a vehicle-builder and build a vehicle located at (10,10) with type "vehicleType"
		 */
        Builder vehicleBuilder = VehicleImpl.Builder.newInstance("vehicle");
        vehicleBuilder.setStartLocation(Location.newInstance(-1, -1));
        vehicleBuilder.setType(vehicleType);
        VehicleImpl vehicle = vehicleBuilder.build();
		
		/*
         * build services at the required locations, each with a capacity-demand of 1.
		 */
        VehicleRoutingProblem.Builder vrpBuilder = VehicleRoutingProblem.Builder.newInstance();
        vrpBuilder.addVehicle(vehicle);
        for (Integer id: wells) {
    		int row = id / Plate96Info.COL_NUM;
    		int col = id % Plate96Info.COL_NUM;
        	Service service = Service.Builder.newInstance(String.valueOf(id)).addSizeDimension(WEIGHT_INDEX, 1).setLocation(Location.newInstance(col, row)).build();
            vrpBuilder.addJob(service);
        }
        
        VehicleRoutingProblem problem = vrpBuilder.build();

		/*
         * get the algorithm out-of-the-box.
		 */
        VehicleRoutingAlgorithm algorithm = Jsprit.createAlgorithm(problem);

		/*
         * and search a solution
		 */
        Collection<VehicleRoutingProblemSolution> solutions = algorithm.searchSolutions();

		/*
         * get the best
		 */
        VehicleRoutingProblemSolution bestSolution = Solutions.bestOf(solutions);
        
        
        List<VehicleRoute> list = new ArrayList<VehicleRoute>(bestSolution.getRoutes());
        Collections.sort(list , new com.graphhopper.jsprit.core.util.VehicleIndexComparator());
        
        for (VehicleRoute route : list) {
            //TourActivity prevAct = route.getStart();
            for (TourActivity act : route.getActivities()) {
                String jobId;
                if (act instanceof TourActivity.JobActivity) {
                    jobId = ((TourActivity.JobActivity) act).getJob().getId();
                    result.add(Integer.valueOf(jobId));
                }
                /* 
                else {
                    jobId = "-";
                }
                */              
            }
        }
		/*
         * plot
		 */
        if (null != debugGraphPath && !debugGraphPath.isEmpty()) {
            //SolutionPrinter.print(problem, bestSolution, SolutionPrinter.Print.VERBOSE);
        	if (null==debugGraphTitle) debugGraphTitle = "";
        	new Plotter(problem,bestSolution).plot(debugGraphPath, debugGraphTitle);
        }
        
		return result;
	}
	/**
	 * 計算掃描剩餘時間
	 * @param wells 需要掃描的wells
	 * @param well  目前進行中的well
	 * @return 剩餘時間(秒)
	 */
	public static int getRemainingTime(List<Integer> wells, int well) {
		int curIdx = wells.lastIndexOf(new Integer(well));
		if (curIdx<0) return wells.size()*WELL_PROCESSING_TIME + 3*HOMING_TIME;
		return (wells.size()-1-curIdx)*WELL_PROCESSING_TIME + HOMING_TIME;
	}
	
//	public static void main(String[] argv) {
//		PlateScanOperator  psp = new PlateScanOperator();
//		
//		Integer[] spam = new Integer[] { 0, 1, 84, 86 };
//		System.out.println(getRemainingTime(Arrays.asList(spam), 86));
//		
//		/*
//		//Integer[] spam = new Integer[] { 0, 1, 84, 86 };		
//		//System.out.println(psp.planScanPath(Arrays.asList(spam)));
//		List<Integer> wells = new ArrayList<>();
//		for (int i=0;i<96;i++) {
//			wells.add(i);
//		}
//		System.out.println(psp.analyzeScanPath(wells));
//		*/
//	}
}
