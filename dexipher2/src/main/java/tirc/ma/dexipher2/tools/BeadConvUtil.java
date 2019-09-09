package tirc.ma.dexipher2.tools;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.reader.FluorescenceUtil;
import tirc.ma.reader.FramePattern;

public class BeadConvUtil {

	/**
	 * 轉換Bead物件格式，從Reader BeadInfo物件轉換至Model Bead物件 
	 * @param frameIdx bead位於哪一個frame所在索引值 
	 * @param rawBead 來源Reader BeadInfo物件
	 * @return Model Bead物件
	 */
	public static Bead convert(int wellIdx, int frameIdx, BeadInfo rawBead) {
		Bead bead = new Bead();
		bead.setWellIdx(wellIdx);
		bead.setFrameIdx(frameIdx);
		bead.setBeadIdx(rawBead.getPos());
		bead.setBeadCode(String.valueOf(rawBead.getId()));
		bead.setFl1((int)rawBead.getSumFluorescence()[0]);
		bead.setFl2((int)rawBead.getSumFluorescence()[1]);
		bead.setFront(true);  //TODO:
		bead.setX((int)rawBead.getCx());
		bead.setY((int)rawBead.getCy());
		bead.setDistance((int)rawBead.getDistance());
		
		//#364 - v6/v7 coexistence
		ERecognitionVersion version = ERecognitionVersion.V6;
		switch(rawBead.getVersion()) {
		case V7:
			version = ERecognitionVersion.V7;
			break;
		default:
			version = ERecognitionVersion.V6;
			break;		
		}
		bead.setVersion(version);

		return bead;
	}
	
	/**
	 * 轉換Bead物件格式，從Model Bead物件轉換至Reader BeadInfo物件 
	 * @param bead 來源Model Bead物件
	 * @return Reader BeadInfo物件
	 */	
	public static BeadInfo convert(Bead bead) {
		BeadInfo rawBead = new BeadInfo();
		rawBead.setId(Long.valueOf(bead.getBeadCode()));
		rawBead.setCx(bead.getX());
		rawBead.setCy(bead.getY());
		rawBead.setAng(0); //TODO
		rawBead.setSumFluorescence(0,bead.getFl1());
		rawBead.setSumFluorescence(1,bead.getFl2());
		rawBead.setPos(bead.getBeadIdx());
		rawBead.setDistance(bead.getDistance());
		rawBead.setFrameIdx(bead.getFrameIdx());
		return rawBead;
	}

	/**
	 * 取得bead的螢光值
	 * @param b bead物件 
	 * @return 螢光值
	 */
	public static<T> double getMfiValue(T b) {
		if (b instanceof Bead) {
			Bead bead = (Bead)b;
			return FluorescenceUtil.normalize(bead.getFl1(), bead.getFl2());
		}else if (b instanceof BeadInfo) {
			BeadInfo bead = (BeadInfo)b;
			long[] fl_data= bead.getSumFluorescence();
			if (null==fl_data || fl_data.length < 2) return 0;
			return FluorescenceUtil.normalize(fl_data[0], fl_data[1]);
		}
		return (double)(Object) b;
	}
	
	/**
	 * 取得一群beads螢光值的中位數
	 * @param list bead群 
	 * @return 螢光值中位數 
	 */
	public static<T> double getMedianMfiValue(List<T> list) {		
		List<T> sortList = new ArrayList<T>();
		sortList.addAll(list);		
		Collections.sort(sortList, (b1,b2)->{
			double mfi1 = getMfiValue(b1);
			double mfi2 = getMfiValue(b2);
			if (mfi1-mfi2>0) return 1;
			if (mfi1-mfi2<0) return -1;
			return 0;
		});
		
		//Median
		double rtn = 0;
		if (sortList.size() % 2 == 0) {
			double mfi1 = getMfiValue(sortList.get(sortList.size()/2));
			double mfi2 = getMfiValue(sortList.get(sortList.size()/2-1));
			rtn = (mfi1+mfi2) / 2;
		} else {
			rtn = getMfiValue(sortList.get(sortList.size()/2));
		}
		return rtn;
	}
	
	/**
	 * 取得bead與well center的距離
	 * @param pattern
	 * @param bead
	 * @return 距離(um)
	 */
	public static int getDistance(FramePattern pattern, Bead bead) {
		//若bead已經保留距離資訊，直接套用
		int d = bead.getDistance();
		//若bead無距離資訊，重新計算，以相容舊的測試資料
		if (0==d) {
			d = (int)pattern.getDistanceFromCenter(bead.getFrameIdx(), bead.getX(), bead.getY());
		}
		return d;		
	}
	
	public static List<Bead> getBeadsWithinRange(List<Bead> beads, FramePattern framePattern, int distance) {
		List<Bead> result = new ArrayList<>();		
		//check distance
		beads.stream()
		.filter(bead->{ 
			if (distance<0) return true;  //ignore distance condition
			int beadDistance = BeadConvUtil.getDistance(framePattern, bead);
			if (beadDistance<=distance) return true; 
			return false;
		})
		.forEach(result::add);
		return result;
	}
	
}
