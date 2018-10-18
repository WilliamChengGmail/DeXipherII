package tirc.ma.reader;

import java.util.ArrayList;
import java.util.List;

import tirc.ma.modules.reader.camera.intf.BeadInfo;

/**
 * 辨識進度
 */
public class RecogProgress extends OperatorProgress {
	
	/**
	 * 辨識進度種類 
	 */
	public enum Type {
		/**
		 * 白光照片辨識
		 */
		STD_IMG,
		/**
		 * 螢光照片辨識
		 */
		FLOUR_IMG,
		/**
		 * 辨識成功
		 */
		SUCCES,
		/**
		 * 辨識失敗
		 */
		FAILED
	}
	
	private Type type;
	private String path = "";
	private List<BeadInfo> result = new ArrayList<>();
	private int fluIdx = 0;
	
	public RecogProgress() {
	}

	public Type getType() {
		return type;
	}

	public void setType(Type type) {
		this.type = type;
	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}
	/**
	 * 取得辨識結果
	 * <BR>
	 * 只有在事件種類為SUCCES時，此回傳值為有效值。
	 * 
	 * @return
	 */
	public List<BeadInfo> getResult() {
		return result;
	}

	public void setResult(List<BeadInfo> result) {
		this.result = result;
	}
	/**
	 * 取得螢光照片的索引值
	 * @return
	 */
	public int getFluIdx() {
		return fluIdx;
	}

	public void setFluIdx(int fluIdx) {
		this.fluIdx = fluIdx;
	}

}
