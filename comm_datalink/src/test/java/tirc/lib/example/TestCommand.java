package tirc.lib.example;

import java.util.Arrays;

import tirc.lib.comm.codec.ResponseCommand;
import tirc.lib.comm.codec.Command;

@ResponseCommand( cmdID="TEST" )
public class TestCommand extends Command{

	String data;
	int priority;
	boolean b_allowPacketLoss = false;
	
	public void setData(String data){
		this.data = data;
	}
	
	@Override
	public byte[] encode() {
		return data.getBytes();
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		this.data = data;
	}

	@Override
	public String attributeDump() {
		String dumpStr= "data: "+data + " len:" + data.length();
		return dumpStr;
	}
	
	public void setPriority(int p){
		this.priority = p;
	}

	@Override
	public int getPriority() {
		return priority;
	}
	
	public void setAllowPacketLoss(boolean b){
		this.b_allowPacketLoss = b;
	}

	@Override
	public boolean allowPacketLoss() {
		return b_allowPacketLoss;
	}

}
