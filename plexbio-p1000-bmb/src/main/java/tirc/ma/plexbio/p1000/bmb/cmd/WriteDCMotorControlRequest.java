package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="19" )
public class WriteDCMotorControlRequest extends Command {

	private byte DCMotor_PWMCycle = 0;
	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	
	public WriteDCMotorControlRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null){
			Bmb_Device_DataStore = BMB_Device;
			
			// initial parameter
			DCMotor_PWMCycle = (byte) Bmb_Device_DataStore.getDCMotorPWM();
		}
	}
	
	public void setDCMotorPWM(int val) {
		if((val<=100) && (val>=0)){
			DCMotor_PWMCycle = (byte) val;
			Bmb_Device_DataStore.setDCMotorPWM(val);
		}
		else
			throw new RuntimeException("Input Value over range");
	}
	private byte getDCMotorPWM() {
		return DCMotor_PWMCycle;
	}
	
	@Override
	public byte[] encode() {
		byte[] Write_Buf = new byte[16];
		Write_Buf[0] = getDCMotorPWM();
		return Write_Buf;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
	}

	@Override
	public String attributeDump() {
		return null;
	}

}
