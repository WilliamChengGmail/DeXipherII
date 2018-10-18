package tirc.ma.plexbio.p1000.camera.cmd;

import tirc.lib.comm.codec.Command;

public abstract class SetValueCommand extends Command{

	protected int errorCode;
	protected int need_return = 0;
	
	public int getErrorCode(){
		return this.errorCode;
	}

	public void setBlockMode(BlockMode blockMode){
		if(blockMode == BlockMode.Block)
			need_return = 1;
		else
			need_return = 0;
	}

}
