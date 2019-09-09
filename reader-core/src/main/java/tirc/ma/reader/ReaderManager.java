package tirc.ma.reader;

import java.io.File;
import java.net.URL;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBGetCalibrationDataDone;
import tirc.ma.modules.reader.bmb.intf.RBGetCalibrationDataReq;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthDone;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthReq;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationReq;
import tirc.ma.modules.reader.bmb.intf.RBGetOperatingLifeReq;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone.RBStatusType;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusReq;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemDone;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorConst;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetA1HomeStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetCurStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetMaxStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetSensorStatusReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetUnitReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGetUnitResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoA1HomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoUnitFromA1Req;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorMoveStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorSearchMaxStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorSetA1HomeStepReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorStatusReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp.Type;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetCalibrationDataReq;
import tirc.ma.modules.reader.bmb.intf.RBSetCameraReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorShutterReq;
import tirc.ma.modules.reader.bmb.intf.RBSetInformationReq;
import tirc.ma.modules.reader.bmb.intf.RBSetInformationReq.RBInfoSetType;
import tirc.ma.modules.reader.bmb.intf.RBSetLidReq;
import tirc.ma.modules.reader.bmb.intf.RBSetServiceReq;
import tirc.ma.modules.reader.bmb.intf.RBSetSystemLedReq;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;
import tirc.ma.modules.reader.camera.intf.RCCameraGetResolutionDone;
import tirc.ma.modules.reader.camera.intf.RCCameraGetResolutionReq;
import tirc.ma.modules.reader.camera.intf.RCCameraGetStatusDone;
import tirc.ma.modules.reader.camera.intf.RCCameraGetStatusReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetImagePathReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetPreviewReq;
import tirc.ma.modules.reader.camera.intf.RCCameraTakeImageDone;
import tirc.ma.modules.reader.camera.intf.RCCameraTakeImageReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.Feature;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.PixelFormat;

/**
 * ReaderManager提供高階的界面函式操作Reader
 * <BR>
 * 整合封裝下層的複雜命令，提供較簡易的操作函式。
 */
@Component
public class ReaderManager {
	private static final Logger logger = LoggerFactory.getLogger(ReaderManager.class);
	
	public static String PICODE_RECOG_LIB_VER = "1.0.3.0, 1.0.0.0";
	public static String WELL_CENTER_DET_LIB_VER = "2.1.6.30515";
	
	public enum EnableState {
		ENABLE (1),
		DISABLE (0);
		
		private int value;
		private EnableState(int value) {
			this.value = value;
		}
		public int getValue() {
			return value;
		}		
	}
	
	public enum OpenState {
		OPEN (1),
		CLOSE (0);

		private int value;
		private OpenState(int value) {
			this.value = value;
		}
		public int getValue() {
			return value;
		}
	}
	
	
	@Autowired 
	private ModuleManager mm;
	@Autowired 
	private AutoFocusOperator autofocusOperator;
	@Autowired 
	private RecogOperator recognizeOperator;	
	@Autowired
	private PlateScanOperator plateScanOperator;
	@Autowired
	private PlateScanContext plateScanContext;
	@Autowired
	private WellCenterDetOperator wellCenterDetOperator;	
	@Autowired
	private Plate96Info plateInfo;
	@Autowired
	private FramePatternFactory framePatternFactory;
	@Autowired
	private CalibrationOperator calibrationOperator;
	
	private BooleanProperty initialized = new SimpleBooleanProperty(false);
	private BooleanProperty connected   = new SimpleBooleanProperty(false);
	private BooleanProperty motorAutoHoming  = new SimpleBooleanProperty(false);	
	private BooleanProperty cameraOnline = new SimpleBooleanProperty(false);
	private ObjectProperty<RBGetStatusDone> status = new SimpleObjectProperty<>();
	private ObjectProperty<RBGetHealthDone> health = new SimpleObjectProperty<>();
	private ObjectProperty<RBMotorStepInfoResp> a1Home = new SimpleObjectProperty<>();
	private ObjectProperty<RBGetInformationDone> information = new SimpleObjectProperty<>();
	private ObjectProperty<CalibrationParameter> calibration = new SimpleObjectProperty<>();
	
	private boolean motorAutoHomingEnabled = false;
	
	private int defaultFLBrightness = 39;
	
	private RBMotorGetUnitResp motorUnit;
	private RCCameraGetResolutionDone cameraResolution;
	
	private List<Disposable> disposableList = new ArrayList<>();
		
