package tirc.ma.plexbio.p1000.bmb;

import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import io.reactivex.ObservableEmitter;
import io.reactivex.Scheduler;
import io.reactivex.disposables.Disposable;
import io.reactivex.schedulers.Schedulers;
import io.reactivex.subjects.PublishSubject;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.codec.ICmdCodec;
import tirc.lib.comm.codec.IDataLink;
import tirc.lib.comm.codec.IDispatcher;
import tirc.lib.comm.codec.IPhysical;
import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.datalink.ByPassDataLink;
import tirc.ma.modules.reader.bmb.intf.RBSystemException;
import tirc.ma.modules.reader.bmb.intf.RBSystemException.RBErrorType;
import tirc.ma.plexbio.p1000.bmb.P1000Dispatcher.HID_STATE;
import tirc.ma.plexbio.p1000.bmb.cmd.AutoCheckStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.DeviceStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.PositionSensorStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadHighByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadHighByteSerialNumberResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadLowByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadLowByteSerialNumberResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMedByteCalibrationDataResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorA1PositionResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorMaximumStepResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorMovedStepResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadMotorStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadSMotorLifeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadServiceModeStatusResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadXMotorLifeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadYMotorLifeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.ReadZMotorLifeResponse;
import tirc.ma.plexbio.p1000.bmb.cmd.SystemStatusResponse;

@Component
public class P1000Dispatcher implements IDispatcher {

	private final static Logger logger = LoggerFactory.getLogger(P1000Dispatcher.class);
	
	private Command recvCmd = null;
	
	private static int RETRY_CMD_NUM = 1; 
	
	public enum HID_STATE {
		NOT_CONNECTED,
		ALREADY_CONNECTED
	}
	
	@Resource
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	private ICmdCodec cmdCodec = new P1000CmdCodec() ;
	protected IDataLink dataLink = new ByPassDataLink();
	protected IPhysical physical = new P1000HidPhysical();
	
	private HID_STATE hidState = HID_STATE.NOT_CONNECTED;
	
	public HID_STATE getHidState() {
		return hidState;
	}

	public void setHidState(HID_STATE state) {
		this.hidState = state;
	}

	public P1000Dispatcher() {
		this.physical.setDataLink(this.dataLink);
		this.dataLink.setPhysical(this.physical);
		this.dataLink.setCmdCodec(this.cmdCodec);
		this.cmdCodec.setDataLink(this.dataLink);
		this.cmdCodec.setCmdReceiver(this);
	}

