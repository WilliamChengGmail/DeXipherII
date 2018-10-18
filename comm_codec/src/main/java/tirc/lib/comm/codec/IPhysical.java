package tirc.lib.comm.codec;

public interface IPhysical {
	public int open();
	public int close();
	public void setDataLink(IDataLink dataLink);
	public int write(byte[] buf, int offset, int size);
}
