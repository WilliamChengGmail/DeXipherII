package tirc.ma.plexbio.p1000.bmb;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import tirc.lib.comm.codec.Command;
import tirc.ma.dexipher_config.DeXipherSettings;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBModule;
import tirc.ma.modules.reader.bmb.intf.RBSystemException;
import tirc.ma.modules.reader.bmb.intf.RBSetCameraDone;
import tirc.ma.modules.reader.bmb.intf.RBSetCameraReq;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedDone;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetCalibrationDataDone;
import tirc.ma.modules.reader.bmb.intf.RBSetCalibrationDataReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorLedDone;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetLidDone;
import tirc.ma.modules.reader.bmb.intf.RBSetLidReq;
import tirc.ma.modules.reader.bmb.intf.RBSetServiceDone;
import tirc.ma.modules.reader.bmb.intf.RBSetFlourShutterDone;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorShutterReq;
import tirc.ma.modules.reader.bmb.intf.RBSetServiceReq;
import tirc.ma.modules.reader.bmb.intf.RBSetSystemLedDone;
import tirc.ma.modules.reader.bmb.intf.RBSetSystemLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetInformationDone;
import tirc.ma.modules.reader.bmb.intf.RBSetInformationReq;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthReq;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.RBInfoGetType;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationDone.ReaderModel;
import tirc.ma.modules.reader.bmb.intf.RBGetInformationReq;
import tirc.ma.modules.reader.bmb.intf.RBGetOperatingLifeReq;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusReq;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemDone;
import tirc.ma.modules.reader.bmb.intf.RBInitSystemReq;
import tirc.ma.modules.reader.bmb.intf.RBGetCalibrationDataDone;
import tirc.ma.modules.reader.bmb.intf.RBGetCalibrationDataReq;
import tirc.ma.modules.reader.bmb.intf.RBGetHealthDone;
import tirc.ma.modules.reader.bmb.intf.RBGetOperatingLifeDone;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone;
import tirc.ma.plexbio.p1000.bmb.P1000Dispatcher.HID_STATE;
import tirc.ma.plexbio.p1000.bmb.cmd.AutoCheckStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.AutoCheckStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.DeviceStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.DeviceStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.PositionSensorStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.PositionSensorStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadHighByteCalibrationDataRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadHighByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadHighByteSerialNumberRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadHighByteSerialNumberResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadLowByteCalibrationDataRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadLowByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadLowByteSerialNumberRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadLowByteSerialNumberResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMedByteCalibrationDataRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMedByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadSMotorLifeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadSMotorLifeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadServiceModeStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadServiceModeStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadXMotorLifeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadXMotorLifeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadYMotorLifeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadYMotorLifeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadZMotorLifeRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadZMotorLifeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.SystemStatusRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.SystemStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteDCMotorControlRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteDCMotorControlResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteHighByteCalibrationDataRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteHighByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteHighByteSerialNumberRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteHighByteSerialNumberResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteLowByteCalibrationDataRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteLowByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteLowByteSerialNumberRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteLowByteSerialNumberResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMedByteCalibrationDataRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMedByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMoveDirectionRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteMotorMoveDirectionResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteServiceModeEnableRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteServiceModeEnableResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteSystemControlRequest;
import tirc.ma.plexbio.p1000.bmb.cmd.WriteSystemControlResponse;

@Component
public class P1000BmbModuleEntry extends ReaderBMBModule {
	
	private static final Logger logger = LoggerFactory.getLogger(P1000BmbModuleEntry.class);
	
	@Resource  
	private P1000Dispatcher dispatcher;

	@Resource
	private PlexbioP1000BmbDeviceParameter Bmb_Device;
	
	private P1000BmbMotorModuleEntry MotorModule;
	
	private ReaderModel model = ReaderModel.VER_1_5;
		
