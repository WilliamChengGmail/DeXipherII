package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.RequestCommand;
import tirc.ma.plexbio.p1000.bmb.PlexbioP1000BmbDeviceParameter;

@RequestCommand( cmdID="12" )
public class WriteSystemControlRequest extends Command {

	private PlexbioP1000BmbDeviceParameter Bmb_Device_DataStore;
	private int Fluorescence_Status = 0;
	private int	Fluorescence_Brightness = 0;
	private int Fluorescence_ShutterStatus = 0;
	private int FlashLED_Status = 0;
	private int CameraPower_Status = 0;
	private int MasterSystem_Status = 0;
	
	public WriteSystemControlRequest(PlexbioP1000BmbDeviceParameter BMB_Device) {
		if(BMB_Device!=null) {
			
			//
			Bmb_Device_DataStore = BMB_Device;
		
			// Set the Parameter Initial
			if(Bmb_Device_DataStore.getFluorescenceLedStatus())
				Fluorescence_Status = 1;
			else
				Fluorescence_Status = 0;
			
			if(Bmb_Device_DataStore.getFluorescenceShuttlerStatus())
				Fluorescence_ShutterStatus = 1;
			else
				Fluorescence_ShutterStatus = 0;
			
			if(Bmb_Device_DataStore.getFlashLedStatus())
				FlashLED_Status = 1;
			else
				FlashLED_Status = 0;
			
			if(Bmb_Device_DataStore.getCameraPowerStatus())
				CameraPower_Status = 1;
			else
				CameraPower_Status = 0;
			
			if(Bmb_Device_DataStore.getMasterSystemStatus())
				MasterSystem_Status = 1;
			else
				MasterSystem_Status = 0;
			
			Fluorescence_Brightness = Bmb_Device_DataStore.getFluorescenceLedBrightness();
		}
	}
	
	public void setFluorescenceStatus(boolean Status) {
		Bmb_Device_DataStore.setFluorescenceLedStatus(Status);
		if(Status)
			Fluorescence_Status = 1;
		else
			Fluorescence_Status = 0;
	}
	private int getFluorescenceStatus() {
		return Fluorescence_Status;
	}
	
	public void setFluorescenceBrightness(int val) {
		if((val<=100) && (val>=0)){
			Bmb_Device_DataStore.setFluorescenceLedBrightness(val);
			Fluorescence_Brightness = val;
		}
		else{
			Fluorescence_Brightness = 0;
			throw new RuntimeException("the input value out to range (<=100)");
		}
	}
	private int getFluorescenceBrightness() {
		return Fluorescence_Brightness;
	}
	
	public void setFluorescenceShutterStatus(boolean Status) {
		Bmb_Device_DataStore.setFluorescenceLedStatus(Status);
		if(Status)
			Fluorescence_ShutterStatus = 1;
		else
			Fluorescence_ShutterStatus = 0;
	}
	private int getFluorescenceShutterStatus() {
		return Fluorescence_ShutterStatus;
	}
	
	public void setFlashLEDStatus(boolean Status) {
		Bmb_Device_DataStore.setFlashLedEnable(Status);
		if(Status)
			FlashLED_Status = 1;
		else
			FlashLED_Status = 0;
	}
	private int getFlashLEDStatus() {
		return FlashLED_Status;
	}
	
	public void setCameraPowerStatus(boolean Status) {
		Bmb_Device_DataStore.setCameraPowerEnable(Status);
		if(Status)
			CameraPower_Status = 1;
		else
			CameraPower_Status = 0;
	}
	private int getCameraPowerStatus() {
		return CameraPower_Status;
	}
	
	public void setMasterSystemStatus(boolean Status) {
		Bmb_Device_DataStore.setMasterSystemStatus(Status);
		if(Status)
			MasterSystem_Status = 1;
		else
			MasterSystem_Status = 0;
	}
	private int getMasterSystemStatus() {
		return MasterSystem_Status;
	}
	
	
	@Override
	public byte[] encode() {
		byte[] DataWrite = new byte[16];
		DataWrite[0] = (byte) getFluorescenceStatus();
		DataWrite[1] = (byte) getFluorescenceBrightness();
		DataWrite[2] = (byte) getFluorescenceShutterStatus();
		DataWrite[3] = (byte) getFlashLEDStatus();
		DataWrite[4] = (byte) getCameraPowerStatus();
		DataWrite[5] = (byte) getMasterSystemStatus();
		
		return DataWrite;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
	}

	@Override
	public String attributeDump() {
		return null;
	}

}
