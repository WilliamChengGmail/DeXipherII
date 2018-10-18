package tirc.ma.reader;

import java.io.Serializable;
/**
 * 掃描結果 
 * <BR>兩個子類別 FrameScanResult和WellScanResult
 * <li> FrameScanResult - 完成一個frame的辨識
 * <li> WellScanResult - 完成well中所有frame的辨識
 * 
 * @see FrameScanResult
 * @see WellScanResult
 */
public class PlateScanResult  implements Serializable{
			
	private static final long serialVersionUID = 1L;
	
	private int wellIdx = -1;
	/**
	 * 取得well索引值
	 * @return
	 */
	public int getWellIdx() {
		return wellIdx;
	}
	/**
	 * 設定well索引值
	 * @param wellIdx
	 */
	public void setWellIdx(int wellIdx) {
		this.wellIdx = wellIdx;
	}
	

}
