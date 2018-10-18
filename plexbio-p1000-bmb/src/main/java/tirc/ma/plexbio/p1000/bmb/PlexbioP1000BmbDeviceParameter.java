package tirc.ma.plexbio.p1000.bmb;

import org.springframework.stereotype.Component;

@Component
public class PlexbioP1000BmbDeviceParameter {

	// Parameter Define
	public static final double	Unit2StepPara			= 0.3125;
	
	// Public Value
	public final boolean Device_On 			 	= true;
	public final boolean Device_Off 			= false;
	public final boolean MasterSystem_Working 	= true;
	public final boolean MasterSystem_Idle	 	= false;
	public final int	 Lid_Open			 	= 1;
	public final int	 Lid_Close			 	= 0;
	public final boolean Motor_Moving		 	= true;
	public final boolean Motor_Idle			 	= false;
	public final int	 Motor_X				= 1;
	public final int 	 Motor_Y				= 2;
	public final int 	 Motor_Z				= 3;
	public final int 	 Motor_S				= 4;
	public final int 	 Motor_DC			 	= 5;
	
	// System Status
	private boolean SystemInitial_FinishFlag 	= false;
	private boolean ThermalHigh_WarningFlag 	= false;
	private boolean MasterSystem_Status 		= MasterSystem_Idle;
	private int		PCB_Version					= 0;
	private long	Operation_Hour				= 0;
	private byte[]	SerialNumber				= new byte[24];
	private byte[] 	CalibrationData				= new byte[36];
	private boolean ServiceMode_Enable			= false;
	
	// Device Status
	private boolean FluorescenceLed_Status 		= Device_Off;
	private boolean FluorescenceShuttler_Status = Device_Off;
	private int		FluorescenceLed_Brightness 	= 0;
	private int 	FluorescenceLed_Temperature = 0;
	private boolean FluLed_LightSensorStatus	= Device_Off;
	private int 	FluLed_LightSensor 			= 0;
	private boolean FlashLed_Enable				= false;
	private boolean FlashLed_Status 			= Device_Off;
	private boolean FlashLed_LightSensorStatus	= Device_Off;
	private int		FlashLed_LightSensor 		= 0;
	private boolean CameraPower_Enable			= false;
	private boolean CameraPower_Status 			= Device_Off;
	private boolean WhiteLed_Status 			= Device_Off;
	private boolean RedLed_Status 				= Device_Off;
	private int 	Lid_Status					= Lid_Close;
	private long	MotorLife_X					= 0;
	private long	MotorLife_Y					= 0;
	private long	MotorLife_Z					= 0;
	private long	MotorLife_S					= 0;
	private boolean MotorStatus_X				= Motor_Idle;
	private boolean MotorStatus_Y				= Motor_Idle;
	private boolean MotorStatus_Z				= Motor_Idle;
	private boolean MotorStatus_S				= Motor_Idle;
	private boolean MotorStatus_DC				= Motor_Idle;
	private boolean MotorMoveDir_X				= true;
	private boolean MotorMoveDir_Y				= true;
	private boolean MotorMoveDir_Z				= true;
	private boolean MotorMoveDir_DC				= true;
	private int		MotorMovedStep_X			= 0;
	private int 	MotorMovedStep_Y			= 0;
	private int		MotorMovedStep_Z			= 0;
	private int		MotorMaximumStep_X			= 0;
	private int		MotorMaximumStep_Y			= 0;
	private int		MotorMaximumStep_Z			= 0;
	private int		A1Position_X				= 0;
	private int		A1Position_Y				= 0;
	private int		A1Position_Z				= 0;
	private int		DCMotor_PWM					= 0;
	
	// Device Error
	private boolean FanCheckError 						= false;
	private boolean ShuttleError						= false;
	private boolean XaxiError							= false;
	private boolean YaxiError							= false;
	private boolean ZaxiError							= false;
	private boolean FlashLedError						= false;
	private boolean FluorescencseLedError 				= false;
	private boolean FluorescencseLedIsolationError 		= false;
	private boolean FluorescencseLedTemperatureError 	= false;
	private boolean EepromError							= false;
	private boolean HeatSinkIsolationError				= false;
	private boolean LightGuideError 					= false;
	private boolean DCMotorError						= false;
	
