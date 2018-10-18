package tirc.lib.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.ResponseCommand;
import tirc.lib.comm.codec.Command;

@ResponseCommand( cmdID="LOWPRIORITY" )
public class LowPriorityCommand extends TestProtocolCommand{
	@Override
	public int getPriority() {
		this.priority = 3;
		return this.priority;
	}
}
