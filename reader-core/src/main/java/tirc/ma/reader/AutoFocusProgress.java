package tirc.ma.reader;
/**
 *
 * 對焦進度物件
 *
 */
public class AutoFocusProgress extends OperatorProgress {
	/**
	 * 對焦進度種類 
	 *
	 */
	public enum Type {
		/**
		 * 對焦搜尋中
		 */
		SEARCHING,
		/**
		 * 對焦成功
		 */
		SUCCESS,
		/**
		 * 對焦失敗
		 */
		FAILED
	}
	
	private Type type = Type.SEARCHING;
	private int pos;
	
	public AutoFocusProgress() {
	}

	public AutoFocusProgress(Type type, int pos) {
		this.type = type;
		this.pos = pos;
	}

	public Type getType() {
		return type;
	}


	public void setType(Type type) {
		this.type = type;
	}

	/**
	 * 取得目前對焦位置
	 * @return 對焦位置(單位:步)
	 */
	public int getPos() {
		return pos;
	}


	public void setPos(int pos) {
		this.pos = pos;
	}

}