	// Sensor Status	
	private boolean XaxiHomeSensor_Status 		= false;
	private boolean YaxiHomeSensor_Status 		= false;
	private boolean ZaxiHomeSensor_Status 		= false;
	private boolean SaxiHomeSensor_Status 		= false;
	private boolean DCMotorHomeSensor_Status 	= false;
	private boolean XaxiEndSensor_Status  		= false;
	private boolean YaxiEndSensor_Status  		= false;
	private boolean ZaxiEndSensor_Status  		= false;
	private boolean SaxiEndSensor_Status  		= false;
	private boolean DCMotorEndSensor_Status  	= false;
	
	// Motor Location
	private int 	Xaxi_Location	= 0;
	private int		Yaxi_Location	= 0;
	private int		Zaxi_Location	= 0;
	
	public int[] getMotorLocation_fromHome() {
		int[] array = new int[3];
		
		array[0] = Xaxi_Location;
		array[1] = Yaxi_Location;
		array[2] = Zaxi_Location;
		
		return array;
	}
	
	public void setMotorLocation_fromHome(int X, int Y, int Z) {
		Xaxi_Location = X;
		Yaxi_Location = Y;
		Zaxi_Location = Z;
	}
	
	public int[] calculateMoveStep_fromHome(int X_Location, int Y_Location, int Z_Location) {
		int[] MoveStep = new int[3];
		int[] MoveLocation = new int[3];

		MoveLocation = checkMoveLocationOverRange(X_Location, Y_Location, Z_Location);
		
		MoveStep[0] = MoveLocation[0] - Xaxi_Location;
		MoveStep[1] = MoveLocation[1] - Yaxi_Location;
		MoveStep[2] = -(MoveLocation[2] - Zaxi_Location);
		
		// Check Don't Move Axi
		if(X_Location==Integer.MAX_VALUE)
			MoveStep[0] = 0;
		if(Y_Location==Integer.MAX_VALUE)
			MoveStep[1] = 0;
		if(Z_Location==Integer.MAX_VALUE)
			MoveStep[2] = 0;
		
		return MoveStep;
	}
	
	public int[] calculateMoveStep_fromA1Home(int X_A1Location, int Y_A1Location, int Z_A1Location) {
		int[] MoveStep = new int[3];
		int[] MoveLocation = new int[3];
		
		MoveLocation = checkMoveLocationOverRange(X_A1Location + A1Position_X, 
												  Y_A1Location + A1Position_Y, 
												  Z_A1Location + A1Position_Z);
		
		MoveStep[0] = MoveLocation[0] - Xaxi_Location;
		MoveStep[1] = MoveLocation[1] - Yaxi_Location;
		MoveStep[2] = -(MoveLocation[2] - Zaxi_Location);
		
		// Check Don't Move Axi
		if(X_A1Location==Integer.MAX_VALUE)
			MoveStep[0] = 0;
		if(Y_A1Location==Integer.MAX_VALUE)
			MoveStep[1] = 0;
		if(Z_A1Location==Integer.MAX_VALUE)
			MoveStep[2] = 0;
		
		return MoveStep;
	}
	
	public int[] checkMoveLocationOverRange(int X_Location, int Y_Location, int Z_Location) {
		int[] Move_Location = new int[3];
		
		if(MotorMaximumStep_X!=0) {
			if(X_Location>MotorMaximumStep_X)
				Move_Location[0] = MotorMaximumStep_X;
			else if(X_Location<0)
				Move_Location[0] = 0;
			else
				Move_Location[0] = X_Location;
		}
		else
			Move_Location[0] = X_Location;
		
		if(MotorMaximumStep_Y!=0) {
			if(Y_Location>MotorMaximumStep_Y)
				Move_Location[1] = MotorMaximumStep_Y;
			else if(Y_Location<0)
				Move_Location[1] = 0;
			else
				Move_Location[1] = Y_Location;
		}
		else
			Move_Location[1] = Y_Location;
		
		if(MotorMaximumStep_Z!=0) {
			if(Z_Location>MotorMaximumStep_Z)
				Move_Location[2] = MotorMaximumStep_Z;
			else if(Z_Location<0)
				Move_Location[2] = 0;
			else
				Move_Location[2] = Z_Location;
		}
		else
			Move_Location[2] = Z_Location;
		
		return Move_Location;
	}
	