	public P1000BmbModuleEntry() {
		
		RBGetHealthReq.executeMethod			= this::system_getHealth;
		RBGetStatusReq.executeMethod      		= this::system_getStatus;
		RBGetOperatingLifeReq.executeMethod		= this::system_getLifeInfo;
		RBGetInformationReq.executeMethod		= this::system_getInfo;
		RBSetInformationReq.executeMethod 		= this::system_setInfo;
		RBSetLidReq.executeMethod   			= this::lid_setPosition;
		RBSetFluorLedReq.executeMethod			= this::fluorled_setPower;
		RBSetBrightLedReq.executeMethod			= this::brled_setPower;
		RBSetCameraReq.executeMethod			= this::camera_setPower;
		RBSetFluorShutterReq.executeMethod		= this::fluorShutter_setPosition;	
		RBSetServiceReq.executeMethod 			= this::system_setService;
		RBInitSystemReq.executeMethod			= this::system_waitReadyAndInit;
		RBSetCalibrationDataReq.executeMethod 	= this::system_setCalibrationData;
		RBGetCalibrationDataReq.executeMethod 	= this::system_getCalibrationData;
		// #387: [CR20190104-8#3] DeXipher機台在讀取掃盤時，機台應顯示橘色燈號
		RBSetSystemLedReq.executeMethod 		= this::systemled_setEnable;

		MotorModule = new P1000BmbMotorModuleEntry();
	}
	
	public int init() {
		
		MotorModule.setDependencies(dispatcher, Bmb_Device, this);
		
		if (0==dispatcher.open()) {
			dispatcher.setHidState(HID_STATE.ALREADY_CONNECTED);
		}
		
		DeXipherSettings setting =  DeXipherSettings.getInstance();
		if (null==setting) {
			logger.error("system setting file not found");
		}
		//System.out.println(setting.toString());
		
		return 0; 
	}
	
	public int destroy() {
		return dispatcher.close();
	}
	
	public ReaderModel getModel() {
		return model;
	}
	
	public Observable<ModuleResponse> system_waitReadyAndInit(ModuleRequest request) {
		// check hid open status
		Observable<Boolean> obOpenHID = Observable.fromCallable(()->{
				HID_STATE hidState = dispatcher.getHidState(); 
				if (HID_STATE.NOT_CONNECTED==hidState) {
					 if (0==dispatcher.open()) {
						 hidState = HID_STATE.ALREADY_CONNECTED;
						 dispatcher.setHidState(HID_STATE.ALREADY_CONNECTED);
						 return Boolean.TRUE;
					 } 
					 return Boolean.FALSE; 
				}				
				return Boolean.TRUE;   
			});			
		
		// check bmb_init flag
		Observable<Boolean> obCheckBmbInit = dispatcher.rxSend(new DeviceStatusRequest())
				.cast(DeviceStatusResponse.class)
				.map(resp -> resp.getSystemInitialFinish())
				.onErrorReturnItem(Boolean.FALSE);  // catch any exception
				
		
		// repeat to check status
		Observable<Boolean> obChkBmbInitTimer = Observable.interval(0, 1, TimeUnit.SECONDS)
			.flatMap(i->obOpenHID) 	
			.filter(result->result) 	// check open success, if true goto next else filter out.
			.flatMap(b->obCheckBmbInit)
			.takeUntil(result->result);	// check if bmb init finished
		
		// check the model version	 
		Observable<Boolean> obChkReaderModel = system_getInfo(new RBGetInformationReq())
			.cast(RBGetInformationDone.class)
			.doOnNext(result->{
				this.model = result.getInfo(RBInfoGetType.READER_MODEL);
			})
			.doOnError(e->{
				this.model = ReaderModel.VER_1_0;
			})
			.doFinally(()->{
				logger.debug("reader model: {}", this.model.name());
			})
			.map(result->true)
			.onErrorReturnItem(true);

		
		ArrayList<Observable<Boolean>> obTasks = new ArrayList<Observable<Boolean>>();
		obTasks.add(obChkBmbInitTimer);
		obTasks.add(obChkReaderModel);
		obTasks.add(MotorModule.motor_init());
		
		 return Observable.concat(obTasks)
			.toList()
			.toObservable()
			.map(m->new RBInitSystemDone());		
	}
	
	public Observable<ModuleResponse> system_setService (ModuleRequest request) {
		
		boolean state = (0!=((RBSetServiceReq)request).getState());
		
		WriteServiceModeEnableRequest service_cmd = new WriteServiceModeEnableRequest(Bmb_Device);
		service_cmd.setServiceModeEnable(state);
		
		return dispatcher.rxSend(service_cmd)
			.map(cmd -> {
				if (cmd instanceof WriteServiceModeEnableResponse) {
					return new RBSetServiceDone();
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");
				}
			});
	}

