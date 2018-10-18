package tirc.ma.reader;

/**
 * PlateScanProgress用於表示PlateScanOperator的進度回報事件	
 * 
 *  @see PlateScanOperator
 */
public class PlateScanProgress  extends OperatorProgress {
	
	/**
	 * 進度事件的種類 
	 */
	public enum Type {
		/**
		 * 完成frame的照片拍攝(白光、螢光)
		 */
		FRAME_PHOTO,
		/**
		 * 完成frame的辨識
		 */
		FRAME_RESULT,
		/**
		 * 完成一個well的辨識
		 */
		WELL_RESULT,
		/**
		 * 已移動到某個well的位置，準備開始掃描
		 */
		WELL_READY,
		/**
		 * 準備移動到某個well的位置
		 */
		GOTO_WELL,
		/**
		 * 完成所有的well掃描操作
		 */
		SCAN_DONE
	}
	
	private Type type = Type.FRAME_RESULT;
	
	private int wellIdx = -1;
	
	//FRAME_PHOTO, FRAME_RESULT
	private FrameScanResult frameResult;

	//WELL_RESULT
	private WellScanResult wellResult;
	
	
	public PlateScanProgress() {
	}
	/**
	 * 取得關聯的well索引值
	 * @return
	 */
	public int getWellIdx() {
		return wellIdx;
	}
	/**
	 * 設定關聯的well索引值
	 * @param wellIdx
	 */
	public void setWellIdx(int wellIdx) {
		this.wellIdx = wellIdx;
	}
	/**
	 * 取得進度的種類
	 * @return
	 */
	public Type getType() {
		return type;
	}
	/**
	 * 設定進度的種類
	 * @param type
	 */
	public void setType(Type type) {
		this.type = type;
	}
	/**
	 * 取得frame的資訊
	 * <BR>
	 * 只有在事件種類為FRAME_PHOTO、FRAME_RESULT時，此回傳值為有效值。
	 * <BR>
	 * 若事件的種類為FRAME_PHOTO，則FrameScanResult中僅有照片路徑為有效
	 * @return
	 */
	public FrameScanResult getFrameResult() {
		return frameResult;
	}
	/**
	 * 設定frame的資訊
	 * @param frameResult
	 */
	public void setFrameResult(FrameScanResult frameResult) {
		this.frameResult = frameResult;
	}
	/**
	 * 取得well的資訊
	 * <BR>
	 * 只有在事件種類為WELL_RESULT時，此回傳值為有效
	 * @return
	 */
	public WellScanResult getWellResult() {
		return wellResult;
	}
	/**
	 * 設定well的資訊
	 * @param wellResult
	 */
	public void setWellResult(WellScanResult wellResult) {
		this.wellResult = wellResult;
	}

}
