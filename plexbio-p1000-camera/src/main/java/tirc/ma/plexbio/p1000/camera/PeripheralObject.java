package tirc.ma.plexbio.p1000.camera;

import tirc.lib.comm.codec.ICmdReceiver;

public abstract class PeripheralObject extends CmdExecutor implements ICmdReceiver {
	
	protected CommDispatcher commDisp = null;
	protected IPeripheralEventListener eventListener = null;	
	
	public void init() {}
	
	public void setCommDispatcher(CommDispatcher disp) {
		
		if (null != commDisp) commDisp.removeListener(this);
		
		commDisp = disp;
		
		if (null != commDisp) commDisp.addListener(this);
	}
	
	public void setPeripheralEventListener(IPeripheralEventListener listener) {
		
		if (null != listener) eventListener = listener;
		
	}
}