	public ReaderManager() {
	}	
	/**
	 * 取得螢光燈預設亮度	
	 * @return
	 */
	/******************************************
	public int getDefaultFLBrightness() {
		return defaultFLBrightness;
	}
	******************************************/
	/**
	 * 設定螢光燈亮度預設值
	 * @param brightness
	 */
	/******************************************
	public void setDefaultFLBrightness(int brightness) {
		this.defaultFLBrightness = brightness;
	}
	******************************************/
	/**
	 * 取得馬達單位(step to micrometer)
	 * @return
	 */
	public RBMotorGetUnitResp getMotorUnit() {
		return motorUnit;
	}
	/**
	 * 取得目前相機解析度
	 * @return
	 */
	public RCCameraGetResolutionDone getCameraResolution() {
		return cameraResolution;
	}	
	
	/**
	 * 重設reader預設狀態如下:
	 * <li> 白光LED DISABLE
	 * <li> 螢光LED DISABLE，並設定為預設亮度
	 * <li> 螢光遮門   CLOSE
	 * @return
	 */
	private Observable<ModuleResponse> resetReaderStatus() {
		
		List<Observable<ModuleResponse>> obResetTasks = new ArrayList<>();		
		// BL OFF
		obResetTasks.add(setBL(EnableState.DISABLE));
		// FL ON
		obResetTasks.add(setFL(EnableState.ENABLE, defaultFLBrightness));
		// FL Shutter CLOSE
		obResetTasks.add(setFLShutter(OpenState.CLOSE));
		
		return Observable.concat(obResetTasks)
				.onErrorResumeNext(e->{
					logger.error("reset reader status error: {}", e.getMessage());
					return Observable.empty();
				});
	}
	
	/**
	 * 初始reader manager
	 */
	public void init() {
		logger.debug("init");		

		motorUnit = (RBMotorGetUnitResp) mm.execute(new RBMotorGetUnitReq()).blockingSingle();
		cameraResolution = (RCCameraGetResolutionDone)mm.execute(new RCCameraGetResolutionReq()).blockingSingle();		
		logger.info("motor unit: {}", motorUnit.getUm_per_step());
		logger.info("camera resolution: {},{},{}", cameraResolution.getWidth(), cameraResolution.getHeight(), cameraResolution.getUm_per_pixel());
		
		URL url= this.getClass().getClassLoader().getResource("frame_pattern.json");
		logger.info("frame pattern config: {}", url);
		framePatternFactory.loadConfig(url);						
		framePatternFactory.setFrameInfo(cameraResolution.getWidth(), cameraResolution.getHeight(), cameraResolution.getUm_per_pixel());
		
		List<Observable<ModuleResponse>> obInitList = new ArrayList<>();
		
		obInitList.add(Observable.defer(()->mm.execute(new RBInitSystemReq())));
		obInitList.add(Observable.defer(()->mm.execute(new RBMotorGetA1HomeStepReq())));
		obInitList.add(Observable.defer(()->mm.execute(new RBGetCalibrationDataReq())));
		obInitList.add(Observable.defer(()->mm.execute(new RBGetInformationReq())));
		obInitList.add(Observable.defer(()->mm.execute(new RBGetStatusReq())));		
		obInitList.add(Observable.defer(()->resetReaderStatus()));
				
		// monitor connected property
		JavaFxObservable.changesOf(connected)
			.filter(data->data.getNewVal())
			.switchMap(data->Observable.concat(obInitList)
					.retryWhen(attempts->attempts.delay(1, TimeUnit.SECONDS)))
				.subscribe(item->{
				if (item instanceof RBInitSystemDone) {					
					logger.debug("System initialized");
					if (motorAutoHomingEnabled) { motorAutoHoming.setValue(true); }				
					initialized.setValue(true);
				} else if (item instanceof RBMotorStepInfoResp) {
					logger.debug("Got RBMotorStepInfoResp!!!");
					a1Home.set((RBMotorStepInfoResp)item);
					logger.debug("Got A1 Home:{},{},{}", 
							a1Home.get().getValue(Type.A1Home_X),
							a1Home.get().getValue(Type.A1Home_Y),
							a1Home.get().getValue(Type.A1Home_Z));
				} else if (item instanceof RBGetCalibrationDataDone) {
					logger.debug("Got RBGetCalibrationDataDone!!!");
					RBGetCalibrationDataDone calibData = (RBGetCalibrationDataDone)item;
					CalibrationParameter record = CalibrationParameter.parse(calibData.getCalibrationData());
					calibration.set(record);
				} else if (item instanceof RBGetInformationDone) {
					logger.debug("Got RBGetInformationDone");
					information.set((RBGetInformationDone)item);
				} else if (item instanceof RBGetStatusDone) {
					logger.debug("Got RBGetStatusDone");
					RBGetStatusDone status = (RBGetStatusDone)item;
					int power = status.getStatus(RBStatusType.FLUOR_LED_BRIGHTNESS);
					logger.info("FL Default Power:"+power);
					if (power>0) defaultFLBrightness = power;
				}
			});
		
		// monitor autoMotorHoming property
		JavaFxObservable.changesOf(motorAutoHoming)
			.filter(error->(motorAutoHomingEnabled && error.getNewVal()))
			.switchMap(error->mm.execute(new RBMotorHomingReq(true)).retryWhen(attempts->attempts.delay(1, TimeUnit.SECONDS)))
			.subscribe(resp->{
				logger.debug("motor ready");
				motorAutoHoming.setValue(false);
			});					
	}
	
