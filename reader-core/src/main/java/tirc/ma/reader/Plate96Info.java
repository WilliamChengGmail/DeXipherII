package tirc.ma.reader;

import org.springframework.stereotype.Component;

/**
 * 描述96孔盤規格
 */
@Component
public class Plate96Info {
	
	/**
	 * 兩個well圓心的距離
	 */
	public static float WELL_C2C_SPACING = 9000; //unit:um 
	/**
	 * row數目
	 */
	public static int    ROW_NUM = 8;   //A-H
	/**
	 * column數目
	 */
	public static int    COL_NUM = 12;  //1-12
	/**
	 * well數目
	 */
	public static int    TOTAL_NUM = ROW_NUM*COL_NUM;
	
	private float calibX =  0;  //affected by col 
	private float calibY =  0;  //affected by row 
		
	public Plate96Info() {
	}
	/**
	 * 取得well的偏移修正量
	 * @param wellIdx
	 * @return
	 */
	public float[] getCalibration(int wellIdx) {
		int row = wellIdx / COL_NUM;
		int col = wellIdx % COL_NUM;
		
		float[] calibValue = getCalibration(row,col);
		return calibValue;
	}
	/**
	 * 取得well的偏移修正量
	 * @param row
	 * @param col
	 * @return
	 */
	public float[] getCalibration(int row, int col) {
		float[] calibValue = new float[2];
		calibValue[0] = calibX/(COL_NUM-1)*col;
		calibValue[1] = calibY/(ROW_NUM-1)*row;
		return calibValue;
	}
	/**
	 * 取得H12的偏移量
	 * @return
	 */
	public float[] getCalibration() {
		float[] calibValue = new float[2];
		calibValue[0] = calibX;
		calibValue[1] = calibY;
		return calibValue;
	}
	/**
	 * 設定H12的偏移量
	 * @param x
	 * @param y
	 */
	public void setCalibration(float x, float y) {
		calibX = x;
		calibY = y;
	}
	
	/**
	 * 取得指定well相對於a1的位置
	 * <pre>
	 * Example:
	 * A1:0, A2:1,..., A12:11
	 * B1:12,B2:13,...,B12:23
	 * ...
	 * H1:84,B2:85,...,H12:95
	 * </pre>
	 * @param index
	 * @return
	 */
	public LocationInPlate getWell(int index) {
		int row = index / COL_NUM;
		int col = index % COL_NUM;
		
		float[] calibValue = getCalibration(row,col);
		//System.out.println("calib:" +calibValue[0]+","+calibValue[1]);
		
		// assume A1 at (0,0)
		LocationInPlate loc = new LocationInPlate();
		loc.setX( row * WELL_C2C_SPACING + calibValue[0]);
		loc.setY( col * WELL_C2C_SPACING + calibValue[1]);
		return loc;
	}
	/**
	 * well index to well name
	 * <pre>
	 * 0=>A1
	 * 1=>A2
	 * ...
	 * 95=>H12
	 * </pre>
	 * @param index
	 * @return
	 */
	public static String Index2Name(int index){
		
		int row = index / COL_NUM;
		int col = index % COL_NUM;
		
		char rowId = (char)('A' + row);
		String colId = String.valueOf(col+1);
			
		return String.format("%c%s", rowId, colId);
	}
	/**
	 * well name to well index
	 * <pre>
	 * A1 => 0
	 * A2 => 1
	 * ...
	 * H12 => 95
	 * </pre>
	 * @param name
	 * @return
	 */
	public static int Name2Index(String name) {
		
		char chRow = name.toUpperCase().charAt(0);
		String szCol = name.substring(1);
		int row = 0;
		int col = 0;
		try {
			row = (int)(chRow - 'A');		
			col = Integer.valueOf(szCol);
			if (row<0) return -1;
			if (row>7) return -1;
			if (col<1) return -1;
			if (col>12) return -1;
		} catch (Exception e) {
			return -1;
		}
				
		return row*COL_NUM + (col-1);
	}
}
