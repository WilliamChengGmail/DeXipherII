package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.ByteArrayConverter;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="02" )
public class DeviceStatusResponse extends Command {

	private boolean FluorescenceLed_Switch;
	private int		FluorescenceLed_Brightness;
	private boolean FluorescenceShutterLed_Switch;
	private boolean FlashLed_Switch;
	private boolean CameraPower_Switch;
	private boolean WhiteLed_Switch;
	private boolean RedLed_Switch;
	private boolean MasterWorkingStatus;
	private boolean SystemIniitialFinish;
	private int 	FluLed_LightSensor;
	private int		FlashLed_LightSensor;
	private boolean ThermalHigh_Warning;
	
	// Fluorescence Led Switch
	public void setFluorescenceLedSwitch(int val) {
		if(val>0)
			FluorescenceLed_Switch = true;
		else
			FluorescenceLed_Switch = false;
	}
	public boolean getFluorescenceLedSwitch() {
		return FluorescenceLed_Switch;
	}
	
	// Fluorescence Led Brightness
	public void setFluorescenceLedBrightness(int val) {
		FluorescenceLed_Brightness = val;
	}
	public int getFluorescenceLedBrightness() {
		return FluorescenceLed_Brightness;
	}
	
	// Fluorescence Shutter Led Switch
	public void setFluorescenceShutterLedSwitch(int val) {
		if(val>0)
			FluorescenceShutterLed_Switch = true;
		else
			FluorescenceShutterLed_Switch = false;
	}
	public boolean getFluorescenceShutterLedSwitch() {
		return FluorescenceShutterLed_Switch;
	}
	
	// Flash Led Switch
	public void setFlashLedSwitch(int val) {
		if(val>0)
			FlashLed_Switch = true;
		else
			FlashLed_Switch = false;
	}
	public boolean getFlashLedSwitch() {
		return FlashLed_Switch;
	}
	
	// Camera Power Switch
	public void setCameraPowerSwitch(int val) {
		if(val>0)
			CameraPower_Switch = true;
		else
			CameraPower_Switch = false;
	}
	public boolean getCameraPowerSwitch() {
		return CameraPower_Switch;
	}
	
	// White Led Switch
	public void setWhiteLedSwitch(int val) {
		if(val>0)
			WhiteLed_Switch = true;
		else
			WhiteLed_Switch = false;
	}
	public boolean getWhiteLedSwitch() {
		return WhiteLed_Switch;
	}
	
	// Red Led Switch
	public void setRedLedSwitch(int val) {
		if(val>0)
			RedLed_Switch = true;
		else
			RedLed_Switch = false;
	}
	public boolean getRedLedSwitch() {
		return RedLed_Switch;
	}
	
	// Master Working Status
	public void setMasterWorkingStatus(int val) {
		if(val>0)
			MasterWorkingStatus = true;
		else
			MasterWorkingStatus = false;
	}
	public boolean getMasterWorkingStatus() {
		return MasterWorkingStatus;
	}
	
	// System Initial Finish
	public void setSystemIniitialFinish(int val) {
		if(val>0)
			SystemIniitialFinish = true;
		else
			SystemIniitialFinish = false;
	}
	public boolean getSystemInitialFinish() {
		return SystemIniitialFinish;
	}
	
	// FluLed LightSensor
	public void setFluLedLightSensor(int val) {
		FluLed_LightSensor = val;
	}
	public int getFluLedLightSensor() {
		return FluLed_LightSensor;
	}
	
	// Flash Led LightSensor
	public void setFlashLedLightSensor(int val) {
		FlashLed_LightSensor = val;
	}
	public int getFlashLedLightSensor() {
		return FlashLed_LightSensor;
	}
	
	// Thermal High Warning
	public void setThermalHighWarning(int val) {
		if(val>0)
			ThermalHigh_Warning = true;
		else
			ThermalHigh_Warning = false;
	}
	public boolean getThermalHighWarning() {
		return ThermalHigh_Warning;
	}
	
	
	@Override
	public byte[] encode() {

		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		ByteArrayConverter payload = new ByteArrayConverter( buf, offset, size );
		
		setFluorescenceLedSwitch(payload.get1ByteUnsigned(0));
		setFluorescenceLedBrightness(payload.get1ByteUnsigned(1));
		setFluorescenceShutterLedSwitch(payload.get1ByteUnsigned(2));
		setFlashLedSwitch(payload.get1ByteUnsigned(3));
		setCameraPowerSwitch(payload.get1ByteUnsigned(4));
		setWhiteLedSwitch(payload.get1ByteUnsigned(5));
		setRedLedSwitch(payload.get1ByteUnsigned(6));
		setMasterWorkingStatus(payload.get1ByteUnsigned(7));
		setSystemIniitialFinish(payload.get1ByteUnsigned(8));
		setFluLedLightSensor(payload.get2ByteUnsigned(9));
		setFlashLedLightSensor(payload.get2ByteUnsigned(11));
		setThermalHighWarning(payload.get1ByteUnsigned(13));
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "FluorescenceLed_Switch=" + FluorescenceLed_Switch );
		sb.append( " ,FluorescenceLed_Brightness=" + FluorescenceLed_Brightness );
		sb.append( " ,FluorescenceShutterLed_Switch=" + FluorescenceShutterLed_Switch );
		sb.append( " ,FlashLed_Switch=" + FlashLed_Switch );
		sb.append( " ,CameraPower_Switch=" + CameraPower_Switch );
		sb.append( " ,WhiteLed_Switch=" + WhiteLed_Switch );
		sb.append( " ,RedLed_Switch=" + RedLed_Switch );
		sb.append( " ,MasterWorkingStatus=" + MasterWorkingStatus );
		sb.append( " ,SystemIniitialFinish=" + SystemIniitialFinish );
		sb.append( " ,FluLed_LightSensor=" + FluLed_LightSensor );
		sb.append( " ,FlashLed_LightSensor=" + FlashLed_LightSensor );
		sb.append( " ,ThermalHigh_Warning=" + ThermalHigh_Warning );
		return sb.toString();
	}
}
