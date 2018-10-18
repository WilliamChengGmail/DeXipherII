package tirc.lib.comm.codec;


public interface ICmdReceiver {
	public void onReceive(Command command);
	public void onEvent(Event event);
}