	public Observable<ModuleResponse> lid_setPosition(ModuleRequest request) {

		boolean state = (0!=((RBSetLidReq)request).getState());
		int power     = ((RBSetLidReq)request).getPower();

		WriteMotorMoveDirectionRequest dir_cmd = new WriteMotorMoveDirectionRequest(Bmb_Device) ;
		dir_cmd.setMotorMoveDirectionDC(state?1:0);
		
		WriteDCMotorControlRequest ctrl_cmd = new WriteDCMotorControlRequest(Bmb_Device) ;
		ctrl_cmd.setDCMotorPWM(power);
		
		Observable<Boolean> obCheckLidPos = dispatcher.rxSend(new PositionSensorStatusRequest())
				.flatMap(cmd -> {
					if (cmd instanceof PositionSensorStatusResponse) {
						if (state==((PositionSensorStatusResponse)cmd).getLidStatus()) { //finished
							return Observable.just(Boolean.TRUE);
						} else {
							return Observable.just(Boolean.FALSE);
						}
					} else {
						throw new RBSystemException("unknown response("+cmd.toString()+")");
					}
				});
		
		Observable<ModuleResponse> obCheckLidePosTimer = Observable.interval(100, TimeUnit.MILLISECONDS)
					.flatMap(ti -> obCheckLidPos)
					.filter(finished -> (true==finished))
					.map(finished -> new RBSetLidDone())
					.cast(ModuleResponse.class)
					.take(1)
					.timeout(15, TimeUnit.SECONDS);

		
		return Observable.concat(dispatcher.rxSend(dir_cmd), dispatcher.rxSend(ctrl_cmd))
			.flatMap(cmd -> {
				if (cmd instanceof WriteMotorMoveDirectionResponse) {
					return Observable.empty();
				} else if (cmd instanceof WriteDCMotorControlResponse){
					return obCheckLidePosTimer;
				} else 
					throw new RBSystemException("unknown response("+cmd.toString()+")");
			});

	}
	
