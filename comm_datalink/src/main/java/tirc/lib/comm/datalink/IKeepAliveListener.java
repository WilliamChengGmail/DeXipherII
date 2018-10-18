package tirc.lib.comm.datalink;

public interface IKeepAliveListener {
	public void onReadTimeout();
	public void onNeedSend();
}