	public void deinit() {
		logger.debug("deinit");	
	}
	
	/**
	 * This property can be used to check if reader is initialized or not.
	 * 
	 * @return the reader booting state. (true: finished; false: not finished)
	 */
	public BooleanProperty initializedProperty() {
		return initialized;
	}
	
	/**
	 * This property can be used to check if reader is connected or not.
	 * 
	 * @return the connection state. (true: connected; false: not connected)
	 */
	public BooleanProperty connectedProperty() {
		return connected;
	}
	
	public BooleanProperty motorAutoHomingProperty() {
		return motorAutoHoming;
	}	
	
	/**
	 * This property can be used to check if camera is online or offline.
	 * After invoking startStatusEnquiry(), this property should be updated periodically

	 * @return the camera state (true: online; false: offline)
	 */
	public BooleanProperty cameraOnlineProperty() {
		return cameraOnline;
	}
	
	/**
	 * This property can be used to check the reader's general status.
	 * After invoking startStatusEnquiry(), this property should be updated periodically
	 * 
	 * @return the reader's general status
	 * @see RBGetStatusDone
	 */
	public ObjectProperty<RBGetStatusDone> statusProperty() {
		return status;
	}
	
	/**
	 * This property can be used to check the reader's health status.
	 * After invoking startStatusEnquiry(), this property should be updated periodically.
	 * 
	 * @return the reader's health status
	 * @see RBGetHealthDone
	 */	
	public ObjectProperty<RBGetHealthDone> healthProperty() {
		return health;
	}
	
