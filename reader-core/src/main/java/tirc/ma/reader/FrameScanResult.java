package tirc.ma.reader;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.ma.modules.reader.camera.intf.BeadInfo;

/**
 * frame辨識結果
 *
 */
public class FrameScanResult extends PlateScanResult{

	private static final Logger logger = LoggerFactory.getLogger(FrameScanResult.class);

	private String stdImgPath = "";
	private List<String> fluImgPath = new ArrayList<>();
	private List<BeadInfo> result = new ArrayList<>();
		
	private int idx = -1;	
		
	public FrameScanResult() {
	}
	/**
	 * 取得frame索引值
	 * @return
	 */
	public int getIdx() {
		return idx;
	}
	/**
	 * 設定frame索引值
	 * @param idx
	 */
	public void setIdx(int idx) {
		this.idx = idx;
	}
	/**
	 * 取得白光照片路徑
	 * @return
	 */
	public String getStdImgPath() {
		return stdImgPath;
	}
	/**
	 * 設定白光照片路徑
	 * @param stdImgPath
	 */
	public void setStdImgPath(String stdImgPath) {
		this.stdImgPath = stdImgPath;
	}
	/**
	 * 取得螢光照片路徑
	 * @return
	 */
	public List<String> getFluImgPath() {
		return fluImgPath;
	}
	/**
	 * 設定螢光照片路徑
	 * @param fluImgPath
	 */
	public void setFluImgPath(List<String> fluImgPath) {
		this.fluImgPath = fluImgPath;
	}
	/**
	 * 加入一個螢光照片路徑
	 * @param path
	 */
	public void addFluImgPath(String path) {
		this.fluImgPath.add(path);
	}
	/**
	 * 取得辨識結果
	 * @return
	 */
	public List<BeadInfo> getResult() {
		return result;
	}
	/**
	 * 設定辨識結果
	 * @param result
	 */
	public void setResult(List<BeadInfo> result) {
		this.result = result;
	}
	
	/**
	 * 以圓心距離過濾bead, 大於設定距離的bead將會被濾除
	 * @param pattern 拍照模版(用以計算圓心距離)
	 * @param distance 濾除距離 (<=0代表選擇全部)
	 * @return 傳回過濾後的結果 
	 */
	public HashMap<Integer, List<BeadInfo>> filter(FramePattern pattern, int distance) {		
		
		HashMap<Integer, List<BeadInfo>> map = new HashMap<>();
				
		result.stream()
		.filter(bead->{
			if (distance>0) { 
				//若bead已經保留距離資訊，直接套用
				int d = bead.getDistance();
				//若bead無距離資訊，重新計算，以相容舊的測試資料
				if (0==d) {
					d = (int)pattern.getDistanceFromCenter(idx, bead.getCx(), bead.getCy());
				}
				// 檢查距離，若大於濾除距離，忽略此bead
				if (d>distance) return false;
			}
			return true;
		})
		.forEach(bead->{
			int beadId = (int)bead.getId();
			List<BeadInfo> list = map.get(beadId);
			if (null==list) {
				list = new ArrayList<BeadInfo>();
				map.put((int)bead.getId(), list);
			}
			list.add(bead);
		});
		
		return map;
	}
	
}
