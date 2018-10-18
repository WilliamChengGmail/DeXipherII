package tirc.ma.reader;

import java.util.Arrays;

/**
 *  相機拍照位置描述
 */
public class FramePattern implements Cloneable {
	
	private String name;
	private float width;			//unit: pixel
	private float height;			//unit: pixel
	private float um_per_pixel;

	private int rowNum;
	private int colNum;
	private int[] sequence;   // take picture sequence
	
	// optional fields	
	// 定義row/column開始的索引值，若初始值為Integer.MIN_VALUE，表示自動計算
	private int rowBeginIdx = Integer.MIN_VALUE;	
	private int colBeginIdx = Integer.MIN_VALUE;
	
	// fine tuning each frame's position
	private float adjustX;     // adjust x, unit:micrometer
	private float adjustY;     // adjust y, unit:micrometer	
	private LocationInPlate[] adjustMatrix; 	
	
	// have meaning after calculating
	private LocationInPlate[] frameLocations;
	private LocationInPlate[] adjustLocations;
	private float cx = 0;
	private float cy = 0;
	
	
	public FramePattern() {
	}

	private LocationInPlate[] cloneArray(LocationInPlate[] array) throws CloneNotSupportedException {
		if (null != array) {
			LocationInPlate[]  newArray = (LocationInPlate[])array.clone();
			for(int i=0; i<newArray.length; i++) {
				newArray[i] = (LocationInPlate)array[i].clone();
			}
			return newArray;
		}
		return null;
	}
	/**
	 * 複製物件
	 */
	@Override
	public Object clone() throws CloneNotSupportedException {
		 FramePattern newObj = (FramePattern)super.clone();
		 if (null != sequence) newObj.sequence = (int[])sequence.clone();
		 newObj.adjustMatrix = cloneArray(adjustMatrix);
		 newObj.frameLocations = cloneArray(frameLocations);
		 newObj.adjustLocations = cloneArray(adjustLocations);
		 return newObj;
	}
	/**
	 * 取得識別名稱
	 * @return
	 */
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	/**
	 * 取得frame寬度 
	 * @return frame寬度 (單位:pixel)
	 */
	public float getWidth() {
		return width;
	}

	public void setWidth(float width) {
		this.width = width;
	}
	/**
	 * 取得frame高度
	 * @return frame高度(單位:pixel)
	 */
	public float getHeight() {
		return height;
	}

	public void setHeight(float height) {
		this.height = height;
	}
	/**
	 * 取得單位轉換(um/pixel)
	 * @return
	 */
	public float getUm_per_pixel() {
		return um_per_pixel;
	}

	public void setUm_per_pixel(float um_per_pixel) {
		this.um_per_pixel = um_per_pixel;
	}
	/** 
	 * 取得x的微調值 (單位:um)
	 * @return
	 */
	public float getAdjustX() {
		return adjustX;
	}

	public void setAdjustX(float adjustX) {
		this.adjustX = adjustX;
	}
	/**
	 * 取得y的微調值 (單位:um)
	 * @return
	 */
	public float getAdjustY() {
		return adjustY;
	}

	public void setAdjustY(float adjustY) {
		this.adjustY = adjustY;
	}
	/**
	 * 取得列數目
	 * @return
	 */
	public int getRowNum() {
		return rowNum;
	}

	public void setRowNum(int rowNum) {
		this.rowNum = rowNum;
	}
	/**
	 * 取得行數目
	 * @return
	 */
	public int getColNum() {
		return colNum;
	}

	public void setColNum(int colNum) {
		this.colNum = colNum;
	}
	/**
	 * 取得列索引開始編號
	 * @return
	 */
	public int getRowBeginIdx() {
		return rowBeginIdx;
	}

	public void setRowBeginIdx(int rowBeginIdx) {
		this.rowBeginIdx = rowBeginIdx;
	}
	/**
	 * 取得行索引開始編號
	 * @return
	 */
	public int getColBeginIdx() {
		return colBeginIdx;
	}

	public void setColBeginIdx(int colBeginIdx) {
		this.colBeginIdx = colBeginIdx;
	}
	/** 
	 * 取得微調矩陣，用於細部調整各frame的位置
	 * @return
	 */
	public LocationInPlate[] getAdjustMatrix() {
		return adjustMatrix;
	}

	public void setAdjustMatrix(LocationInPlate[] adjustMatrix) {
		this.adjustMatrix = adjustMatrix;
	}
	/**
	 * 取得各frame的中心位置
	 * @return 位置陣列 
	 */
	public LocationInPlate[] getFrameLocations() {
		return frameLocations;
	}

	public void setFrameLocations(LocationInPlate[] frameLocations) {
		this.frameLocations = frameLocations;
	}
	/**
	 * 取得各frame的中心位置(套用微調矩陣)
	 * @return 位置陣列 
	 */
	public LocationInPlate[] getAdjustLocations() {
		return adjustLocations;
	}

	public void setAdjustLocations(LocationInPlate[] adjustLocations) {
		this.adjustLocations = adjustLocations;
	}
	/**
	 * 取得frame掃描順序
	 * @return
	 */
	public int[] getSequence() {
		return sequence;
	}

