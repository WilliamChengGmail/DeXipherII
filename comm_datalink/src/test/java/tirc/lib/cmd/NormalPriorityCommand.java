package tirc.lib.cmd;

import java.util.Arrays;

import tirc.lib.comm.codec.ResponseCommand;
import tirc.lib.comm.codec.Command;

@ResponseCommand( cmdID="NORMALPRIORITY" )
public class NormalPriorityCommand extends TestProtocolCommand{
	@Override
	public int getPriority() {
		this.priority = 2;
		return this.priority;
	}

}
