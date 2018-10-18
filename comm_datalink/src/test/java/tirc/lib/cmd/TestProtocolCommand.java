package tirc.lib.cmd;
import java.util.Arrays;

import tirc.lib.comm.codec.ResponseCommand;
import tirc.lib.comm.codec.Command;

@ResponseCommand( cmdID="PROTOCOL" )
public abstract class TestProtocolCommand extends Command{
	public String data;
	protected int priority = 2;
	protected boolean b_allowPacketLoss = false;
	protected int current_sn = 0;
	public int index = 0;
	
	public void setData(String data, int index){
		this.data =  data;
		this.index = index;
	}

	public String getData()
	{
		return this.data ;
	}
	
	
	@Override
	public byte[] encode() {
		
		return (this.index+","+this.data).getBytes();
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		int idx = data.indexOf(",");
		this.index = Integer.parseInt(data.substring(0, idx));
		this.data = data.substring(idx+1, data.length());
	}

	@Override
	public String attributeDump() {
		String dumpStr= "data: "+data + " len:" + data.length();
		return dumpStr;
	}
	@Override
	public String toString() {
		return String.format("[%s] [%d]", getCmdID(), this.index ) + this.getClass().getSimpleName() + " : "+ attributeDump() ;
	}	
	
	
	@Override
	public int getPriority() {
		return priority;
	}
	
	
	@Override
	public boolean allowPacketLoss() {
		return b_allowPacketLoss;
	}


}
