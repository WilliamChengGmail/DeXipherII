package tirc.lib.zmq;

import java.util.Arrays;

import tirc.lib.comm.codec.ResponseCommand;
import tirc.lib.comm.codec.Command;

@ResponseCommand( cmdID = "CAMERA.getEdgeValue" )
public class CameraGetEdgeValueCmd extends Command{

	double data;
	
	public void setData(double data){
		this.data = data;
	}
	
	@Override
	public byte[] encode() {
		return String.format("%.0f", data).getBytes();
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		this.data = Double.parseDouble(data);
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + " data: "+ data;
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