	public int[] checkMoveStepOverRange(int X_Step, int Y_Step, int Z_Step) {
		
		int[] Pos = new int[3];
		int[] Move_Location = new int[3];
		int[] Move_Step = new int[3];
		
		Pos[0] = X_Step + Xaxi_Location;
		Pos[1] = Y_Step + Yaxi_Location;
		Pos[2] = Z_Step + Zaxi_Location;
		
		Move_Location = checkMoveLocationOverRange(Pos[0], Pos[1], Pos[2]);
		
		if(X_Step!=Integer.MAX_VALUE)
			Move_Step[0] = Move_Location[0] - Xaxi_Location;
		else
			Move_Step[0] = 0;
		
		if(Y_Step!=Integer.MAX_VALUE)
			Move_Step[1] = Move_Location[1] - Yaxi_Location;
		else
			Move_Step[1] = 0;
		
		if(Z_Step!=Integer.MAX_VALUE)
			Move_Step[2] = Move_Location[2] - Zaxi_Location;
		else
			Move_Step[2] = 0;
		
		return Move_Step;
	}
	
	// Get Function
	public boolean getSystemInitialFinish() {
		return SystemInitial_FinishFlag;
	}
	
	public boolean getThermalHighWarning() {
		return ThermalHigh_WarningFlag;
	}
	
	public boolean getMasterSystemStatus() {
		return MasterSystem_Status;
	}
	public void setMasterSystemStatus(boolean Status) {
		MasterSystem_Status = Status;
	}
	
	public int getPCBVersion() {
		return PCB_Version;
	}
	
	public long getOperationHour() {
		return Operation_Hour;
	}
	
	public byte[] getSerialNumber() {
		return SerialNumber;
	}
	
	public boolean getSerialModeEnable() {
		return ServiceMode_Enable;
	}
	public void setServiceModeEnable(boolean Status) {
		ServiceMode_Enable = Status;
	} 
	
	public boolean getFluorescenceLedStatus() {
		return FluorescenceLed_Status;
	}
	public void setFluorescenceLedStatus(boolean status) {
		FluorescenceLed_Status = status;
	}
	
	public boolean getFluorescenceShuttlerStatus() {
		return FluorescenceShuttler_Status;
	}
	public void setFluorescenceShuttlerStatus(boolean status) {
		FluorescenceShuttler_Status = status;
	}
	
	public int getFluorescenceLedBrightness() {
		return FluorescenceLed_Brightness;
	}
	public void setFluorescenceLedBrightness(int scale) {
		FluorescenceLed_Brightness = scale;
	}
	
 	public int getFluorescenceLedTemperature() {
		return FluorescenceLed_Temperature;
	}
	
	public boolean getFluorescenceLedLightSensorStatus() {
		return FluLed_LightSensorStatus;
	}
	
	public int getFluorescenceLedLightSensorValue() {
		return FluLed_LightSensor;
	}
	
	public boolean getFlashLedEnable() {
		return FlashLed_Enable;
	}
	public void setFlashLedEnable(boolean Status) {
		FlashLed_Enable = Status;
	}
	
	public boolean getFlashLedStatus() {
		return FlashLed_Status;
	}
	
	public boolean getFlashLedLightSensorStatus() {
		return FlashLed_LightSensorStatus;
	}
	
	public int getFlashLedLightSensorValue() {
		return FlashLed_LightSensor;
	}
	
	public boolean getCameraPowerEnable() {
		return CameraPower_Enable;
	}
	public void setCameraPowerEnable(boolean Status) {
		CameraPower_Enable = Status;
	} 
	
	public boolean getCameraPowerStatus() {
		return CameraPower_Status;
	}
	
	public boolean getWhiteLedStatus() {
		return WhiteLed_Status;
	}
	
	public boolean getRedLedStatus() {
		return RedLed_Status;
	}
	
