package tirc.ma.reader;

import java.nio.ByteBuffer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 *	校正參數 
 */
public class CalibrationParameter {
	
	private static final Logger logger = LoggerFactory.getLogger(CalibrationParameter.class);
	
	private double slope;
	private double intercept;
	private long   timestamp;
	
	public CalibrationParameter() {			
	}
	
	public CalibrationParameter(double slope, double intercept, long timestamp) {
		this.slope = slope;
		this.intercept = intercept;
		this.timestamp = timestamp;
	}
	/**
	 * 取得校正斜率
	 * @return
	 */
	public double getSlope() {
		return slope;
	}
	public void setSlope(double slope) {
		this.slope = slope;
	}
	/**
	 * 取得校正截距
	 * @return
	 */
	public double getIntercept() {
		return intercept;
	}
	public void setIntercept(double intercept) {
		this.intercept = intercept;
	}
	/**
	 * 取得校正時間
	 * @return
	 */
	public long getTimestamp() {
		return timestamp;
	}
	public void setTimestamp(long timestamp) {
		this.timestamp = timestamp;
	}
	/**
	 * 取得校正值
	 * @param value 未校正的數值
	 * @return
	 */
	public double calibrate(double value) { 
		if (0==slope) {
			logger.error("invalid calibration parameter, return the original value.");
			return value;
		}
		return Math.ceil(value * slope + (int)intercept);
	}
	/**
	 * 將byte陣列轉換為校正參數
	 * @param data
	 * @return
	 */
	public static CalibrationParameter parse(byte[] data) {
		try {
			byte[] calibBytes = data;
			logger.info("calib data length:"+calibBytes.length);
			byte[] slopeBytes = new byte[8];
			byte[] interceptBytes = new byte[8];
			byte[] timeBytes = new byte[8];
			
			int offset = 0;
			System.arraycopy(calibBytes, 0, slopeBytes, 0, slopeBytes.length);
			offset += slopeBytes.length;
			System.arraycopy(calibBytes, offset, interceptBytes,0, interceptBytes.length);
			offset += interceptBytes.length;
			System.arraycopy(calibBytes, offset, timeBytes, 0, timeBytes.length);
			
			double slope = ByteBuffer.wrap(slopeBytes).getDouble();
	
			double intercept = ByteBuffer.wrap(interceptBytes).getDouble();
	
			long timestamp = ByteBuffer.wrap(timeBytes).getLong();
			
			logger.info("calib param - slope:{}, intercept:{}, timestamp:{}", slope, intercept, timestamp);
			
			return new CalibrationParameter(slope, intercept, timestamp);
			
		} catch (Exception ex) {
			//fix issue - no initial value
			logger.error("failed to convert calib parameter, use default(slope:1, intercept:0)", ex);
		}
		return new CalibrationParameter(1,0,0);
		
	}
	
}