package tirc.lib.java.transmissiontest;
import tirc.lib.comm.codec.ICmdReceiver;
import tirc.lib.comm.datalink.LosslessDataLink;
public class NormalDataLink extends LosslessDataLink{
	ITestCmdReceiver testCmdReceiver;
	
	public ITestCmdReceiver getTestCmdReceiver() {
		return testCmdReceiver;
	}
	public void setTestCmdReceiver(ITestCmdReceiver testCmdReceiver) {
		this.testCmdReceiver = testCmdReceiver;
	}
	@Override
	protected void receiveCtrl_flag(CTRL_FLAG flag, byte[] cmdMsg) {
		// TODO Auto-generated method stub
		testCmdReceiver.onReceive(flag,cmdMsg);
	}	
	
}
