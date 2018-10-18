package tirc.lib.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.ResponseCommand;
import tirc.lib.comm.codec.Command;

@ResponseCommand( cmdID="NOACK" )
public class NoAckCommand extends TestProtocolCommand{
	
	public void setPriority(int p){
		this.priority = p;
	}
	
	@Override
	public boolean allowPacketLoss() {
		this.b_allowPacketLoss = true;
		return b_allowPacketLoss;
	}
}