	public void setSequence(int[] sequence) {
		this.sequence = sequence;
	}
	/**
	 * 取得中心x位置  (單位:um)
	 * @return
	 */
	public float getCx() {
		return cx;
	}
	/**
	 * 設定中心x位置 
	 * @param cx (單位:um)
	 */
	public void setCx(float cx) {
		this.cx = cx;
	}
	/**
	 * 取得中心y位置  (單位:um)
	 * @return
	 */
	public float getCy() {
		return cy;
	}
	/**
	 * 設定中心y位置 
	 * @param cy (單位:um)
	 */
	public void setCy(float cy) {
		this.cy = cy;
	}
	/**
	 * 計算各frame位置
	 */
	public void calculate() {
		
		frameLocations = new LocationInPlate[rowNum*colNum];
		adjustLocations = new  LocationInPlate[rowNum*colNum];
				
		int col = 0;
		int row = 0;
		int picIdx = 0;
		int colCount = 0;
		int rowCount = 0;
		
		if (Integer.MIN_VALUE==rowBeginIdx) {
			rowBeginIdx = 0 - rowNum / 2; 
		}
		if (Integer.MIN_VALUE==colBeginIdx) {
			colBeginIdx = 0 - colNum / 2;
		}
		
		float width_um = this.width * this.um_per_pixel;
		float height_um = this.height * this.um_per_pixel;
		
		// calculate picture location
		for (row=rowBeginIdx, rowCount=0; rowCount<rowNum; row++, rowCount++) {
			for (col=colBeginIdx, colCount=0; colCount<colNum; col++, colCount++) {
				LocationInPlate loc = new LocationInPlate();
				loc.setX(col*width_um);
				loc.setY(row*height_um);
				frameLocations[picIdx++] = loc;
			}
		}
		
		// apply adjustMatrix & position
		for (int i=0; i<adjustLocations.length; i++) {
			LocationInPlate loc = new LocationInPlate();
			float adjX = 0;
			try {
				adjX = (null==adjustMatrix || null==adjustMatrix[i])?0:adjustMatrix[i].getX()*adjustX;
			} catch (Exception e) {
				e.printStackTrace();
			}
			float adjY = 0;
			try {
				adjY = (null==adjustMatrix || null==adjustMatrix[i])?0:adjustMatrix[i].getY()*adjustY;
			} catch (Exception e) {
				e.printStackTrace();
			}
			loc.setX(frameLocations[i].getX() + adjX + cx);
			loc.setY(frameLocations[i].getY() + adjY + cy);
			adjustLocations[i] = loc;
		}
	}
	/**
	 * 取得frame中某個位置與圓心的距離
	 * @param frmIdx frame索引
	 * @param posXInFrame frame中的x座標
	 * @param posYInFrame frame中的y座標
	 * @return 距離 (單位:um)
	 */
	public double getDistanceFromCenter(int frmIdx, float posXInFrame, float posYInFrame) {
		// get frame center position
		LocationInPlate loc = getLocationByFrameIdx(frmIdx);			
		
		// position from frame center (unit: pixel)
		float lx = posXInFrame - this.getWidth()/2;  
		float ly = posYInFrame - this.getHeight()/2;
		// convert pixel to micrometer
		lx = lx * this.um_per_pixel;
		ly = ly * this.um_per_pixel;
		
		//convert bead position to well coordinator 
		float gx = loc.getX() + lx;
		float gy = loc.getY() + ly;								
		
		//check distance within range
		double dist = Math.sqrt(Math.pow(gx, 2) + Math.pow(gy,2));
		return dist;
	}
	
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		
		sb.append("name: "+name+"");
		sb.append("\nwidth: " + width);
		sb.append("\nheight: " + height);
		sb.append("\nwidth_um: " + width*um_per_pixel);
		sb.append("\nheight_um: " + height*um_per_pixel);
		sb.append("\num_per_pixel: " + um_per_pixel);
		sb.append("\nadjustX: " + adjustX);
		sb.append("\nadjustY: " + adjustY);
		
		sb.append("\nrowSize:" + rowNum);
		sb.append("\ncolSize:" + colNum);
		
		sb.append("\nrowBeginIdx:" + rowBeginIdx);
		sb.append("\ncolBeginIdx:" + colBeginIdx); 
		
		sb.append("\ncx:" + cx);
		sb.append("\ncy:" + cy); 
		
		sb.append("\nsequence:" + Arrays.toString(sequence));
		
		if (null!=adjustMatrix) {
			sb.append("\najustMatrix:\n");
			for (int i=0; i<adjustMatrix.length; i++) {
				sb.append(adjustMatrix[i]);
				if (0==(i+1)%rowNum) sb.append("\n");
			}
		}

		if (null!=frameLocations) {
			sb.append("\npictureLocations:\n");
			for (int i=0; i<frameLocations.length; i++) {
				sb.append(frameLocations[i]);
				if (0==(i+1)%rowNum) sb.append("\n");
			}
		}

		if (null!=adjustLocations) {
			sb.append("\nadjustLocations:\n");
			for (int i=0; i<adjustLocations.length; i++) {
				sb.append(adjustLocations[i]);
				if (0==(i+1)%rowNum) sb.append("\n");
			}
		}
		return sb.toString();
	}
	/**
	 * 取得frame的數目
	 * @return
	 */
	public int size() {
		return sequence.length;
	}
	/**
	 * 根據掃描順序，取得位置資訊
	 * @param seqIdx 掃描順序索引
	 * @return
	 */
	public LocationInPlate getLocationBySequenceIdx(int seqIdx) {
		if (seqIdx>=sequence.length) return null;
		int picIdx = sequence[seqIdx];
		return adjustLocations[picIdx];
		
	}
	/**
	 * 根據frame索引值，取得位置資料
	 * @param frameIdx 
	 * @return
	 */
	public LocationInPlate getLocationByFrameIdx(int frameIdx) {
		return adjustLocations[frameIdx];
		
	}
	
	/* 
	public static void main(String[] argv) {
		WellPicturePattern pictureDesc = new WellPicturePattern();
		pictureDesc.calculate();
		System.out.println(pictureDesc.toString());
	}
	*/
	

}
