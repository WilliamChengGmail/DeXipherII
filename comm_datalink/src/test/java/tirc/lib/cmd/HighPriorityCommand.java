package tirc.lib.cmd;

import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="HIGHPRIORITY" )
public class HighPriorityCommand extends TestProtocolCommand{
	@Override
	public int getPriority() {
		this.priority = 0;
		return this.priority;
	}
	
	
}
