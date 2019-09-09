package tirc.ma.dexipher_qrcode;

import java.util.List;

public interface IBarReaderListener {
	public void onReceived(List<Byte> data);
	public void onConnected(boolean connected);
}
