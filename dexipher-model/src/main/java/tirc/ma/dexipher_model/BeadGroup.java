package tirc.ma.dexipher_model;

import java.util.List;

public class BeadGroup {
	private int wellIdx ;
	private String beadCode ;
	private int MFI ;
	private int amount ;
	public int getWellIdx() {
		return wellIdx;
	}
	public void setWellIdx(int wellIdx) {
		this.wellIdx = wellIdx;
	}
	public String getBeadCode() {
		return beadCode;
	}
	public void setBeadCode(String beadCode) {
		this.beadCode = beadCode;
	}
	public int getMFI() {
		return MFI;
	}
	public void setMFI(int mFI) {
		MFI = mFI;
	}
	public int getAmount() {
		return amount;
	}
	public void setAmount(int amount) {
		this.amount = amount;
	}
}
