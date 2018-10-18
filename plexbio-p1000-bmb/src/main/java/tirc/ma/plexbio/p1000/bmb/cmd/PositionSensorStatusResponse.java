package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.ByteArrayConverter;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="04")
public class PositionSensorStatusResponse extends Command{

	private boolean xPos_HomeSensor;
	private boolean xPos_EndSensor;
	private boolean yPos_HomeSensor;
	private boolean yPos_EndSensor;
	private boolean zPos_HomeSensor;
	private boolean zPos_EndSensor;
	private boolean sPos_HomeSensor;
	private boolean sPos_EndSensor;
	private boolean FlashLight_SensorSataus;
	private boolean Fluorescence_SensorStatus;
	private boolean Lid_Status;
	private boolean DCMotor_HomeSensor;
	private boolean DCMotor_EndSensor;
	
	// x position Home Sensor
	public void setxPosHomeSensor(int val) {
		if(val>0)
			xPos_HomeSensor = true;
		else
			xPos_HomeSensor = false;
	}
	public boolean getxPosHomeSensor() {
		return xPos_HomeSensor;
	}
	
	// x position End Sensor
	public void setxPosEndSensor(int val) {
		if(val>0)
			xPos_EndSensor = true;
		else
			xPos_EndSensor = false;
	}
	public boolean getxPosEndSensor() {
		return xPos_EndSensor;
	}
	
	// y position Home Sensor
	public void setyPosHomeSensor(int val) {
		if(val>0)
			yPos_HomeSensor = true;
		else
			yPos_HomeSensor = false;
	}
	public boolean getyPosHomeSensor() {
		return yPos_HomeSensor;
	}
		
	// y position End Sensor
	public void setyPosEndSensor(int val) {
		if(val>0)
			yPos_EndSensor = true;
		else
			yPos_EndSensor = false;
	}
	public boolean getyPosEndSensor() {
		return yPos_EndSensor;
	}
	
	// z position Home Sensor
	public void setzPosHomeSensor(int val) {
		if(val>0)
			zPos_HomeSensor = true;
		else
			zPos_HomeSensor = false;
	}
	public boolean getzPosHomeSensor() {
		return zPos_HomeSensor;
	}
			
	// z position End Sensor
	public void setzPosEndSensor(int val) {
		if(val>0)
			zPos_EndSensor = true;
		else
			zPos_EndSensor = false;
	}
	public boolean getzPosEndSensor() {
		return zPos_EndSensor;
	}
	
	// s position Home Sensor
	public void setsPosHomeSensor(int val) {
		if(val>0)
			sPos_HomeSensor = true;
		else
			sPos_HomeSensor = false;
	}
	public boolean getsPosHomeSensor() {
		return sPos_HomeSensor;
	}
				
	// s position End Sensor
	public void setsPosEndSensor(int val) {
		if(val>0)
			sPos_EndSensor = true;
		else
			sPos_EndSensor = false;
	}
	public boolean getsPosEndSensor() {
		return sPos_EndSensor;
	}
	
	// Flash Light Sensor Status
	public void setFlashLightSensorStatus(int val) {
		if(val>0)
			FlashLight_SensorSataus = true;
		else
			FlashLight_SensorSataus = false;
	} 
	public boolean getFlashLightSensorStatus() {
		return FlashLight_SensorSataus;
	}
	
	// Fluorescence Sensor Status
	public void setFluorescenceSensorStatus(int val) {
		if(val>0)
			Fluorescence_SensorStatus = true;
		else
			Fluorescence_SensorStatus = false;
	}
	public boolean getFluorescenceSensorStatus() {
		return Fluorescence_SensorStatus;
	}
	
	// Lid Status
	public void setLidStatus(int val) {
		if(val>0)
			Lid_Status = true;
		else
			Lid_Status = false;
	}
	public boolean getLidStatus() {
		return Lid_Status;
	}
	
	// x position Home Sensor
	public void setDCMotorHomeSensor(int val) {
		if(val>0)
			DCMotor_HomeSensor = true;
		else
			DCMotor_HomeSensor = false;
	}
	public boolean getDCMotorHomeSensor() {
		return DCMotor_HomeSensor;
	}
		
	// x position End Sensor
	public void setDCMotorEndSensor(int val) {
		if(val>0)
			DCMotor_EndSensor = true;
		else
			DCMotor_EndSensor = false;
	}
	public boolean getDCMotorEndSensor() {
		return DCMotor_EndSensor;
	}
	
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		ByteArrayConverter payload = new ByteArrayConverter( buf, offset, size );
		
		setxPosHomeSensor(payload.get1ByteUnsigned(0));
		setxPosEndSensor(payload.get1ByteUnsigned(1));
		setyPosHomeSensor(payload.get1ByteUnsigned(2));
		setyPosEndSensor(payload.get1ByteUnsigned(3));
		setzPosHomeSensor(payload.get1ByteUnsigned(4));
		setzPosEndSensor(payload.get1ByteUnsigned(5));
		setsPosHomeSensor(payload.get1ByteUnsigned(6));
		setsPosEndSensor(payload.get1ByteUnsigned(7));
		setFlashLightSensorStatus(payload.get1ByteUnsigned(8));
		setFluorescenceSensorStatus(payload.get1ByteUnsigned(9));
		setLidStatus(payload.get1ByteUnsigned(10));
		setDCMotorHomeSensor(payload.get1ByteUnsigned(11));
		setDCMotorEndSensor(payload.get1ByteUnsigned(12));
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		
		sb.append( "xPos_HomeSensor=" + xPos_HomeSensor );
		sb.append( " ,xPos_EndSensor=" + xPos_EndSensor );
		sb.append( " ,yPos_HomeSensor=" + yPos_HomeSensor );
		sb.append( " ,yPos_EndSensor=" + yPos_EndSensor );
		sb.append( " ,zPos_HomeSensor=" + zPos_HomeSensor );
		sb.append( " ,zPos_EndSensor=" + zPos_EndSensor );
		sb.append( " ,sPos_HomeSensor=" + sPos_HomeSensor );
		sb.append( " ,sPos_EndSensor=" + sPos_EndSensor );
		sb.append( " ,FlashLight_SensorSataus=" + FlashLight_SensorSataus );
		sb.append( " ,Fluorescence_SensorStatus=" + Fluorescence_SensorStatus );
		sb.append( " ,Lid_Status=" + Lid_Status );
		sb.append( " ,DCMotor_HomeSensor=" + DCMotor_HomeSensor );
		sb.append( " ,DCMotor_EndSensor=" + DCMotor_EndSensor );
		
		return sb.toString();
	}

}