	/**
	 * 取得 A1Home的設定，reader初始成功後，將會取得A1Home的資訊
	 * @return
	 */
	public ObjectProperty<RBMotorStepInfoResp> a1HomeProeprty() {
		return a1Home;
	}
	/**
	 * 取得校正的設定值，reader初始成功後，將會取得的機台的校正資訊
	 * @return
	 */
	public ObjectProperty<CalibrationParameter> calibrationProeprty() {
		return calibration;
	}
	/**
	 * 取得Reader資訊，reader初始成功後，將會取得reader的相關資訊
	 * @return
	 */
	public ObjectProperty<RBGetInformationDone> informationProperty() {
		return information;
	}
	/**
	 * 設定是否啟用馬達自動歸位功能
	 * @param enable true啟用，false關閉
	 */
	public void setMotorAutoHoming(boolean enable) {
		motorAutoHomingEnabled = enable;		
	}
	/**
	 * 取得拍照模版factory，可藉由此factory取得適合的拍照模版
	 * @return
	 */
	public FramePatternFactory getFramePatternFactory() {
		return this.framePatternFactory;
	}
	/**
	 * 取得96孔盤規格描述物件
	 * @return
	 */
	public Plate96Info getPlateInfo() {
		return this.plateInfo;
	}
	/**
	 * 定期查詢/監控reader的狀態
	 * @param period 間隔時間(ms)
	 */
	public void startStatusEnquiry(int period) {
		logger.info("start status enquiry(interval:{})", period);
		
		initialized.setValue(false);
		connected.setValue(false);
		motorAutoHoming.setValue(false);
		cameraOnline.setValue(false);

		//==================================
		// BMB Module Status
		List<Observable<ModuleResponse>> obList = new ArrayList<>();
		obList.add(Observable.defer(()->mm.execute(new RBGetStatusReq())));
		obList.add(Observable.defer(()->mm.execute(new RBGetHealthReq())));
		
		Observable<ModuleResponse> obStatusEnquiry = Observable.concat(obList)
				.onErrorResumeNext(e->{					
					logger.debug("bmb connection lost.");
					connected.setValue(false);
					initialized.setValue(false);
					return Observable.empty();
				});
				
		Disposable d = Observable.interval(period, TimeUnit.MILLISECONDS)
				.flatMap(i->obStatusEnquiry)
				.subscribe(item->{
					connected.setValue(true);
					if (item instanceof RBGetStatusDone) {
						status.setValue((RBGetStatusDone)item);
					} else if (item instanceof RBGetHealthDone) {
						health.setValue((RBGetHealthDone)item);
					} else if (item instanceof RCCameraGetStatusDone) {
						boolean online = (Boolean)((RCCameraGetStatusDone)item).getStatus(RCCameraGetStatusDone.Type.CAMERA_ONLINE);
						cameraOnline.setValue(online);
					} else {
						logger.error("unknown type:{}", item);
					}
				});
		disposableList.add(d);
		
		//==================================
		// Camera Module Status
		List<Observable<ModuleResponse>> obCameraTasks = new ArrayList<>();
		obCameraTasks.add(Observable.defer(()->mm.execute(new RCCameraGetStatusReq())));
		
		Observable<ModuleResponse> obCameraStatusEnquiry = Observable.concat(obCameraTasks)
				.onErrorResumeNext(e->{		
					logger.debug("camera connection lost.");
					cameraOnline.setValue(false);
					return Observable.empty();
				});
		
		d = Observable.interval(period, TimeUnit.MILLISECONDS)
				.flatMap(i->obCameraStatusEnquiry)
				.subscribe(item->{
					if (item instanceof RCCameraGetStatusDone) {
						boolean online = (Boolean)((RCCameraGetStatusDone)item).getStatus(RCCameraGetStatusDone.Type.CAMERA_ONLINE);
						cameraOnline.setValue(online);
					}
				});
		disposableList.add(d);
		
	}
	/**
	 * 停止對Reader定期查詢及監控
	 */
	public void stopStatusEnquiry() {
		
		for (Disposable d: disposableList) {
			if (false==d.isDisposed()) d.dispose();
		}
		
	}
	
	/**
	 * 取得Reader內部元件運作時間的資訊
	 * 
	 * @return RBGetOperatingLifeDone 運作時間描述
	 * 
	 * @see RBGetOperatingLifeReq
	 * @see RBGetOperatingLifeDone
	 */
	public Observable<ModuleResponse> getComponentOperLife() {
		return Observable.defer(()->mm.execute(new RBGetOperatingLifeReq()));
	}
	/**
	 * 設定reader的序號
	 * <BR>
	 * 序號長度最長為24個字元
	 * @param sn
	 * @return 
	 */
	public Observable<ModuleResponse> setSerialNumber(String sn) {
		RBSetInformationReq info = new RBSetInformationReq();
		info.setInfo(RBInfoSetType.SERIAL_NUMBER, sn);
		List<Observable<ModuleResponse>> obTasks = new ArrayList<>();
		obTasks.add(Observable.defer(()->mm.execute(info)));
		obTasks.add(Observable.defer(()->mm.execute(new RBGetInformationReq())));		
		return Observable.concat(obTasks)  //set sn & read sn
				.filter(resp->resp instanceof RBGetInformationDone)
				.doOnNext(resp->{
					informationProperty().set((RBGetInformationDone)resp);
				});
	}
	
