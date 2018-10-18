package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.singleSetFeatureValue" )
public class CameraSingleSetFeatureValue extends SetValueCommand{

	String feature;
	String value;
	
	public void setFeature(String feature) {
		this.feature = feature;
	}	
	
	public void setValue(String value) {
		this.value = value;
	}

	@Override
	public byte[] encode() {
		return (" " + this.need_return + " " + feature + " " + value).getBytes();
	}
	
	@Override
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + " errorCode: "+ this.errorCode;
		return dumpStr;
	}

	@Override
	public int getPriority() {
		return 0;
	}
	
	@Override
	public boolean allowPacketLoss() {
		return false;
	}

}
