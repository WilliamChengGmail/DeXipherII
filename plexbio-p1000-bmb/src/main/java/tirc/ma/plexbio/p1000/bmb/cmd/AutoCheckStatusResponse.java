package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.ByteArrayConverter;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="01" )
public class AutoCheckStatusResponse extends Command {

	private int     AutoCheckStatus_Error = 0;
	private boolean Fan_CheckError;
	private boolean Shuttle_Error;
	private boolean Xaxi_Error;
	private boolean Yaxi_Error;
	private boolean Zaxi_Error;
	private boolean FlashLed_Error;
	private boolean FluorescenceLed_Error;
	private boolean Eeprom_Error;
	private boolean HeatSink_IsolationError;
	private boolean FluorescenceLed_IsolationError;
	private boolean FluorescenceLed_TemperatureError;
	private boolean LightGuide_Error;
	private boolean DCMotor_Error;
	
	// AutoCheckStatus Error
	public void setAutoCheckStatusError(int value) {
		AutoCheckStatus_Error = value;
	} 
	public int getAutoCheckStatusError() {
		return AutoCheckStatus_Error;
	}
	
	// Fan Error
	public void setFanCheckError(int value) {
		if(value>0)
			this.Fan_CheckError = true;
		else
			this.Fan_CheckError = false;
	}
	public boolean getFanCheckError() {
		return Fan_CheckError;
	}
	
	// Shuttle Error
	public void setShuttleError(int value) {
		if(value>0)
			this.Shuttle_Error = true;
		else
			this.Shuttle_Error = false;
	}
	public boolean getShuttleError() {
		return Shuttle_Error;
	}
	
	// X-axi Error
	public void setXaxiError(int value) {
		if(value>0)
			this.Xaxi_Error = true;
		else
			this.Xaxi_Error = false;
	}	
	public boolean getXaxiError() {
		return Xaxi_Error;
	}
	
	// Y-axi Error
	public void setYaxiError(int value) {
		if(value>0)
			this.Yaxi_Error = true;
		else
			this.Yaxi_Error = false;
	}
	public boolean getYaxiError() {
		return Yaxi_Error;
	}
	
	// Z-axi Error
	public void setZaxiError(int value) {
		if(value>0)
			this.Zaxi_Error = true;
		else
			this.Zaxi_Error = false;
	}
	public boolean getZaxiError() {
		return Zaxi_Error;
	}
	
	// Flash Led Error
	public void setFlashLedError(int value) {
		if(value>0)
			this.FlashLed_Error = true;
		else
			this.FlashLed_Error = false;
	}
	public boolean getFlashLedError() {
		return FlashLed_Error;
	}
	
	// Fluorescence Led Error
	public void setFluorescenceLedError(int value) {
		if(value>0)
			this.FluorescenceLed_Error = true;
		else
			this.FluorescenceLed_Error = false;
	}
	public boolean getFluorescenceLedError() {
		return FluorescenceLed_Error;
	}
	
	// Eeprom Error
	public void setEepromError(int value) {
		if(value>0)
			this.Eeprom_Error = true;
		else
			this.Eeprom_Error = false;
	}
	public boolean getEepromError() {
		return Eeprom_Error;
	}
	
	// Heat Sink Isolation Error
	public void setHeatSinkIsolationError(int value) {
		if(value>0)
			this.HeatSink_IsolationError = true;
		else
			this.HeatSink_IsolationError = false;
	}
	public boolean getHeatSinkIsolationError() {
		return HeatSink_IsolationError;
	}
	
	// Fluorescence Led Isolation Error
	public void setFluorescenceLedIsolationError(int value) {
		if(value>0)
			this.FluorescenceLed_IsolationError = true;
		else
			this.FluorescenceLed_IsolationError = false;
	}
	public boolean getFluorescenceLedIsolationError() {
		return FluorescenceLed_IsolationError;
	}
	
	// Fluorescence Led Temperature Error
	public void setFluorescenceLedTemperatureError(int value) {
		if(value>0)
			this.FluorescenceLed_TemperatureError = true;
		else
			this.FluorescenceLed_TemperatureError = false;
	}
	public boolean getFluorescenceLedTemperatureError() {
		return FluorescenceLed_TemperatureError;
	}
	
	// Light Guide Error
	public void setLightGuideError(int value) {
		if(value>0)
			this.LightGuide_Error = true;
		else
			this.LightGuide_Error = false;
	}
	public boolean getLightGuideError() {
		return LightGuide_Error;
	}
	
	// DC Motor Error
	public void setDCMotorError(int value) {
		if(value>0)
			this.DCMotor_Error = true;
		else
			this.DCMotor_Error = false;
	}
	public boolean getDCMotorError() {
		return DCMotor_Error;
	}
	
	@Override
	public byte[] encode() {

		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		ByteArrayConverter payload = new ByteArrayConverter( buf, offset, size ) ;
		
		int temp = 0;
		for(int i=0;i<size;i++){
			if(payload.get1ByteUnsigned(i)>0)
				temp++;
		}
		setAutoCheckStatusError(temp);
		
		setFanCheckError(payload.get1ByteUnsigned(0));
		setShuttleError(payload.get1ByteUnsigned(1));
		setXaxiError(payload.get1ByteUnsigned(2));
		setYaxiError(payload.get1ByteUnsigned(3));
		setZaxiError(payload.get1ByteUnsigned(4));
		setFlashLedError(payload.get1ByteUnsigned(5));
		setFluorescenceLedError(payload.get1ByteUnsigned(6));
		setEepromError(payload.get1ByteUnsigned(7));
		setHeatSinkIsolationError(payload.get1ByteUnsigned(8));
		setFluorescenceLedIsolationError(payload.get1ByteUnsigned(9));
		setFluorescenceLedTemperatureError(payload.get1ByteUnsigned(10));
		setLightGuideError(payload.get1ByteUnsigned(11));
		setDCMotorError(payload.get1ByteUnsigned(12));
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "AutoCheckStatusError=" + AutoCheckStatus_Error );
		sb.append( ",FanCheckError=" + Fan_CheckError );
		sb.append( ",Shuttle_Error=" + Shuttle_Error );
		sb.append( ",Xaxi_Error=" + Xaxi_Error );
		sb.append( ",Yaxi_Error=" + Yaxi_Error );
		sb.append( ",Zaxi_Error=" + Zaxi_Error );
		sb.append( ",FlashLed_Error=" + FlashLed_Error );
		sb.append( ",FluorescenceLed_Error=" + FluorescenceLed_Error );
		sb.append( ",HeatSink_IsolationError=" + HeatSink_IsolationError );
		sb.append( ",FluorescenceLed_IsolationError=" + FluorescenceLed_IsolationError );
		sb.append( ",FluorescenceLed_TemperatureError=" + FluorescenceLed_TemperatureError );
		sb.append( ",LightGuide_Error=" + LightGuide_Error );
		sb.append( ",DCMotor_Error=" + DCMotor_Error );
		return sb.toString();
	}
}
