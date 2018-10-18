package tirc.ma.modules.reader.bmb.intf;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as get the response form platform.<br><br>
 * 
 * This response class will be trigger by <B>RBGetCalibrationDataReq</B>.
 *   
 * @see RBGetCalibrationDataReq
 */
public class RBGetCalibrationDataDone extends ReaderBMBResponse {

	//private String CalibrationData;
	private byte[] calibrationData;
	
	/**
	 * Set the calibration Data
	 * 
	 * @param Data Calibration Data
	 */
	public RBGetCalibrationDataDone(byte[] data) {
		calibrationData = data;
	}
	
	/**
	 * Get Calibration Data
	 * 
	 * @return Calibration Data
	 */
	public byte[] getCalibrationData() {
		return calibrationData;
	}
}