	//==============================================================
	//
	// Motor Functions
	//
	//==============================================================
	/**
	 * 要求馬達自動歸位
	 * <br>
	 * 若有啟動馬達自動歸位功能，且reader初始已經完成，呼叫此函式後，當reader空閒時，將會要求馬達歸位。
	 */
	public void raiseMotorAutoHomingReq() {
		if (motorAutoHomingEnabled && initialized.getValue().booleanValue()) {
			motorAutoHoming.setValue(true);
		}
	}
	/**
	 * 取得目前馬達狀態
	 * @return RBMotorStatusResp 馬達狀態描述
	 * 
	 * @see RBMotorStatusResp
	 */
	public Observable<ModuleResponse> getMotorStatus() {
		return Observable.defer(()->mm.execute(new RBMotorStatusReq()));
	}
	/**
	 * 取得目前馬達感測器狀態
	 * @return RBMotorSensorStatusResp 馬達感測器狀態描述
	 * 
	 * @see RBMotorSensorStatusResp
	 */
	public Observable<ModuleResponse> getMotorSensorStatus(){
		return Observable.defer(()->mm.execute(new RBMotorGetSensorStatusReq()));		
	}
	/**
	 * 執行馬達歸位測試
	 * @return
	 */
	public Observable<ModuleResponse> motorHoming() {
		return Observable.defer(()->mm.execute(new RBMotorHomingReq(true)))
				.doOnError(e->raiseMotorAutoHomingReq());		
	}
	/**
	 * 馬達回到初始位置
	 * @return
	 */
	public Observable<?> goHome() {
		return Observable.defer(()->mm.execute(new RBMotorGoHomeReq()))
				.doOnError(e->raiseMotorAutoHomingReq());		
	}
	/**
	 * 取得馬達目前位置  (單位:步)
	 * @return RBMotorStepInfoResp 參考其中 CurPos_X_fromHome, CurPos_Y_fromHome, CurPos_Z_fromHome.
	 * 
	 * @see RBMotorStepInfoResp
	 */
	public Observable<ModuleResponse> getCurStep() {
		return Observable.defer(()->mm.execute(new RBMotorGetCurStepReq()));
	}
	/**
	 * 移動到指定位置
	 * @param stepX 
	 * @param stepY
	 * @param stepZ
	 * @return
	 */
	public Observable<ModuleResponse> gotoPosition(int stepX, int stepY, int stepZ) {
		return Observable.defer(()->mm.execute(new RBMotorGotoFromHomeReq(stepX,stepY, stepZ)))
				.doOnError(e->raiseMotorAutoHomingReq());
	}
	/**
	 * 移動到相對位置 (參考目前位置) 
	 * @param xdiff x偏移量
	 * @param ydiff y偏移量
	 * @param zdiff z偏移量 
	 * @return
	 */
	public Observable<ModuleResponse> moveStep(int xdiff, int ydiff, int zdiff) {
		return Observable.defer(()->mm.execute(new RBMotorMoveStepReq(xdiff, ydiff, zdiff)))			
				.doOnError(e->raiseMotorAutoHomingReq());		
	}
	/**
	 * 移動到a1 home位置
	 * @return
	 */
	public Observable<ModuleResponse> gotoA1Home() {
		return Observable.defer(()->mm.execute(new RBMotorGoA1HomeReq()))
				.doOnError(e->raiseMotorAutoHomingReq());
	}
	/**
	 * 搜尋馬達最大步數 
	 * @return 
	 */
	public Observable<ModuleResponse> searchMaxSteps() {
		return Observable.defer(()->mm.execute(new RBMotorSearchMaxStepReq(true)))
				.doOnError(e->raiseMotorAutoHomingReq());		
	}	
	/**
	 * 取得馬達最大步數
	 * @return RBMotorStepInfoResp參考其中MotorMaxStep_X, MotorMaxStep_Y, MotorMaxStep_Z
	 */
	public Observable<ModuleResponse> getMaxSteps() {
		return Observable.defer(()->mm.execute(new RBMotorGetMaxStepReq()));
	}
	/**
	 * 移動到指定well位置
	 * @param index well索引值
	 * @param zstep z軸位置
	 * @return
	 */
	public Observable<ModuleResponse> gotoWell(int index, int zstep) {
		
		List<Observable<ModuleResponse>> obList = new ArrayList<>();		
		
		// goto well (x,y)
		Observable<ModuleResponse> obGotoXY = Observable.defer(()->{
			LocationInPlate loc = plateInfo.getWell(index);
			return mm.execute(new RBMotorGotoUnitFromA1Req(loc.getX(), loc.getY(), RBMotorConst.BYPASS_VALUE));
		});
		obList.add(obGotoXY);
		
		// goto z step
		if (RBMotorConst.BYPASS_VALUE != zstep) {
			Observable<ModuleResponse> obGotoZ = Observable.defer(()->{
				return mm.execute(new RBMotorGotoFromHomeReq(RBMotorConst.BYPASS_VALUE,RBMotorConst.BYPASS_VALUE, zstep));
			});
			obList.add(obGotoZ);
		}		
		return Observable.concat(obList).takeLast(1)
				.doOnError(e->raiseMotorAutoHomingReq());
	}
	/**
	 * 取得A1 home位置
	 * @return  RBMotorStepInfoResp 參考其中A1Home_X, A1Home_Y, A1Home_Z
	 */
	public Observable<ModuleResponse> getA1Home() {
		return Observable.defer(()->mm.execute(new RBMotorGetA1HomeStepReq()));
	}
	/**
	 * 設定A1 home位置 (單位:步)
	 * 
	 * @param x
	 * @param y
	 * @param z
	 * @return
	 */
	public Observable<ModuleResponse> setA1Home(int x,int y, int z) {
		return Observable.defer(()->mm.execute(new RBMotorSetA1HomeStepReq(x, y, z))				
				.doOnNext(resp->{
					logger.debug("Set A1 Home Done");
					RBMotorStepInfoResp stepInfo = new RBMotorStepInfoResp();
					stepInfo.putValue(Type.A1Home_X, x);
					stepInfo.putValue(Type.A1Home_Y, y);
					stepInfo.putValue(Type.A1Home_Z, z);				
					a1Home.setValue(stepInfo);					
				}));				
	}
	
