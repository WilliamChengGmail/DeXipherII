package tirc.ma.reader;

/**
 * ReaderException用於描述發生在reader-core此模組中的例外
 */
@SuppressWarnings("serial")
public class ReaderException extends RuntimeException {
	/**
	 *	例外的原因 
	 */
	public enum ReasonType {
		/**
		 * 使用者取消操作
		 */
		USER_CANCEL,
		/**
		 * 沒有校正定義資料
		 */
		CALIB_DEF_DATA_NOT_FOUND,
		/**
		 * 校定定義資料不足夠
		 */
		CALIB_DEF_DATA_NOT_ENOUGH,
		/**
		 * 校正資料錯誤，無效的重複數目(應介於 1至12)
		 */
		CALIB_INVALID_REPEAT_NUMBER,
		/**
		 * 校正錯誤，illegal control point number
		 */
		CALIB_RESULT_NUM_MISMATCHED,
		/**
		 * 校正結果超過有效範圍
		 */
		CALIB_RESULT_OUT_OF_RANGE,
		/**
		 * 校正斜率超過有效範圍
		 */
		CALIB_SLOPE_INCORRECT,
		/**
		 * 校正結果CV超過有效範圍(5%)
		 */
		CALIB_CV_INCORRECT
	}
	
	private ReasonType reason;
		
	public ReaderException(ReasonType reason){
		this.reason = reason;
	}
	/**
	 * 取得例外原因
	 * @return
	 */
	public ReasonType getReason() {
		return this.reason;
	}
	/**
	 * 設定例外原因
	 * @param reason
	 */
	public void setReason(ReasonType reason) {
		this.reason = reason;
	}
}