	public int getLidStatus() {
		return Lid_Status;
	}
	
	public long getMotorLife(int Motor_Index) {
		switch(Motor_Index) {
			case Motor_X:
				return MotorLife_X;
			case Motor_Y:
				return MotorLife_Y;
			case Motor_Z:
				return MotorLife_Z;
			case Motor_S:
				return MotorLife_S;
			default:
				return -1;
		}
	}
	
	public boolean getMotorStatus(int Motor_Index) {
		switch(Motor_Index) {
			case Motor_X:
				return MotorStatus_X;
			case Motor_Y:
				return MotorStatus_Y;
			case Motor_Z:
				return MotorStatus_Z;
			case Motor_S:
				return MotorStatus_S;
			case Motor_DC:
				return MotorStatus_DC;
			default:
				return false;
		}
	}
	
	public int getMotorMovedStep(int Motor_Index) {
		switch(Motor_Index) {
			case Motor_X:
				return MotorMovedStep_X;
			case Motor_Y:
				return MotorMovedStep_Y;
			case Motor_Z:
				return MotorMovedStep_Z;
			default:
				return 0;
		}
	}
	
	public int getMotorMaximumStep(int Motor_Index) {
		switch(Motor_Index) {
			case Motor_X:
				return MotorMaximumStep_X;
			case Motor_Y:
				return MotorMaximumStep_Y;
			case Motor_Z:
				return MotorMaximumStep_Z;
			default:
				return 0;
		}
	}
	
	public int getA1Position(int Motor_Index) {
		switch(Motor_Index) {
			case Motor_X:
				return A1Position_X;
			case Motor_Y:
				return A1Position_Y;
			case Motor_Z:
				return A1Position_Z;
			default:
				return 0;
		}
	}
	
	public boolean getFanCheckError() {
		return FanCheckError;
	}
	
	public boolean getShuttleError() {
		return ShuttleError;
	}
	
	public boolean getXaxiError() {
		return XaxiError;
	}
	
	public boolean getYaxiError() {
		return YaxiError;
	}
	
	public boolean getZaxiError() {
		return ZaxiError;
	}
	
	public boolean getFlashLedError() {
		return FlashLedError;
	}
	
	public boolean getFluorescencseLedError() {
		return FluorescencseLedError;
	}
	
	public boolean getFluorescencseLedIsolationError() {
		return FluorescencseLedIsolationError;
	}
	
	public boolean getFluorescencseLedTemperatureError() {
		return FluorescencseLedTemperatureError;
	}
	
	public boolean getEepromError() {
		return EepromError;
	}
	
	public boolean getHeatSinkIsolationError() {
		return HeatSinkIsolationError;
	}
	
	public boolean getLightGuideError() {
		return LightGuideError;
	}
	
	public boolean getDCMotorErrorr() {
		return DCMotorError;
	}
	
	public boolean getMotorHomeSensorStatus(int Motor_Index) {
		switch(Motor_Index) {
			case Motor_X:
				return XaxiHomeSensor_Status;
			case Motor_Y:
				return YaxiHomeSensor_Status;
			case Motor_Z:
				return ZaxiHomeSensor_Status;
			case Motor_S:
				return SaxiHomeSensor_Status;
			case Motor_DC:
				return DCMotorHomeSensor_Status;
			default:
				return false;
		}
	}
	
	public boolean getMotorEndSensorStatus(int Motor_Index) {
		switch(Motor_Index) {
			case Motor_X:
				return XaxiEndSensor_Status;
			case Motor_Y:
				return YaxiEndSensor_Status;
			case Motor_Z:
				return ZaxiEndSensor_Status;
			case Motor_S:
				return SaxiEndSensor_Status;
			case Motor_DC:
				return DCMotorEndSensor_Status;
			default:
				return false;
		}
	}
	
	public int getDCMotorPWM() {
		return DCMotor_PWM;
	}
	public void setDCMotorPWM(int value) {
		DCMotor_PWM = value;
	}
	
