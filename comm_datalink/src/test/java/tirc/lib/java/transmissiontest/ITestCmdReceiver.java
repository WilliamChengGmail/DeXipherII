package tirc.lib.java.transmissiontest;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.Event;
import tirc.lib.comm.datalink.LosslessDataLink.CTRL_FLAG;


public interface ITestCmdReceiver {
	public void onReceive(CTRL_FLAG flag,byte[] cmdMsg);
	
}