	//==============================================================
	//
	// System Functions
	//
	//==============================================================
	/**
	 * 設定服務模式
	 * @param state EnableState.ENABLE:啟動，EnableState.DISABLE:關閉
	 * @return
	 */
	public Observable<ModuleResponse> setServiceMode(EnableState state) {
		return Observable.defer(()->mm.execute(new RBSetServiceReq(state.getValue())));
	}
	/**
	 * 開關外蓋
	 * @param state OpenState.OPEN:開蓋，OpenState.CLOSE:關蓋
	 * @param power 功率設定(0~100)
	 * @return
	 */
	public Observable<ModuleResponse> setLid(OpenState state, int power) {
		return Observable.defer(()->mm.execute(new RBSetLidReq(state.getValue(), power)));
	}	
	/**
	 * 開關白光LED
	 * @param state EnableState.ENABLE:啟動，EnableState.DISABLE:關閉
	 * @return
	 */
	public Observable<ModuleResponse> setBL(EnableState state) {
		return Observable.defer(()->mm.execute(new RBSetBrightLedReq(state.getValue())));
	}
	/**
	 * 開關螢光LED
	 * @param state EnableState.ENABLE:啟動，EnableState.DISABLE:關閉
	 * @param power 功率設定(0~100)
	 * @return
	 */
	public Observable<ModuleResponse> setFL(EnableState state, int power) {
		return Observable.defer(()->mm.execute(new RBSetFluorLedReq(state.getValue(), power)));
	}
	/**
	 * 開關螢光LED遮簾
	 * @param state OpenState.OPEN:開啟，OpenState.CLOSE:關閉
	 * @return
	 */
	public Observable<ModuleResponse> setFLShutter(OpenState state){
		return  Observable.defer(()->mm.execute(new RBSetFluorShutterReq(state.getValue())));
	}	
	
	// #387: [CR20190104-8#3] DeXipher機台在讀取掃盤時，機台應顯示橘色燈號
	/**
	 * 開關System LED
	 * @param state EnableState.ENABLE:啟動，EnableState.DISABLE:關閉
	 * @return
	 */
	public Observable<ModuleResponse> setSystemLed(EnableState state) {
		return Observable.defer(()->mm.execute(new RBSetSystemLedReq(state.getValue())));
	}
	
