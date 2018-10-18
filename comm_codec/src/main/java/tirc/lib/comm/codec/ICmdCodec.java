package tirc.lib.comm.codec;

public interface ICmdCodec {
	public void setDataLink(IDataLink dataLink);
	public void setCmdReceiver(ICmdReceiver cmdReceiver);

	public int write(Command command);
	public void onDataLinkEvent(Event event);
	public void read(byte[] packet, int offset, int size);

	public Command decode(byte[] packet, int offset, int size);
	public byte[] encode(Command command);
}
