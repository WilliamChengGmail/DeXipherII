package tirc.ma.reader;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

/**
 *  此物件記錄PlateScanOperator掃描過程中的狀態值
 */
@Component
public class PlateScanContext {
	/**
	 *	目前掃描的狀態 
	 */
	public enum State {
		/**
		 * 掃描停止
		 */
		STOP,
		/**
		 * 掃描進行中
		 */
		RUNNING,
		/**
		 * 掃描發生錯誤
		 */
		ERROR
	}
	private int curPhotoWellIdx = -1;
	private int curRecogWellIdx = -1;
	private State curState = State.STOP;
	private Throwable lastExcepiotn = null;
	
	private List<Integer> wellList = new ArrayList<>();
	private List<WellScanResult> completedWells = new ArrayList<>();
	
	public PlateScanContext() {
	}
	
	/**
	 * 清除且重設預設值
	 */
	public void reset() {
		curPhotoWellIdx = -1;
		curRecogWellIdx = -1;
		curState = State.STOP;
		lastExcepiotn = null;
		wellList = new ArrayList<>();
		completedWells = new ArrayList<>();
	}
	
	/**
	 * 取得目前的狀態
	 * @return
	 */
	public State getCurState() {
		return curState;
	}
	
	/**
	 * 設定目前的狀態
	 * @param curState
	 */
	public void setCurState(State curState) {
		this.curState = curState;
	}
	
	/**
	 * 取得最後的發生的例外
	 * @return
	 */
	public Throwable getLastExcepiotn() {
		return lastExcepiotn;
	}
	/**
	 * 設定最後發生的例外
	 * @param lastExcepiotn
	 */
	public void setLastExcepiotn(Throwable lastExcepiotn) {
		this.lastExcepiotn = lastExcepiotn;
	}
	/**
	 * 取得目前正在辨識的well索引值
	 * @return
	 */
	public int getCurRecogWellIdx() {
		return curRecogWellIdx;
	}
	/**
	 * 設定目前正在辨識的well索引值
	 * @param curRecogWellIdx
	 */
	public void setCurRecogWellIdx(int curRecogWellIdx) {
		this.curRecogWellIdx = curRecogWellIdx;
	}
	/**
	 * 取得已經完成的well的掃描結果
	 * @return
	 */
	public List<WellScanResult> getCompletedWells() {
		return completedWells;
	}
	/**
	 * 設定已經完成的well的掃描結果
	 * @param completedWells
	 */
	public void setCompletedWells(List<WellScanResult> completedWells) {
		this.completedWells = completedWells;
	}
	/**
	 * 加入一個完成的well掃描結果
	 * @param result
	 */
	public void addCompltedWell(WellScanResult result) {
		this.completedWells.add(result);
	}
	/**
	 * 取得需要掃描的wells
	 * @return
	 */
	public List<Integer> getWellList() {
		return wellList;
	}
	/**
	 * 設定需要掃描的wells
	 * @param wellList
	 */
	public void setWellList(List<Integer> wellList) {
		this.wellList = wellList;
	}
	/**
	 * 取得目前正在拍照的well索引值
	 * @return
	 */
	public int getCurPhotoWellIdx() {
		return curPhotoWellIdx;
	}
	/**
	 * 設定目前正在拍照的well索引值
	 * @param curPhotoWellIdx
	 */
	public void setCurPhotoWellIdx(int curPhotoWellIdx) {
		this.curPhotoWellIdx = curPhotoWellIdx;
	}

}