	//==============================================================
	//
	// Camera Functions
	//
	//==============================================================	
	/**
	 * 開關相機電源
	 * @param state EnableState.ENABLE:開啟，EnableState.DISABLE:關閉
	 * @return
	 */
	public Observable<ModuleResponse> setCameraPower(EnableState state) {
		return Observable.defer(()->mm.execute(new RBSetCameraReq(state.getValue())));
	}
	/**
	 * 開關即時相機預覽視窗
	 * @param state EnableState.ENABLE:開啟，EnableState.DISABLE:關閉
	 * @return
	 */
	public Observable<ModuleResponse> setCameraPreview(EnableState state) {		
		RCCameraSetPreviewReq Cam_Ob = new RCCameraSetPreviewReq();
		Cam_Ob.setEnable((state.getValue()>0)?true:false);		
		return Observable.defer(()->mm.execute(Cam_Ob));
	}
	/**
	 * 設定相機曝光時間
	 * @param time 曝光時間(us)
	 * @return
	 */
	public Observable<ModuleResponse> setCameraExposure(int time) {
		return Observable.defer(()->{
			RCCameraSetFeatureReq req = new RCCameraSetFeatureReq();
			req.setFeature(RCCameraSetFeatureReq.Feature.ExposureTimeAbs, String.valueOf(time));
			return mm.execute(req);
		});
	}
	/**
	 * 設定相片格式
	 * @param format 相片格式
	 * @return
	 */
	public Observable<ModuleResponse> setCameraPixelFormat(PixelFormat format) {
		return Observable.defer(()->{
			RCCameraSetFeatureReq req = new RCCameraSetFeatureReq();
			req.setFeature(Feature.PixelFormat, format.name());			
			return mm.execute(req);			
		});		
	}
	/**
	 * 拍攝單張相片	
	 * @return 照片路徑
	 */
	public Observable<String> takeCameraImage() {	
		return Observable.defer( ()->mm.execute(new RCCameraTakeImageReq())
				.cast(RCCameraTakeImageDone.class)
					.map(done->done.getImagePath()) );
	}
	/**
	 * 拍攝單張相片，並指定相片格式
	 * @param format 相片格式
	 * @return 照片路徑
	 */
	public Observable<String> takeCameraImage(PixelFormat format) {	
		List<Observable<?>> obTasks = new ArrayList<>();
		obTasks.add(setCameraPixelFormat(format));
		obTasks.add(takeCameraImage());
		
		return Observable.concat(obTasks)
				.filter(resp->resp instanceof String)
				.cast(String.class);
	}
	/**
	 * 指定照片儲存位置
	 * @param folder 照片儲存位置
	 * @return
	 */
	public Observable<ModuleResponse> setCameraImagePath(File folder) {
		return Observable.defer(()->{
			folder.mkdirs();			
			return mm.execute(new RCCameraSetImagePathReq(folder.getCanonicalPath()+"\\"));			
		});				
	}
	/**
	 * 執行對焦
	 * @param base 對焦開始位置
	 * @param range 對焦範圍
	 * @param exposure 相機曝光值
	 * @return 對焦進度物件
	 * 
	 * @see AutoFocusProgress
	 */
	public Observable<AutoFocusProgress> doAutoFocus(int base, int range, int exposure)  {
		return Observable.defer(()->{
			autofocusOperator.setBase(base);
			autofocusOperator.setExposure(exposure);
			autofocusOperator.setRange(range);
		
			return autofocusOperator.execute();
		});			
	}
	

	//==============================================================
	//
	// Calibration Functions
	//
	//==============================================================
	/**
	 * 取得螢光校正操作物件
	 * @return 校正操作物件
	 */
	public CalibrationOperator getCalibrationOperator() {
		return this.calibrationOperator;
	}
	/**
	 * 執行螢光校正
	 * @param expTime 相機曝光值
	 * @param path 相片儲存路徑
	 * @return 校正進度物件
	 */
	public Observable<CalibrationProgress> calibrate(int expTime, String path) {
		return calibrate(expTime, path, true);
	}
	/**
	 * 執行螢光校正
	 * @param expTime 相機曝光值
	 * @param path 相片儲存路徑
	 * @param bMotorGoHome 執行完畢後馬達是否回到原點，true:回到原點，false:不回原點
	 * @return 校正進度物件
	 */
	public Observable<CalibrationProgress> calibrate(int expTime, String path, boolean bMotorGoHome) {
		calibrationOperator.setExpTime(expTime);
		calibrationOperator.setImagePath(path);
 		return calibrationOperator.execute(bMotorGoHome)
 				.doOnError(e->raiseMotorAutoHomingReq());
	}
	/**
	 * 停止目前進行中的校正操作
	 */
	public void cancelCalibration() {
		calibrationOperator.cancel();
	}
	/**
	 * 設定螢光校正值
	 * @param calibRecord 螢光校正參數
	 * @return
	 */
	public Observable<ModuleResponse> setCalibrationData(CalibrationParameter calibRecord) {
		return Observable.defer(()->{
			byte[] slopeBytes = ByteBuffer.allocate(8).putDouble(calibRecord.getSlope()).array();
			byte[] interceptBytes = ByteBuffer.allocate(8).putDouble(calibRecord.getIntercept()).array();
			byte[] timeBytes = ByteBuffer.allocate(8).putLong(calibRecord.getTimestamp()).array();
			
			byte[] calibBytes = new byte[slopeBytes.length+interceptBytes.length+timeBytes.length];
			int offset = 0;
			System.arraycopy(slopeBytes, 0, calibBytes, 0, slopeBytes.length);
			offset += slopeBytes.length;
			System.arraycopy(interceptBytes, 0, calibBytes, offset, interceptBytes.length);
			offset += interceptBytes.length;
			System.arraycopy(timeBytes, 0, calibBytes, offset, timeBytes.length);
			
			//String data = new String(calibBytes);
			RBSetCalibrationDataReq req = new RBSetCalibrationDataReq();
			req.setCalibrationData(calibBytes);
			return mm.execute(req)
					.doOnComplete(()->{
						calibration.set(calibRecord);  //refresh data
					});
		});
	}
	/**
	 * 取得螢光校正值，並更新至calibration變數，可透過calibrationProeprty存取
	 * 
	 * @return RBGetCalibrationDataDone
	 */
	public Observable<ModuleResponse> getCalibrationData() {
		return Observable.defer(()->{
			return mm.execute(new RBGetCalibrationDataReq())
			.doOnNext(item->{
				RBGetCalibrationDataDone calibData = (RBGetCalibrationDataDone)item;
				CalibrationParameter record = CalibrationParameter.parse(calibData.getCalibrationData());
				calibration.set(record);
			});
		});		
	}
	/****************************
	public CalibrationParameter parseCalibrateData(byte[] data) {
		byte[] calibBytes = data;
		logger.debug("calibBytes length:"+calibBytes.length);
		byte[] slopeBytes = new byte[8];
		byte[] interceptBytes = new byte[8];
		byte[] timeBytes = new byte[8];
		
		int offset = 0;
		System.arraycopy(calibBytes, 0, slopeBytes, 0, slopeBytes.length);
		offset += slopeBytes.length;
		System.arraycopy(calibBytes, offset, interceptBytes,0, interceptBytes.length);
		offset += interceptBytes.length;
		System.arraycopy(calibBytes, offset, timeBytes, 0, timeBytes.length);
		
		double slope = ByteBuffer.wrap(slopeBytes).getDouble();

		double intercept = ByteBuffer.wrap(interceptBytes).getDouble();

		long timestamp = ByteBuffer.wrap(timeBytes).getLong();
		
		System.out.println(slope+":"+intercept+":"+timestamp);
		
		//TODO: given a default value???
		
		return new CalibrationParameter(slope, intercept, timestamp);
		
	}
	**************************/
	
