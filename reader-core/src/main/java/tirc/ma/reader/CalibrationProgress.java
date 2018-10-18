package tirc.ma.reader;

import tirc.ma.reader.LinearRegression.Coefficient;

/**
 * 螢光校正進度物件
 */
public class CalibrationProgress extends OperatorProgress{
	/**
	 * 螢光校正進度類別 
	 */
	public enum Type{
		/**
		 * 移動至well
		 */
		GotoWell,
		/**
		 * 完成一個lot well操作
		 */
		LotWell,
		/**
		 * 完成所有lot well的操作
		 */
		LotWell_Done,
		/**
		 * 完成一個control well操作
		 */
		ControlWell,
		/**
		 * 完成所有control well操作
		 */
		ControlWell_Done,
		/**
		 * 螢光校正計算完成
		 */
		Calculate_Done
	};
	private Type type;
	private int wellIdx;
	private int rawValue;
	private int value;
	private String imgPath;
	
	private Coefficient coefficient;
	
	public CalibrationProgress() {		
	}
	/** 
	 * 取得進度種類 
	 */
	public Type getType() {
		return type;
	}
	public void setType(Type type) {
		this.type = type;
	}
	/**
	 * 取得well索引
	 * <br>
	 * 使用在 GotoWell, LotWell, ControlWell進度中
	 * @return
	 */
	public int getWellIdx() {
		return wellIdx;
	}
	public void setWellIdx(int wellIdx) {
		this.wellIdx = wellIdx;
	}
	/**
	 * 取得well螢光原始值
	 * <br>
	 * 使用在LotWell, ControlWell進度中
	 * @return
	 */
	public int getRawValue() {
		return rawValue;
	}

	public void setRawValue(int rawValue) {
		this.rawValue = rawValue;
	}
	/**
	 * 取得well螢光修正值
	 * <br>
	 * 使用在LotWell, ControlWell進度中
	 * <br>
	 * 在LotWell中， 1:代表發光，0:代表不發光
	 * 在ControlWell中，會補償原始值至(16bit,曝光200ms)的條件
	 * @return
	 */
	public int getValue() {
		return value;
	}
	public void setValue(int value) {
		this.value = value;
	}
	/**
	 * 取得well的照片
	 * <br>
	 * 使用在LotWell, ControlWell進度中
	 * @param imgPath
	 */
	public String getImgPath() {
		return imgPath;
	}
	public void setImgPath(String imgPath) {
		this.imgPath = imgPath;
	}
	/**
	 * 取得校正參數
	 * <br>
	 * 使用在Calculate_Done進度中
	 * @return
	 */
	public Coefficient getCoefficient() {
		return coefficient;
	}

	public void setCoefficient(Coefficient coefficient) {
		this.coefficient = coefficient;
	}
	
	
	
}
