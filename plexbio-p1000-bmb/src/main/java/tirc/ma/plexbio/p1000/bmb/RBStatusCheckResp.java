package tirc.ma.plexbio.p1000.bmb;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

public class RBStatusCheckResp extends ReaderBMBResponse {

	private boolean FanCheck_Error;
	private boolean Shuttle_Error;
	private boolean Xaxi_Error;
	private boolean Yaxi_Error;
	private boolean Zaxi_Error;
	private boolean FlashLed_Error;
	private boolean FluoresenceLed_Error;
	private boolean Eeprom_Error;
	private boolean HeatSink_IsoError;
	private boolean FluoresenceLed_IsoError;
	private boolean FluoresenceLed_TemperatureError;
	private boolean LightGuide_Error;
	private boolean DCMotor_Error;
	
	
	public RBStatusCheckResp() {
	}
	
	public RBStatusCheckResp(boolean FanCheckErr, boolean ShuttleErr, 
			boolean XaxiErr, boolean YaxiErr, boolean ZaxiErr, boolean FlashLedErr,
			boolean FluLedErr, boolean EepromErr, boolean HeatSinkIsoErr, boolean FluLedIsoErr,
			boolean FluLedTempErr, boolean LightGuideErr, boolean DCMotorErr)
	{
		this.FanCheck_Error 					= FanCheckErr;
		this.Shuttle_Error						= ShuttleErr;
		this.Xaxi_Error							= XaxiErr;
		this.Yaxi_Error							= YaxiErr;
		this.Zaxi_Error							= ZaxiErr;
		this.FlashLed_Error						= FlashLedErr;
		this.FluoresenceLed_Error				= FluLedErr;
		this.Eeprom_Error						= EepromErr;
		this.HeatSink_IsoError					= HeatSinkIsoErr;
		this.FluoresenceLed_IsoError 			= FluLedIsoErr;
		this.FluoresenceLed_TemperatureError 	= FluLedTempErr;
		this.LightGuide_Error					= LightGuideErr;
		this.DCMotor_Error						= DCMotorErr;
	}
	
	public boolean getFanCheckError() {
		return FanCheck_Error;
	}
	
	public boolean getShuttleError() {
		return Shuttle_Error;
	}
	
	public boolean getXaxiError() {
		return Xaxi_Error;
	}
	
	public boolean getYaxiError() {
		return Yaxi_Error;
	}
	
	public boolean getZaxiError() {
		return Zaxi_Error;
	}
	
	public boolean getFlashLedError() {
		return FlashLed_Error;
	}
	
	public boolean getFluoresenceLedError() {
		return FluoresenceLed_Error;
	}
	
	public boolean getEepromError() {
		return Eeprom_Error;
	}
	
	public boolean getHeatSinkIsoError() {
		return HeatSink_IsoError;
	}
	
	public boolean getFluoresenceLedIsoError() {
		return FluoresenceLed_IsoError;
	}
	
	public boolean getFluoresenceLedTemperatureError() {
		return FluoresenceLed_TemperatureError;
	}
	
	public boolean getLightGuideError() {
		return LightGuide_Error;
	}
	
	public boolean getDCMotorError() {
		return DCMotor_Error;
	}
}
