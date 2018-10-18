package tirc.lib.java.transmissiontest;
import tirc.lib.comm.datalink.LosslessDataLink;
public class KeepalivelostDataLink extends NormalDataLink{

	@Override
	public void onNeedSend() {
		//directSend(CTRL_FLAG.KEEP_ALIVE.getData(), current_sn);//test disconnected  msg //mark for test 
		increseSN();
	}	

	
}
