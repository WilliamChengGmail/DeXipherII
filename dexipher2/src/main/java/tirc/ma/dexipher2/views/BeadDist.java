package tirc.ma.dexipher2.views;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 紀錄同一種id的bead，在well中的分佈
 *
 */
public class BeadDist {

	private String beadId = "";
	private String piMaskId = "";
	private int count = 0;
	private List<Double> mfiList = new ArrayList<>();
	private HashMap<Integer, Integer> frameCountMap = new HashMap<>();
	private boolean summary = false;
	private double mfi;
	private String version = "";  //#364 - v6/v7 coexistence

	public BeadDist() {			
	}
	
	public void setMfi(double mfi) {
		this.mfi = mfi;
	}
	public double getMfi() {
		return mfi;
	}
	
	public void setSummary(boolean summary) {
		this.summary = summary;
	}		
	public boolean isSummary() {
		return summary;
	}
	
	public List<Double> getMfiList() {
		return mfiList;
	}
	
	public void incCount() {
		count++;			
	}
	public String getBeadId() {
		return beadId;
	}
	public void setBeadId(String beadId) {
		this.beadId = beadId;
	}
	public int getCount() {
		return count;
	}
	public void setCount(int count) {
		this.count = count;
	}
	
	public HashMap<Integer, Integer> getFrameCountMap() {
		return frameCountMap;
	}	
	public int getFrameCount(int frameIdx) {
		Integer i = frameCountMap.get(frameIdx);
		return (null==i)?0:i;
	}
	public void setFrameCount(int frameIdx, int value) {
		frameCountMap.put(frameIdx, value);
	}
	public void incFrameCount(int frameIdx) {
		setFrameCount(frameIdx,(getFrameCount(frameIdx)+1));
	}

	public String getPiMaskId() {
		return piMaskId;
	}

	public void setPiMaskId(String piMaskId) {
		this.piMaskId = piMaskId;
	}
	 //#364 - v6/v7 coexistence
	public String getVersion() {
		return version;
	}
	public void setVersion(String version) {
		this.version = version;
	}
}
