package tirc.ma.reader;

import java.util.ArrayList;
import java.util.List;

import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;

/**
 * PlateScanSetting用於儲存執行PlateScanOperator所需要的參數 
 *
 * @see PlateScanOperator
 */
public class PlateScanSetting {

	private FramePattern pattern;
	
	private int baseZ = 0;   
	private int rangeZ = 0;     
	
	private int adjRangeZ = 0;
	
	private int stdExpTime = 0;
	private int[] fluorExpTimeList = null;
	
	private List<Integer> wellList = new ArrayList<>();
	
	private String rootFolder;
	
	private boolean deleteRawImage = true;
	private int jpgQuality = -1;

	private BeadVersionEnum beadVersion = BeadVersionEnum.UNKNOWN;
		
	public PlateScanSetting() {
	}
	
	/**
	 * 取得拍照的樣版
	 * @return 拍照的樣版
	 */
	public FramePattern getPattern() {
		return pattern;
	}
	
	/**
	 * 設定拍照的樣版
	 * @param pattern 拍照的樣版
	 */
	public void setPattern(FramePattern pattern) {
		this.pattern = pattern;
	}
	
	/**
	 * 取得基準的z軸位置
	 * @return 基準的z軸位置
	 */
	public int getBaseZ() {
		return baseZ;
	}
	
	/**
	 * 設定基準的z軸位置(通常是A1 Home的z座標)
	 * @param baseZ z軸位置
	 */
	public void setBaseZ(int baseZ) {
		this.baseZ = baseZ;
	}
	/**
	 * 取得對焦範圍
	 * @return
	 */
	public int getRangeZ() {
		return rangeZ;
	}
	/**
	 * 設定對焦範圍
	 * @param rangeZ
	 */
	public void setRangeZ(int rangeZ) {
		this.rangeZ = rangeZ;
	}
	/**
	 * 取得調整對焦範圍
	 * <BR>若先前有well對焦成功且在合適距離內，使用此對焦範圍值
	 * @return
	 */
	public int getAdjRangeZ() {
		return adjRangeZ;
	}
	/**
	 * 設定調整對焦範圍
	 * <BR>若先前有well對焦成功且在合適距離內，使用此對焦範圍值
	 * @param adjRangeZ
	 */
	public void setAdjRangeZ(int adjRangeZ) {
		this.adjRangeZ = adjRangeZ;
	}
	/**
	 * 取得標準曝光時間(白光)
	 * @return
	 */
	public int getStdExpTime() {
		return stdExpTime;
	}
	/**
	 * 取得螢光曝光時間
	 * @return 
	 */
	public int[] getFluorExpTimeList() {
		return fluorExpTimeList;
	}
	
	/**
	 * 設定曝光時間
	 * @param stdExpTime 白光曝光時間
	 * @param fluorExpTimeList 螢光曝光時間
	 */
	public void setExposureTime(int stdExpTime, int...fluorExpTimeList) {
		this.stdExpTime = stdExpTime;
		this.fluorExpTimeList = fluorExpTimeList;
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
	 * 取得相片儲存路徑
	 * @return
	 */
	public String getImageFolder() {
		return rootFolder;
	}
	/**
	 * 設定相片儲存路徑
	 * @param rootFolder
	 */
	public void setImageFolder(String rootFolder) {
		this.rootFolder = rootFolder;		
	}
	/**
	 * 是否刪除原始RAW格式圖片
	 * @return
	 */
	public boolean isDeleteRawImage() {
		return deleteRawImage;
	}
	/**
	 * 設定刪除原始RAW格式圖片
	 * @param deleteRawImage true刪除圖片，false保留圖片
	 */
	public void setDeleteRawImage(boolean deleteRawImage) {
		this.deleteRawImage = deleteRawImage;
	}
	
	public String toString() {
		StringBuilder result = new StringBuilder();

		result.append(this.getClass().getSimpleName()+": {\n");
		//pattern
		result.append("pattern: {\n"+this.pattern.toString()+"}\n");
		//baseZ
		result.append("af_base: "+baseZ+"\n");
		//rangeZ
		result.append("af_range: "+rangeZ+"\n");
		//adjRangeZ
		result.append("af_adj_range: "+adjRangeZ+"\n");		
		//stdExpTime
		result.append("std_exp_time: "+stdExpTime+"\n");
		//fluorExpTimeList
		for (int i=0; i<fluorExpTimeList.length; i++) {
			result.append("fl_exp_time_"+i+": "+fluorExpTimeList[i]+"\n");
		}
		//wellList: [0]
		result.append("well_list: "+wellList+"\n");
		//rootFolder: D:\test\assay12080516
		result.append("image_location: "+rootFolder+"\n");
		//deleteRawImage: true
		result.append("delete_raw_image: "+deleteRawImage+"\n");		
		result.append("}");

		return result.toString();
	}
	/**
	 * 取得jpg品質設定
	 * @return
	 */
	public int getJpgQuality() {
		return jpgQuality;
	}
	/**
	 * 設定jpg品質
	 * @param jpgQuality 設定jpg品質(0~100，預設值60)
	 */
	public void setJpgQuality(int jpgQuality) {
		this.jpgQuality = jpgQuality;
	}
	/**
	 * 取得bead版本 
	 * 
	 * @return bead版本
	 */
	public BeadVersionEnum getBeadVersion() {
		return beadVersion;
	}
	/**
	 * 設定bead的版本
	 * <BR>若設定BeadVersion.UNKNOWN，每個well將根據辨識的結果設定為v6或v7
	 * @param beadVersion bead版本
	 */
	public void setBeadVersion(BeadVersionEnum beadVersion) {
		this.beadVersion = beadVersion;
	}

}
