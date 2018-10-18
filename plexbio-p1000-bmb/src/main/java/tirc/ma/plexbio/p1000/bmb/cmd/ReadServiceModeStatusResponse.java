package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.ByteArrayConverter;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="0B" )
public class ReadServiceModeStatusResponse extends Command {

	private boolean ServiceMode_EnableFlag;
	private boolean FlashLed_EnableFlag;
	private boolean CameraPower_Flag;
	
	private void setServiceModeEnableFlag(int val) {
		if(val>0)
			ServiceMode_EnableFlag = true;
		else
			ServiceMode_EnableFlag = false;
	}
	public boolean getServiceModeEnableFlag() {
		return ServiceMode_EnableFlag;
	}
	
	private void setFlashLedEnableFlag(int val) {
		if(val>0)
			FlashLed_EnableFlag = true;
		else
			FlashLed_EnableFlag = false;
	}
	public boolean getFlashLedEnableFlag() {
		return FlashLed_EnableFlag;
	}
	
	private void setCameraPowerFlag(int val) {
		if(val>0)
			CameraPower_Flag = true;
		else
			CameraPower_Flag = false;
	}
	public boolean getCameraPowerFlag() {
		return CameraPower_Flag;
	}
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		ByteArrayConverter payload = new ByteArrayConverter( buf, offset, size );
		
		setServiceModeEnableFlag(payload.get1ByteUnsigned(0));
		setFlashLedEnableFlag(payload.get1ByteUnsigned(2));
		setCameraPowerFlag(payload.get1ByteUnsigned(3));
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "ServiceMode_EnableFlag=" + ServiceMode_EnableFlag );
		sb.append( " ,FlashLed_EnableFlag=" + FlashLed_EnableFlag );
		sb.append( " ,CameraPower_Flag=" + CameraPower_Flag );
		return sb.toString();
	}
}
