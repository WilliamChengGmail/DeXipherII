package tirc.lib.java.transmissiontest;
import tirc.lib.comm.codec.ICmdReceiver;
import tirc.lib.comm.datalink.LosslessDataLink;
public class LostDataDataLink extends LosslessDataLink{
	@Override
	public void onNeedSend() {
		//directSend(CTRL_FLAG.KEEP_ALIVE.getData(), current_sn);//test disconnected  msg //mark for test 
		increseSN();
	}	
}
