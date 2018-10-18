package tirc.lib.comm.codec;

public interface IDataLink {
	public void setPhysical(IPhysical physical);
	public void setCmdCodec(ICmdCodec cmdCodec);
	public void read(byte[] packet, int offset, int size); //為完整的資料，不會是一半
	public int write(byte[] payload, int offset, int size, int priority, boolean allowPacketLoss);
	public void onPhysicalEvent(Event event);
	public int open();
	public int close();
}