	public Observable<ModuleResponse> system_getHealth(ModuleRequest request) {
		
		logger.trace("system_getHealth");
		
		return dispatcher.rxSend(new AutoCheckStatusRequest())
			.map(cmd -> {
				if (cmd instanceof AutoCheckStatusResponse) {
					RBGetHealthDone resp = new RBGetHealthDone();
					AutoCheckStatusResponse autochk = (AutoCheckStatusResponse)cmd;
					resp.putStatus(RBGetHealthDone.RBHealthType.FAN, (autochk.getFanCheckError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.FLUOR_SHUTTER, (autochk.getShuttleError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.MOTOR_X, (autochk.getXaxiError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.MOTOR_Y, (autochk.getYaxiError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.MOTOR_Z, (autochk.getZaxiError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.BRIGHT_LED, (autochk.getFlashLedError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.FLUOR_LED, (autochk.getFluorescenceLedError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.MEMORY, (autochk.getEepromError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.HEAT_SINK_ISOLATION, (autochk.getHeatSinkIsolationError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.FLUOR_LED_ISOLATION, (autochk.getFluorescenceLedIsolationError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.FLUOR_LED_TEMPERATURE, (autochk.getFluorescenceLedTemperatureError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.LIGHT_GUIDE, (autochk.getLightGuideError()?1:0));
					resp.putStatus(RBGetHealthDone.RBHealthType.MOTOR_DC, (autochk.getDCMotorError()?1:0));
					return resp;
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");
				}
			});
	}
	
	public Observable<ModuleResponse> system_getStatus(ModuleRequest request) {
		
		ArrayList<Observable<Command>> observables = new ArrayList<Observable<Command>>();
		observables.add(dispatcher.rxSend(new DeviceStatusRequest()));
		observables.add(dispatcher.rxSend(new SystemStatusRequest()));
		observables.add(dispatcher.rxSend(new PositionSensorStatusRequest()));
		observables.add(dispatcher.rxSend(new ReadServiceModeStatusRequest()));
				
		return Observable.concat(observables)
			.toList()
			.toObservable()
			.map(list -> {
				
				RBGetStatusDone ret = new RBGetStatusDone();
				
				for (Command cmd:list) {
					if (cmd instanceof DeviceStatusResponse) {
						DeviceStatusResponse resp = (DeviceStatusResponse)cmd;
						
						ret.putStatus(RBGetStatusDone.RBStatusType.FLUOR_LED_STATE,resp.getFluorescenceLedSwitch()?1:0);
						ret.putStatus(RBGetStatusDone.RBStatusType.FLUOR_LED_BRIGHTNESS,resp.getFluorescenceLedBrightness());
						//=====================================================================
						// BMB protocol define: fluor_shutter state: (true:close, false: open)
						// We define fluor_shutter state: (0: close, 1: open)
						ret.putStatus(RBGetStatusDone.RBStatusType.FLUOR_SHUTTER_STATE,resp.getFluorescenceShutterLedSwitch()?0:1);  
						ret.putStatus(RBGetStatusDone.RBStatusType.BRIGHT_LED_STATE,resp.getFlashLedSwitch()?1:0 );
						ret.putStatus(RBGetStatusDone.RBStatusType.CAMERA_STATE,resp.getCameraPowerSwitch()?1:0);
						ret.putStatus(RBGetStatusDone.RBStatusType.STANDBY_LED_STATE,resp.getWhiteLedSwitch()?1:0);
						ret.putStatus(RBGetStatusDone.RBStatusType.WARNING_LED_STATE,resp.getRedLedSwitch()?1:0);
						ret.putStatus(RBGetStatusDone.RBStatusType.MASTER_SYSTEM,resp.getMasterWorkingStatus()?1:0);
						ret.putStatus(RBGetStatusDone.RBStatusType.SYSTEM_INITIALIZED,resp.getSystemInitialFinish()?1:0);
						ret.putStatus(RBGetStatusDone.RBStatusType.FLUOR_LIGHT_SENSOR_VALUE,resp.getFluLedLightSensor());
						ret.putStatus(RBGetStatusDone.RBStatusType.BRIGHT_LIGHT_SENSOR_VALUE,resp.getFlashLedLightSensor());
						ret.putStatus(RBGetStatusDone.RBStatusType.SYSTEM_TEMPERATURE,resp.getThermalHighWarning()?70:0);
						
					} else if (cmd instanceof SystemStatusResponse) {
						SystemStatusResponse resp = (SystemStatusResponse)cmd;
						
						ret.putStatus(RBGetStatusDone.RBStatusType.FLUOR_LED_TEMPERATURE,resp.getFluorescenceLedTemperature());
						
					} else if (cmd instanceof PositionSensorStatusResponse) {
						PositionSensorStatusResponse resp = (PositionSensorStatusResponse)cmd;
						
						ret.putStatus(RBGetStatusDone.RBStatusType.BRIGHT_LIGHT_SENSOR_STATE,resp.getFlashLightSensorStatus()?1:0);
						ret.putStatus(RBGetStatusDone.RBStatusType.FLUOR_LIGHT_SENSOR_STATE, resp.getFlashLightSensorStatus()?1:0);
						ret.putStatus(RBGetStatusDone.RBStatusType.LID_STATE,resp.getLidStatus()?1:0);
						
					} else if (cmd instanceof ReadServiceModeStatusResponse) {
						ReadServiceModeStatusResponse resp = (ReadServiceModeStatusResponse)cmd;
						
						ret.putStatus(RBGetStatusDone.RBStatusType.SERVICE_MODE,resp.getServiceModeEnableFlag()?1:0);
						
					} else {
						throw new RBSystemException("unknown response("+cmd.toString()+")");
					}
				};
				return ret;
				
			});

	}
	
	public Observable<ModuleResponse> system_getLifeInfo(ModuleRequest request) {
		
		logger.trace("system_getLifeInfo");
		
		ArrayList<Observable<Command>> observables = new ArrayList<Observable<Command>>();
		observables.add(dispatcher.rxSend(new ReadXMotorLifeRequest()));
		observables.add(dispatcher.rxSend(new ReadYMotorLifeRequest()));
		observables.add(dispatcher.rxSend(new ReadZMotorLifeRequest()));
		observables.add(dispatcher.rxSend(new ReadSMotorLifeRequest()));
		observables.add(dispatcher.rxSend(new SystemStatusRequest()));
		
		return Observable.concat(observables)
			.toList()
			.toObservable()
			.map(list -> {
				RBGetOperatingLifeDone ret = new RBGetOperatingLifeDone();
				
				for (Command cmd: list) {
					if (cmd instanceof ReadXMotorLifeResponse) {
						ReadXMotorLifeResponse resp = (ReadXMotorLifeResponse)cmd;
						ret.putLifeInfo(RBGetOperatingLifeDone.RBOperLifeType.MOTOR_X, resp.getMotorMoveDistance_X());
					} else if (cmd instanceof ReadYMotorLifeResponse) {
						ReadYMotorLifeResponse resp = (ReadYMotorLifeResponse)cmd;
						ret.putLifeInfo(RBGetOperatingLifeDone.RBOperLifeType.MOTOR_Y, resp.getMotorMoveDistance_Y());
					} else if (cmd instanceof ReadZMotorLifeResponse) {
						ReadZMotorLifeResponse resp = (ReadZMotorLifeResponse)cmd;
						ret.putLifeInfo(RBGetOperatingLifeDone.RBOperLifeType.MOTOR_Z, resp.getMotorMoveDistance_Z());
					} else if (cmd instanceof ReadSMotorLifeResponse) {
						ReadSMotorLifeResponse resp = (ReadSMotorLifeResponse)cmd;
						ret.putLifeInfo(RBGetOperatingLifeDone.RBOperLifeType.FLUOR_SHUTTER, resp.getMotorMoveDistance_S());
					} else if (cmd instanceof SystemStatusResponse) {
						SystemStatusResponse resp = (SystemStatusResponse)cmd;	
						ret.putLifeInfo(RBGetOperatingLifeDone.RBOperLifeType.FLUOR_LED, resp.getOperationHour());
					} else {
						throw new RBSystemException("unknown response("+cmd.toString()+")");
					}
				}
				
				return ret;
			});
	}
	
	public Observable<ModuleResponse> system_getInfo(ModuleRequest request) {
		
		ArrayList<Observable<Command>> observables = new ArrayList<Observable<Command>>();
		observables.add(dispatcher.rxSend(new ReadLowByteSerialNumberRequest()));
		observables.add(dispatcher.rxSend(new ReadHighByteSerialNumberRequest()));
		observables.add(dispatcher.rxSend(new SystemStatusRequest()));
		
		return Observable.concat(observables)
			.toList()
			.toObservable()
			.map(list -> {
				RBGetInformationDone ret = new RBGetInformationDone();
				String szHigh = "";
				String szLow  = "";
				for (Command cmd: list) {
					if (cmd instanceof ReadHighByteSerialNumberResponse) {
						ReadHighByteSerialNumberResponse resp = (ReadHighByteSerialNumberResponse)cmd;
						szHigh = new String(resp.getSerialNumberHighByte());
					} else if (cmd instanceof ReadLowByteSerialNumberResponse) {
						ReadLowByteSerialNumberResponse resp = (ReadLowByteSerialNumberResponse)cmd;
						szLow = new String(resp.getSerialNumberLowByte());
					} else if (cmd instanceof SystemStatusResponse) {
						SystemStatusResponse resp = (SystemStatusResponse)cmd;
						ret.putInfo(RBGetInformationDone.RBInfoGetType.PCB_VERSION, resp.getPcbVersion());
					} else {
						throw new RBSystemException("unknown response("+cmd.toString()+")");
					}
				}
				String sn = szLow.concat(szHigh).trim();
				ret.putInfo(RBGetInformationDone.RBInfoGetType.SERIAL_NUMBER, sn);
				if (sn.isEmpty()) {
					ret.putInfo(RBInfoGetType.READER_MODEL, RBGetInformationDone.ReaderModel.VER_1_0);
				} else {
					ret.putInfo(RBInfoGetType.READER_MODEL, RBGetInformationDone.ReaderModel.VER_1_5);
				}				

				return ret;
			});
	}	
	
	public Observable<ModuleResponse> system_setInfo(ModuleRequest request) {
		
		ArrayList<Observable<Command>> observables = new ArrayList<Observable<Command>>();
		
		HashMap<RBSetInformationReq.RBInfoSetType, Object> infoList = ((RBSetInformationReq)request).getAllInfo(); 
				
		infoList.forEach((type, value) -> {
			if (type==RBSetInformationReq.RBInfoSetType.SERIAL_NUMBER) {
				WriteLowByteSerialNumberRequest low_cmd = new WriteLowByteSerialNumberRequest(Bmb_Device);
				low_cmd.setWriteLowByteSerialNumber(((String)value).getBytes());
				observables.add(dispatcher.rxSend(low_cmd));
				
				WriteHighByteSerialNumberRequest high_cmd = new WriteHighByteSerialNumberRequest(Bmb_Device);
				high_cmd.setWriteHighByteSerialNumber(((String)value).getBytes());
				observables.add(dispatcher.rxSend(high_cmd));
				
			}
		});
		
		if (observables.isEmpty()) {
			//return Observable.just(1).map(i->new RBSetInformationDone());
			return Observable.just(new RBSetInformationDone());
		} else {
			return Observable.concat(observables)
				.toList()
				.toObservable()
				.map(list -> {
					for (Command cmd: list) {
						if (cmd instanceof WriteLowByteSerialNumberResponse) {
							// do nothing
						} else if (cmd instanceof WriteHighByteSerialNumberResponse)  {
							// do nothing
						} else {
							throw new RBSystemException("unknown response("+cmd.toString()+")");
						}
					}
					RBSetInformationDone ret = new RBSetInformationDone();
					return ret;
				});
		}
		
	}
	
	public Observable<ModuleResponse> system_getCalibrationData(ModuleRequest request) {
		
		if (ReaderModel.VER_1_0 == this.model) {
			System.out.println("load calib from setting");
			String base64Str = DeXipherSettings.getInstance().getReader_fl_calib_data();
			System.out.println(new String(base64Str));
			byte[] calibData = Base64.getDecoder().decode(base64Str);
			return Observable.just(new RBGetCalibrationDataDone(calibData));
		}

		System.out.println("load calib from flash");
		ArrayList<Observable<Command>> observables = new ArrayList<Observable<Command>>();
		observables.add(dispatcher.rxSend(new ReadLowByteCalibrationDataRequest()));
		observables.add(dispatcher.rxSend(new ReadMedByteCalibrationDataRequest()));
		observables.add(dispatcher.rxSend(new ReadHighByteCalibrationDataRequest()));
		
		return Observable.concat(observables)
			.toList()
			.toObservable()
			.map(list -> {
				byte[] lowBytes  = new byte[15];
				byte[] mediumBytes = new byte[15];
				byte[] highBytes = new byte[6];
				
				for (Command cmd: list) {
					if (cmd instanceof ReadHighByteCalibrationDataResponse) {
						ReadHighByteCalibrationDataResponse resp = (ReadHighByteCalibrationDataResponse)cmd;
						highBytes = resp.getCalibrationData();
					} else if (cmd instanceof ReadMedByteCalibrationDataResponse) {
						ReadMedByteCalibrationDataResponse resp = (ReadMedByteCalibrationDataResponse)cmd;
						mediumBytes = resp.getCalibrationData();
					} else if (cmd instanceof ReadLowByteCalibrationDataResponse) {
						ReadLowByteCalibrationDataResponse resp = (ReadLowByteCalibrationDataResponse)cmd;
						lowBytes = resp.getCalibrationData();
					} else {
						throw new RBSystemException("unknown response("+cmd.toString()+")");
					}
				}
								
				byte[] calibBytes = new byte[lowBytes.length+mediumBytes.length+highBytes.length];
				int offset = 0;
				System.arraycopy(lowBytes, 0, calibBytes, 0, lowBytes.length);
				offset += lowBytes.length;
				System.arraycopy(mediumBytes, 0, calibBytes, offset, mediumBytes.length);
				offset += mediumBytes.length;
				System.arraycopy(highBytes, 0, calibBytes, offset, highBytes.length);
				
				RBGetCalibrationDataDone ret = new RBGetCalibrationDataDone(calibBytes);
								
				return ret;
			});
	}
	
	public Observable<ModuleResponse> system_setCalibrationData(ModuleRequest request) {

		byte[] data = ((RBSetCalibrationDataReq)request).getCalibrationData();
		
		byte[] calibrationData = new byte[36];		
		Arrays.fill(calibrationData, (byte)0);
		
		int length = data.length;		
		if (data.length > calibrationData.length) length = calibrationData.length;
		
		System.arraycopy(data, 0, calibrationData, 0, length);
				
		System.out.println("save calib to setting");
		byte[] base64Str = Base64.getEncoder().encode(calibrationData);
		System.out.println(new String(base64Str));
		DeXipherSettings.getInstance().setReader_fl_calib_data(new String(base64Str));
		DeXipherSettings.getInstance().save();
		
		if (ReaderModel.VER_1_0 == this.model) {
			return Observable.just(new RBSetCalibrationDataDone());
		}
		
		System.out.println("save calib to flash");
		
		ArrayList<Observable<Command>> observables = new ArrayList<Observable<Command>>();
		
		WriteLowByteCalibrationDataRequest low_cmd = new WriteLowByteCalibrationDataRequest(Bmb_Device);
		low_cmd.setCalibrationData(calibrationData);
		observables.add(dispatcher.rxSend(low_cmd));
		
		WriteMedByteCalibrationDataRequest med_cmd = new WriteMedByteCalibrationDataRequest(Bmb_Device);
		med_cmd.setCalibrationData(calibrationData);
		observables.add(dispatcher.rxSend(med_cmd));
				
		WriteHighByteCalibrationDataRequest high_cmd = new WriteHighByteCalibrationDataRequest(Bmb_Device);
		high_cmd.setCalibrationData(calibrationData);
		observables.add(dispatcher.rxSend(high_cmd));

		if (observables.isEmpty()) {
			return Observable.just(new RBSetCalibrationDataDone());
		} else {
			return Observable.concat(observables)
				.toList()
				.toObservable()
				.map(list -> {
					for (Command cmd: list) {
						if (cmd instanceof WriteLowByteCalibrationDataResponse) {
							// do nothing
						} else if (cmd instanceof WriteMedByteCalibrationDataResponse)  {
							// do nothing
						} else if (cmd instanceof WriteHighByteCalibrationDataResponse) {
						} else {
							throw new RBSystemException("unknown response("+cmd.toString()+")");
						}
					}
					RBSetCalibrationDataDone ret = new RBSetCalibrationDataDone();
					return ret;
				});
		}
		
	}
		
	public Observable<ModuleResponse> fluorled_setPower(ModuleRequest request) {
		
		boolean state =  (0!=((RBSetFluorLedReq)request).getState());
		int brightness =  ((RBSetFluorLedReq)request).getBrightness();
			
		// get current status
		Observable<ModuleResponse> obExecuteCmd = dispatcher.rxSend(new DeviceStatusRequest())
			.flatMap(cmd -> {  
				if (cmd instanceof DeviceStatusResponse) {
					// set new status , keep other field values
					WriteSystemControlRequest sysCtrl = new WriteSystemControlRequest(Bmb_Device);
					sysCtrl.setFluorescenceStatus(state);
					sysCtrl.setFluorescenceBrightness(brightness);
					return dispatcher.rxSend(sysCtrl);
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			})
			.map(cmd -> {
				if (cmd instanceof WriteSystemControlResponse ) {
					return new RBSetFluorLedDone();
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			});
		
		Observable<ModuleResponse> obExecutionCondCheck = MotorModule.checkExecutionCondition(); 
		
		return Observable.concat(obExecutionCondCheck, obExecuteCmd);
		
	}

	public Observable<ModuleResponse> brled_setPower(ModuleRequest request) {
		
		boolean state =  (0!=((RBSetBrightLedReq)request).getState());
				
		Observable<RBSetBrightLedDone> obChkTimer = Observable.interval(10, TimeUnit.MILLISECONDS)
				.flatMap(i->{
					//logger.debug("obChkTimer:"+i);
					return dispatcher.rxSend(new DeviceStatusRequest());
				})
				.cast(DeviceStatusResponse.class)
				.filter(status->(status.getFlashLedSwitch()==state))
				.map(status->{ 
					//logger.debug("RBSetBrightLedDone:{}"+status.getFlashLedSwitch());
					return new RBSetBrightLedDone();
				})
				.take(1)
				.timeout(15, TimeUnit.SECONDS);;
		
		
		// get current status
		Observable<ModuleResponse> obExecuteCmd = dispatcher.rxSend(new DeviceStatusRequest())
			.flatMap(cmd -> {  
				if (cmd instanceof DeviceStatusResponse) {
					// set new status , keep other field values
					WriteSystemControlRequest sysCtrl = new WriteSystemControlRequest(Bmb_Device);
					sysCtrl.setFlashLEDStatus(state);
					return dispatcher.rxSend(sysCtrl);
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			})
			.flatMap(cmd -> {
				if (cmd instanceof WriteSystemControlResponse ) {
					return obChkTimer;
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			});

		Observable<ModuleResponse> obExecutionCondCheck = MotorModule.checkExecutionCondition(); 
		
		return Observable.concat(obExecutionCondCheck, obExecuteCmd);
		
	}
	
	public Observable<ModuleResponse> camera_setPower(ModuleRequest request) {
		
		boolean state =  (0!=((RBSetCameraReq)request).getState());
		
		// get current status
		return dispatcher.rxSend(new DeviceStatusRequest())
			.flatMap(cmd -> {  
				if (cmd instanceof DeviceStatusResponse) {
					// set new status , keep other field values
					WriteSystemControlRequest sysCtrl = new WriteSystemControlRequest(Bmb_Device);
					sysCtrl.setCameraPowerStatus(state);
					return dispatcher.rxSend(sysCtrl);
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			})
			.map(cmd -> {
				if (cmd instanceof WriteSystemControlResponse ) {
					return new RBSetCameraDone();
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			});		
	}
	
	public Observable<ModuleResponse> fluorShutter_setPosition(ModuleRequest request) {
		
		//=====================================================================
		// BMB protocol define: fluor_shutter state: (true:close, false: open)
		// We define fluor_shutter state: (0: close, 1: open)
		boolean state = (1!=((RBSetFluorShutterReq)request).getState());
		
		Observable<RBSetFlourShutterDone> obChkTimer = Observable.interval(10, TimeUnit.MILLISECONDS)
				.flatMap(i->{
					//logger.debug("obChkTimer:"+i);
					return dispatcher.rxSend(new DeviceStatusRequest());
				})
				.cast(DeviceStatusResponse.class)
				.filter(status->(status.getFluorescenceShutterLedSwitch()==state))
				.map(status->{ 
					//logger.debug("RBSetFlourShutterDone:{}",!status.getFluorescenceShutterLedSwitch());
					return new RBSetFlourShutterDone();
				})
				.take(1)
				.timeout(15, TimeUnit.SECONDS);
		
		// get current status
		Observable<ModuleResponse> obExecuteCmd =  dispatcher.rxSend(new DeviceStatusRequest())
			.flatMap(cmd -> {  
				if (cmd instanceof DeviceStatusResponse) {
					// set new status , keep other field values
					WriteSystemControlRequest sysCtrl = new WriteSystemControlRequest(Bmb_Device);
					sysCtrl.setFluorescenceShutterStatus(state); 
					return dispatcher.rxSend(sysCtrl);
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			})
			.flatMap(cmd -> {
				if (cmd instanceof WriteSystemControlResponse ) {
					return obChkTimer;
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			});

		Observable<ModuleResponse> obExecutionCondCheck = MotorModule.checkExecutionCondition(); 
		
		return Observable.concat(obExecutionCondCheck, obExecuteCmd).delay(60, TimeUnit.MILLISECONDS);  //waiting hardware operation
		
	}
	
	// #387: [CR20190104-8#3] DeXipher機台在讀取掃盤時，機台應顯示橘色燈號
	public Observable<ModuleResponse> systemled_setEnable(ModuleRequest request) {
		
		boolean state =  (0!=((RBSetSystemLedReq)request).getState());
				
		Observable<RBSetSystemLedDone> obChkTimer = Observable.interval(10, TimeUnit.MILLISECONDS)
				.flatMap(i->{
					//logger.debug("obChkTimer:"+i);
					return dispatcher.rxSend(new DeviceStatusRequest());
				})
				.cast(DeviceStatusResponse.class)
				.filter(status->(status.getMasterWorkingStatus()==state))
				.map(status->{ 
					logger.debug("MasterWorkingStatus:{}"+status.getMasterWorkingStatus());
					return new RBSetSystemLedDone();
				})
				.take(1)
				.timeout(15, TimeUnit.SECONDS);;
		
		
		// get current status
		Observable<ModuleResponse> obExecuteCmd = dispatcher.rxSend(new DeviceStatusRequest())
			.flatMap(cmd -> {  
				if (cmd instanceof DeviceStatusResponse) {
					// set new status , keep other field values
					WriteSystemControlRequest sysCtrl = new WriteSystemControlRequest(Bmb_Device);
					sysCtrl.setMasterSystemStatus(state);
					return dispatcher.rxSend(sysCtrl);
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			})
			.flatMap(cmd -> {
				if (cmd instanceof WriteSystemControlResponse ) {
					return obChkTimer;
				} else {
					throw new RBSystemException("unknown response("+cmd.toString()+")");				
				}
			});

		Observable<ModuleResponse> obExecutionCondCheck = MotorModule.checkExecutionCondition(); 
		
		return Observable.concat(obExecutionCondCheck, obExecuteCmd);
		
	}
}