	public void onReceive(Command command){
		logger.trace("onReceive({})", command.toString() );
		
		// set Data to Bmb_Device
		if(Bmb_Device_DataStore!=null){
			if(command instanceof AutoCheckStatusResponse) {
				AutoCheckStatusResponse cmd_object = (AutoCheckStatusResponse) command;
				Bmb_Device_DataStore.setAutoCheckStatusInfo(cmd_object.getFanCheckError(),
							cmd_object.getShuttleError(),
							cmd_object.getXaxiError(),
							cmd_object.getYaxiError(),
							cmd_object.getZaxiError(),
							cmd_object.getFlashLedError(),
							cmd_object.getFluorescenceLedError(),
							cmd_object.getEepromError(),
							cmd_object.getHeatSinkIsolationError(),
							cmd_object.getFluorescenceLedIsolationError(),
							cmd_object.getFluorescenceLedTemperatureError(),
							cmd_object.getLightGuideError(),
							cmd_object.getDCMotorError());
			}
			else if(command instanceof DeviceStatusResponse) {
				DeviceStatusResponse cmd_object = (DeviceStatusResponse) command;
				Bmb_Device_DataStore.setDeviceStatusInfo(cmd_object.getFluorescenceLedSwitch(),
							cmd_object.getFluorescenceLedBrightness(),
							cmd_object.getFluorescenceShutterLedSwitch(),
							cmd_object.getFlashLedSwitch(),
							cmd_object.getCameraPowerSwitch(),
							cmd_object.getWhiteLedSwitch(),
							cmd_object.getRedLedSwitch(),
							cmd_object.getMasterWorkingStatus(),
							cmd_object.getSystemInitialFinish(),
							cmd_object.getFluLedLightSensor(),
							cmd_object.getFlashLedLightSensor(),
							cmd_object.getThermalHighWarning());
			}
			else if(command instanceof SystemStatusResponse) {
				SystemStatusResponse cmd_object = (SystemStatusResponse) command;
				Bmb_Device_DataStore.setSystemStatus(cmd_object.getPcbVersion(), 
							cmd_object.getFluorescenceLedTemperature(), 
							cmd_object.getOperationHour());
			}
			else if(command instanceof PositionSensorStatusResponse) {
				PositionSensorStatusResponse cmd_object = (PositionSensorStatusResponse) command;
				Bmb_Device_DataStore.setSensorStatus(cmd_object.getxPosHomeSensor(), 
							cmd_object.getxPosEndSensor(), 
							cmd_object.getyPosHomeSensor(), 
							cmd_object.getyPosEndSensor(), 
							cmd_object.getzPosHomeSensor(), 
							cmd_object.getzPosEndSensor(), 
							cmd_object.getsPosHomeSensor(), 
							cmd_object.getsPosEndSensor(), 
							cmd_object.getFlashLightSensorStatus(), 
							cmd_object.getFluorescenceSensorStatus(), 
							cmd_object.getDCMotorHomeSensor(), 
							cmd_object.getDCMotorEndSensor());
			}
			else if(command instanceof ReadLowByteSerialNumberResponse) {
				ReadLowByteSerialNumberResponse cmd_object = (ReadLowByteSerialNumberResponse) command;
				Bmb_Device_DataStore.setSerialNumberLowByte(cmd_object.getSerialNumberLowByte());
			}
			else if(command instanceof ReadXMotorLifeResponse) {
				ReadXMotorLifeResponse cmd_object = (ReadXMotorLifeResponse) command;
				Bmb_Device_DataStore.setXMotorLife(cmd_object.getMotorMoveDistance_X());
			}
			else if(command instanceof ReadYMotorLifeResponse) {
				ReadYMotorLifeResponse cmd_object = (ReadYMotorLifeResponse) command;
				Bmb_Device_DataStore.setYMotorLife(cmd_object.getMotorMoveDistance_Y());
			}
			else if(command instanceof ReadZMotorLifeResponse) {
				ReadZMotorLifeResponse cmd_object = (ReadZMotorLifeResponse) command;
				Bmb_Device_DataStore.setZMotorLife(cmd_object.getMotorMoveDistance_Z());
			}
			else if(command instanceof ReadSMotorLifeResponse) {
				ReadSMotorLifeResponse cmd_object = (ReadSMotorLifeResponse) command;
				Bmb_Device_DataStore.setSMotorLife(cmd_object.getMotorMoveDistance_S());
			}
			else if(command instanceof ReadMotorStatusResponse) {
				ReadMotorStatusResponse cmd_object = (ReadMotorStatusResponse) command;
				Bmb_Device_DataStore.setMotorStatus(cmd_object.getMotorStatusX(), 
							cmd_object.getMotorStatusY(), 
							cmd_object.getMotorStatusZ(), 
							cmd_object.getMotorStatusS(), 
							cmd_object.getMotorStatusDC());
			}
			else if(command instanceof ReadServiceModeStatusResponse) {
				ReadServiceModeStatusResponse cmd_object = (ReadServiceModeStatusResponse) command;
				Bmb_Device_DataStore.setServiceMode(cmd_object.getServiceModeEnableFlag(), 
							cmd_object.getFlashLedEnableFlag(), 
							cmd_object.getCameraPowerFlag());
			}
			/********************************************* 
			 * Accumulating step here will cause the incorrect location calculation when invoking ReadMotorMovedStepReq.
			 * So we calculate the location when motor moving done.
			 * 
			else if(command instanceof ReadMotorMovedStepResponse) {
				ReadMotorMovedStepResponse cmd_object = (ReadMotorMovedStepResponse) command;
				Bmb_Device_DataStore.setMotorMovedStep(cmd_object.getMotorMovedStepX(), 
							cmd_object.getMotorMovedStepY(), 
							cmd_object.getMotorMovedStepZ());
			}
			**********************************************/
			else if(command instanceof ReadMotorMaximumStepResponse) {
				ReadMotorMaximumStepResponse cmd_object = (ReadMotorMaximumStepResponse) command;
				Bmb_Device_DataStore.setMotorMaximumStep(cmd_object.getMotorMaximumStepX(), 
							cmd_object.getMotorMaximumStepY(), 
							cmd_object.getMotorMaximumStepZ());
			}
			else if(command instanceof ReadMotorA1PositionResponse) {
				ReadMotorA1PositionResponse cmd_object = (ReadMotorA1PositionResponse) command;
				Bmb_Device_DataStore.setA1Position(cmd_object.getMotorA1PositionX(), 
							cmd_object.getMotorA1PositionY(), 
							cmd_object.getMotorA1PositionZ());
			}
			else if(command instanceof ReadHighByteSerialNumberResponse) {
				ReadHighByteSerialNumberResponse cmd_object = (ReadHighByteSerialNumberResponse) command;
				Bmb_Device_DataStore.setSerialNumberHighByte(cmd_object.getSerialNumberHighByte());
			}
			else if(command instanceof ReadLowByteCalibrationDataResponse) {
				ReadLowByteCalibrationDataResponse cmd_object = (ReadLowByteCalibrationDataResponse) command;
				Bmb_Device_DataStore.setLowByteCalibrationData(cmd_object.getCalibrationData());
			}
			else if(command instanceof ReadMedByteCalibrationDataResponse) {
				ReadMedByteCalibrationDataResponse cmd_object = (ReadMedByteCalibrationDataResponse) command;
				Bmb_Device_DataStore.setLowByteCalibrationData(cmd_object.getCalibrationData());
			}
			else if(command instanceof ReadHighByteCalibrationDataResponse) {
				ReadHighByteCalibrationDataResponse cmd_object = (ReadHighByteCalibrationDataResponse) command;
				Bmb_Device_DataStore.setLowByteCalibrationData(cmd_object.getCalibrationData());
			}
		}
		
		recvCmd = command;
	}

