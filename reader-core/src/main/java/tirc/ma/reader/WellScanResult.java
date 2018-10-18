package tirc.ma.reader;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;

/**
 *	well掃描結果 
 *
 */
public class WellScanResult extends PlateScanResult  {

	private static final Logger logger = LoggerFactory.getLogger(WellScanResult.class);
	
	/**
	 * Well掃描狀態
	 */
	public enum Status {
		/**
		 * 正常
		 */
		NORMAL,
		/**
		 * 對焦失敗
		 */
		NO_FOCUS
	}
	private int rowNum;
	private int colNum;
	private List<FrameScanResult> frameList = new ArrayList<>();
	 	
	private Status status = Status.NORMAL;
	
	private BeadVersionEnum beadVersion = BeadVersionEnum.UNKNOWN;
	
	public WellScanResult() {
	}
	/**
	 * 取得frame的列數
	 * @return
	 */
	public int getRowNum() {
		return rowNum;
	}
	/**
	 * 設定frame的列數
	 * @param rowNum
	 */
	public void setRowNum(int rowNum) {
		this.rowNum = rowNum;
	}

	/**
	 * 取得frame的行數
	 * @return
	 */
	public int getColNum() {
		return colNum;
	}

	/**
	 * 設定frame的行數
	 * @param colNum
	 */
	public void setColNum(int colNum) {
		this.colNum = colNum;
	}
	
	/**
	 * 取得所有的frame辨識結果
	 * 
	 * @return
	 */
	public List<FrameScanResult> getFrameList() {
		return frameList;
	}

	/**
	 * 加入一個frame辨識結果
	 * @param frame
	 */
	public void addFrame(FrameScanResult frame) {
		this.frameList.add(frame);
	}

	/**
	 * 取得well掃描狀態
	 * @return
	 */
	public Status getStatus() {
		return status;
	}
	/**
	 * 設定well掃描狀態
	 * @param status
	 */
	public void setStatus(Status status) {
		this.status = status;
	}
	/*********************************
	public Map<Integer, List<BeadInfo>> filter(FramePattern pattern, int distance, int validCount) {
		
		Map<Integer, List<BeadInfo>> wellMap = new HashMap<>();  

		//平行計算各frame中距離過濾器
		Observable.fromIterable(frameList)
		.flatMap(frame->Observable.fromCallable(()->{			
			return frame.filter(pattern, distance);			
		}).subscribeOn(Schedulers.io()))
		.blockingSubscribe(frmMap->{
			Set<Integer> keys = frmMap.keySet();
			for (Integer beadId: keys) {
				List<BeadInfo> beads = wellMap.get(beadId);
				if (null==beads) {
					beads = new ArrayList<>();
					wellMap.put(beadId, beads);
				}				
				beads.addAll(frmMap.get(beadId));
			}
		});
		
		//移除數量不足的beadId
		wellMap.entrySet().removeIf(item->{
			List<BeadInfo> beads = item.getValue();
			if (beads.size()<validCount) {
				return true;
			} else {
				return false;
			}
		});
		
		return wellMap;
		
	}
	******************************/
	
	/**
	 * 取得bead版本資訊
	 * @return
	 */
	public BeadVersionEnum getBeadVersion() {
		return beadVersion;
	}

	/**
	 * 設定bead版本資訊
	 * @param beadVersion
	 */
	public void setBeadVersion(BeadVersionEnum beadVersion) {
		this.beadVersion = beadVersion;
	}
	
	
}
