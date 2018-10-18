package tirc.ma.reader;
/**
 * 圓心辨識進度
 */
public class WellCenterDetInfo {

	private Type State;
	
	private int frameIdx;
	private boolean photoSaveFlag = false;
	private String photoPath = null;
	
	private float realWellCenter_X;
	private float realWellCenter_Y;
	/**
	 * 圓心辨識進度種類
	 */
	public enum Type {
		/**
		 * 系統初始
		 */
		DET_INIT,
		/**
		 * 拍攝照片
		 */
		PHOTO_CAPTURE,
		/**
		 * 取得結果
		 */
		DET_RESULT,
		/**
		 * 辨識錯誤
		 */
		ERROR
	}
	
	public WellCenterDetInfo(Type work_state) {
		State = work_state;
	}
	
	public void setState(Type state_type) {
		State = state_type;
	}
	public Type getState() {
		return State;
	}
	
	public void setFrameIdx(int value) {
		frameIdx = value;
	}
	/**
	 * 取得目前拍照frame的索引
	 * <BR>
	 * 只有在事件種類為PHOTO_CAPTURE時，此回傳值為有效值
	 * 
	 * @return
	 */
	public int getFrameIdx() {
		return frameIdx;
	}
	
	public void setphotoSaveFlag(boolean value) {
		photoSaveFlag = value;
	}
	public boolean getphotoSaveFlag() {
		return photoSaveFlag;
	}
	
	public void setphotoPath(String path) {
		photoPath = path;
	}
	/**
	 * 取得目前拍照frame的照片路徑
	 * <BR>
	 * 只有在事件種類為PHOTO_CAPTURE時，此回傳值為有效值
	 * 
	 * @return
	 */
	public String getphotoPath() {
		return photoPath;
	}
	public void setrealWellCenterX(float value) {
		realWellCenter_X = value;
	}
	/**
	 * 取得圓心的 X 偏移值 (單位:step)
	 * @return
	 */
	public float getrealWellCenterX() {
		return realWellCenter_X;
	}
	
	public void setrealWellCenterY(float value) {
		realWellCenter_Y = value;
	}
	/**
	 * 取得圓心的 Y 偏移值 (單位:step)
	 * @return
	 */
	public float getrealWellCenterY() {
		return realWellCenter_Y;
	}
}