	// Set Variable from Response
	public void setAutoCheckStatusInfo(boolean FanCheckErr,
									   boolean ShuttleErr,
									   boolean XaxiErr,
									   boolean YaxiErr,
									   boolean ZaxiErr,
									   boolean FlashLedErr,
									   boolean FluorescencseLedErr,
									   boolean EepromErr,
									   boolean HeatSinkIsoErr,
									   boolean FluLedIsoErr,
									   boolean FluLedTempErr,
									   boolean LightGuideErr,
									   boolean DCMotorErr)
	{
		FanCheckError = FanCheckErr;
		ShuttleError = ShuttleErr;
		XaxiError = XaxiErr;
		YaxiError = YaxiErr;
		ZaxiError = ZaxiErr;
		FlashLedError = FlashLedErr;
		FluorescencseLedError = FluorescencseLedErr;
		FluorescencseLedIsolationError = FluLedIsoErr;
		FluorescencseLedTemperatureError = FluLedTempErr;
		EepromError = EepromErr;
		HeatSinkIsolationError = HeatSinkIsoErr;
		LightGuideError = LightGuideErr;
		DCMotorError = DCMotorErr;
	}
	
	//
	public void setDeviceStatusInfo(boolean FluLedStatus,
								    int FluLedBrightness,
								    boolean FluLedShutterStatus,
								    boolean FlashLedStatus,
								    boolean CameraPowerStatus,
								    boolean WhiteLedStatus,
								    boolean RedLedStatus,
								    boolean MasterSystemStatus,
								    boolean SystemInitFinish,
								    int FluLedSensorValue,
								    int FlashLedSensorValue,
								    boolean ThermalWarning)
	{
		FluorescenceLed_Status = FluLedStatus;
		FluorescenceLed_Brightness = FluLedBrightness;
		FluorescenceShuttler_Status = FluLedShutterStatus;
		FlashLed_Status = FlashLedStatus;
		CameraPower_Status = CameraPowerStatus;
		WhiteLed_Status = WhiteLedStatus;
		RedLed_Status = RedLedStatus;
		MasterSystem_Status = MasterSystemStatus;
		SystemInitial_FinishFlag = SystemInitFinish;
		FluLed_LightSensor = FluLedSensorValue;
		FlashLed_LightSensor = FlashLedSensorValue;
		ThermalHigh_WarningFlag = ThermalWarning;
	}
	
	//
	public void setSystemStatus(int PCBVersion,
								int FluLedTemperature,
								long OperationHour) 
	{
		PCB_Version = PCBVersion;
		FluorescenceLed_Temperature = FluLedTemperature;
		Operation_Hour = OperationHour;
	}
	
	//
	public void setSensorStatus(boolean X_HomeSensor, boolean X_EndSensor,
								boolean Y_HomeSensor, boolean Y_EndSensor,
								boolean Z_HomeSensor, boolean Z_EndSensor,
								boolean S_HomeSensor, boolean S_EndSensor,
								boolean FlashLedLightSensorStatus,
								boolean FluLedLightSensorStatus,
								boolean DCMotorHomeSensor, boolean DCMotorEndSensor)
	{
		XaxiHomeSensor_Status = X_HomeSensor;
		XaxiEndSensor_Status = X_EndSensor;
		YaxiHomeSensor_Status = Y_HomeSensor;
		YaxiEndSensor_Status = Y_EndSensor;
		ZaxiHomeSensor_Status = Z_HomeSensor;
		ZaxiEndSensor_Status = Z_EndSensor;
		SaxiHomeSensor_Status = S_HomeSensor;
		SaxiEndSensor_Status = S_EndSensor;
		DCMotorHomeSensor_Status = DCMotorHomeSensor;
		DCMotorEndSensor_Status = DCMotorEndSensor;
		FluLed_LightSensorStatus = FluLedLightSensorStatus;
		FlashLed_LightSensorStatus = FlashLedLightSensorStatus;
	}
	
	//
	public void setSerialNumberLowByte(byte[] SN_LByte) {
		if(SN_LByte.length>=15) {
			for(int i=0;i<15;i++)
				SerialNumber[i] = SN_LByte[i];
		}
	}
	
	//
	public void setSerialNumberHighByte(byte[] SN_HByte) {
		if(SN_HByte.length>=9) {
			for(int i=15;i<24;i++)
				SerialNumber[i] = SN_HByte[i-15];
		}
	}
	