	//==============================================================
	//
	// Plate Scanning Functions
	//
	//==============================================================	
	/**
	 * 掃描wells及辨識beads
	 * @param setting 掃描參數設定
	 * @return 掃描進度事件
	 */
	public Observable<PlateScanProgress> scanPlate(PlateScanSetting setting){
		plateScanOperator.setSetting(setting);
		return plateScanOperator.execute()
				.doOnError(e->raiseMotorAutoHomingReq()); 
	}
	/**
	 * 取消正在進行的掃描
	 */
	public void cancelPlateScanning() {
		plateScanOperator.cancel();
	}
	/**
	 * 取得well掃描操作的狀態
	 * @return well掃描操作的狀態
	 */
	public PlateScanContext getPlateScanContext() {
		return plateScanContext;
	}	
	

	//==============================================================
	//
	// Well Center Detection
	//
	//==============================================================	
	/**
	 * 取得圓心校正的操作物件
	 * @return
	 */
	public WellCenterDetOperator getWellCenterDetOperator() {
		return this.wellCenterDetOperator;
	}
	/**
	 * 設定圓心校正參數
	 * @param a1StepX a1_home x軸位置
	 * @param a1StepY a1_home y軸位置
	 * @param a1StepZ a1_home z軸位置
	 * @param wellIdx well索引值
	 * @param imagePath 相片的儲存位置
	 * @param pattern 拍照模版
	 * @param plateInfo 96孔盤描述物件
	 */
	public void setWellCenterParams(int a1StepX, int a1StepY, int a1StepZ, int wellIdx, String imagePath, FramePattern pattern, Plate96Info plateInfo) {
		this.wellCenterDetOperator.setA1Home(a1StepX, a1StepY, a1StepZ);
		this.wellCenterDetOperator.setWellIdx(wellIdx);
		this.wellCenterDetOperator.setExpTime(18000);
		this.wellCenterDetOperator.setImagePath(imagePath);
		this.wellCenterDetOperator.setPlateInfo(plateInfo);
		this.wellCenterDetOperator.setPattern(pattern);
	}
	/**
	 * 執行圓心校正
	 * @return 圓心校正進度事件
	 */
	public Observable<WellCenterDetInfo> detectWellCenter() {		
		return wellCenterDetOperator.execute()
				.doOnError(e->raiseMotorAutoHomingReq());
	}

	//==============================================================
	//
	// Recognize Operation
	//
	//==============================================================	
	public Observable<RecogProgress> recognize(BeadVersionEnum version, String stdImgPath, String...fluImgPaths) {
		this.recognizeOperator.setBeadVersion(version);
		this.recognizeOperator.setImagePath(stdImgPath, fluImgPaths);
		return this.recognizeOperator.execute();
	}
	
}
