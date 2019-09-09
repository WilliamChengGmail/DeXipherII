package tirc.ma.dexipher_qrcode;

public interface IBarReader {
	public void setListener( IBarReaderListener listener);
	public int open();
	public int close();	
	public boolean isConnected();
}
