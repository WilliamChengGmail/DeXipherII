package tirc.ma.reader;

/**
 * 螢光值計算工具
 */
public class FluorescenceUtil {
	
	/**
	 * 正規化螢光值
	 * @param f1 長曝光螢光值
	 * @param f2 短曝光螢光值
	 * @return 正規化後螢光值
	 */
	public static double normalize(double f1, double f2) {
		double mfi = f1 * 16 / 100;  // 12bit->16bit  
		if (mfi<50000) return mfi;
		mfi = f2 * 16 / 100 * 4.1; 
		
		return Math.round(mfi);
	}
		
}
