package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.RequestCommand;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID = "CAMERA.setFocusRegion" )
public class CameraSetFocusRegionCmd extends SetValueCommand{

	int offset_x, offset_y, width, height;
	
	public int getOffset_x() {
		return offset_x;
	}

	public void setOffset_x(int offset_x) {
		this.offset_x = offset_x;
	}

	public int getOffset_y() {
		return offset_y;
	}

	public void setOffset_y(int offset_y) {
		this.offset_y = offset_y;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}
	
	@Override // CAMERA.setFocusRegion x y width height
	public byte[] encode() {
		StringBuilder sb = new StringBuilder();
		sb.append(" ");
		sb.append(this.need_return);
		sb.append(" ");
		sb.append(offset_x);
		sb.append(" ");
		sb.append(offset_y);
		sb.append(" ");
		sb.append(width);
		sb.append(" ");
		sb.append(height);
		return  sb.toString().getBytes();
	}

	@Override // CAMERA.setFocusRegion,0 <= 0 means success 目前未等待回應
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName();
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