	//
	public void setXMotorLife(long MotorLife) {
		MotorLife_X = MotorLife;
	}
	public void setYMotorLife(long MotorLife) {
		MotorLife_Y = MotorLife;
	}
	public void setZMotorLife(long MotorLife) {
		MotorLife_Z = MotorLife;
	}
	public void setSMotorLife(long MotorLife) {
		MotorLife_S = MotorLife;
	}
	
	//
	public void setMotorStatus(boolean X_Status, boolean Y_Status, boolean Z_Status, boolean S_Status, boolean DC_Status) {
		MotorStatus_X = X_Status;
		MotorStatus_Y = Y_Status;
		MotorStatus_Z = Z_Status;
		MotorStatus_S = S_Status;
		MotorStatus_DC = DC_Status;
	}
	
	//
	public void setServiceMode(boolean ServiceModeEnable,
							   boolean FlashLedEnable,
							   boolean CameraPowerEnable)
	{
		ServiceMode_Enable = ServiceModeEnable;
		FlashLed_Enable = FlashLedEnable;
		CameraPower_Enable = CameraPowerEnable;
	}
	
	//
	public boolean getMotorMoveDir(int Motor_Idx) {
		switch(Motor_Idx) {
		case Motor_X:
			return MotorMoveDir_X;
			
		case Motor_Y:
			return MotorMoveDir_Y;
			
		case Motor_Z:
			return MotorMoveDir_Z;
			
		case Motor_DC:
			return MotorMoveDir_DC;
		default:
			return true;
		}
	}
	public void setMotorMoveDir(int Motor_Idx, boolean Dir) {
		switch(Motor_Idx) {
			case Motor_X:
				MotorMoveDir_X	= Dir;
				break;
				
			case Motor_Y:
				MotorMoveDir_Y	= Dir;
				break;
				
			case Motor_Z:
				MotorMoveDir_Z	= Dir;
				break;
				
			case Motor_DC:
				MotorMoveDir_DC	= Dir;
				break;
		}
	} 
	
	//
	public void setMotorMovedStep(int X_Moved, int Y_Moved, int Z_Moved) {
		
		// Record the Moved Step
		MotorMovedStep_X = X_Moved;
		MotorMovedStep_Y = Y_Moved;
		MotorMovedStep_Z = Z_Moved;
		
		// Calculate the Current Location
		if(MotorMoveDir_X) {
			Xaxi_Location += MotorMovedStep_X;
		}
		else {
			Xaxi_Location -= MotorMovedStep_X;
		}
		
		if(MotorMoveDir_Y) {
			Yaxi_Location += MotorMovedStep_Y;
		}
		else {
			Yaxi_Location -= MotorMovedStep_Y;
		}
		
		if(MotorMoveDir_Z) {
			Zaxi_Location -= MotorMovedStep_Z;
		}
		else {
			Zaxi_Location += MotorMovedStep_Z;
		}
	}
	
	// 
	public void setMotorMaximumStep(int x_max, int y_max, int z_max) {
		MotorMaximumStep_X = x_max;
		MotorMaximumStep_Y = y_max;
		MotorMaximumStep_Z = z_max;
	}
	
	//
	public void setA1Position(int x_pos, int y_pos, int z_pos) {
		A1Position_X = x_pos;
		A1Position_Y = y_pos;
		A1Position_Z = z_pos;
	}
	
	// Calibration Data
	public byte[] getCalibrationData() {
		return CalibrationData;
	}
	
	public void setLowByteCalibrationData(byte[] Data) {
		if(Data.length >=15) {
			for(int i=0;i<15;i++) {
				CalibrationData[i] = Data[i];
			}
		}
	}
	
	public void setMedByteCalibrationData(byte[] Data) {
		if(Data.length >=15) {
			for(int i=0;i<15;i++) {
				CalibrationData[15+i] = Data[i];
			}
		}
	}
	
	public void setHighByteCalibrationData(byte[] Data) {
		if(Data.length >=6) {
			for(int i=0;i<6;i++) {
				CalibrationData[30+i] = Data[i];
			}
		}
	}
}
