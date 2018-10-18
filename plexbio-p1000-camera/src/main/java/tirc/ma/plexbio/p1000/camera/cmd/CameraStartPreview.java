package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.startPreview" )
public class CameraStartPreview extends SetValueCommand{
	
	int i_need_preview = 1;
	int i_need_stream = 1;
	
	public void setNeedPreview(boolean need_preview){
		if(need_preview)
			i_need_preview = 1;
		else
			i_need_preview = 0;
	}
	
	public void setNeedStream(boolean need_stream){
		if(need_stream)
			i_need_stream = 1;
		else
			i_need_stream = 0;
	}

	@Override
	public byte[] encode() {
		return (" " + this.need_return + " " + i_need_preview + " " + i_need_stream).getBytes();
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