	public void onEvent(Event evt){
	}

	public synchronized int send(Command cmd) {
		return cmdCodec.write(cmd) ;
	}
	
	public int open() {
		return dataLink.open() ;
	}

	public int close() {
		return dataLink.close() ;
	}
			
	private int writeCommand(Command cmd) {
		recvCmd = null; // clear the last result
		int ret = cmdCodec.write(cmd);
		if (0==ret) {
			if (null==recvCmd) {
				return -20;
			}
			if (0!=recvCmd.getCmdID().compareTo(cmd.getCmdID())) {			
				logger.warn("CmdId not match({},{})", cmd.getCmdID(), recvCmd.getCmdID());
				ret = -19;
			}
		}
		return ret;
	}
	
	private synchronized Command sendAndRetry(Command cmd) throws RBSystemException {
		int openRet = -1;
		int writeRet = -1; 
		String cmdName = cmd.getClass().getSimpleName();
		
		//===================================================
		// HID_STATE.NOT_CONNECTED, emit an exception
		//===================================================
		if (HID_STATE.NOT_CONNECTED==this.hidState) {
			if (0==open()) {
				setHidState(HID_STATE.ALREADY_CONNECTED);
			} else {		
				throw new RBSystemException(RBErrorType.DEVICE_NOT_CONNECTED, "hid not open, ignore this command("+cmd.getClass().getSimpleName()+")");
			}
		} 
		
		//===================================================
		// HID_STATE.ALREADY_CONNECTED
		//===================================================
		writeRet = writeCommand(cmd);
		if (0!=writeRet) {  //write failed, try to fix
			logger.warn("send command error({},{})", writeRet, cmdName);
			for (int i=0; i<RETRY_CMD_NUM; i++) {			
				
				logger.warn("resend command({})...#{}", cmdName, i);
				writeRet = writeCommand(cmd);
				
				if (0==writeRet) {
					logger.info("resend command success({})", cmdName);
					break;
				}
				
				logger.warn("resend command error({}, {})", writeRet, cmdName);
				try {
					dataLink.close();
					TimeUnit.MILLISECONDS.sleep(10);
					openRet = dataLink.open();
					TimeUnit.MILLISECONDS.sleep(10);
				} catch (Exception ex) {
					ex.printStackTrace();
				}		
				
				// retry the last time
				if (((i+1)==RETRY_CMD_NUM) && (0==openRet)) {
					writeRet = writeCommand(cmd);
				}				
			}
		}
				
		if (0!=writeRet)  { 
			throw new RBSystemException(RBErrorType.EXECUTE_CMD_FAILED, "failed to execute cmd("+cmd.getClass().getSimpleName()+")("+writeRet+").");
		}		
		if (null==recvCmd) {
			throw new RBSystemException(RBErrorType.EXECUTE_CMD_FAILED, "failed to execute cmd("+cmd.getClass().getSimpleName()+"),not received any response command.");
		}				
		return recvCmd;
	}
	
	public Observable<Command> rxSend(Command cmd) {
		return Observable.fromCallable(()->sendAndRetry(cmd));
	}

}


