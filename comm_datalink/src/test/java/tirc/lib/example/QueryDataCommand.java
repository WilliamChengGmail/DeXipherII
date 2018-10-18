package tirc.lib.example;

import tirc.lib.comm.codec.ByteArrayConverter;
import tirc.lib.comm.codec.ResponseCommand;
import tirc.lib.comm.codec.Command;

@ResponseCommand( cmdID="QUERY_DATA" )
public class QueryDataCommand extends Command{

	int value;
	
	public void setValue(int value){
		this.value = value;
	}
	
	public int getValue(){
		return this.value;
	}
	
	@Override
	public byte[] encode() {
		byte[] buf = new byte[1];
		ByteArrayConverter payload = new ByteArrayConverter( buf, 0, buf.length ) ;
		payload.set1Byte(0, value);
		return buf;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		ByteArrayConverter payload = new ByteArrayConverter( buf, 0, size ) ;
		setValue(payload.get1ByteSigned(0)) ;
	}

	@Override
	public String attributeDump() {
		String dumpStr= "value: "+value ;
		return dumpStr;
	}
	
	@Override
	public int getPriority() {
		return 3;
	}
	
	@Override
	public boolean allowPacketLoss() {
		return false;
	}

}
