package tirc.ma.dexipher2.tools;

//#365 - support v7 kitEnc
public class KitEncHeaderBead {
	int version;
	int code;

	public KitEncHeaderBead(int data) {
		this.version = data >> 28;
		this.code = data & 0x0FFFFFFF;
	}

	public int getCode() {
		return code;
	}

	public int getVersion() {
		return version;
	}

	public boolean isV7() {
		if (0 != this.version)
			return true;
		return false;
	}
}