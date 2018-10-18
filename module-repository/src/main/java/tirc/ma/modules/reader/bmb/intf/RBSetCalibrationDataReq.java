package tirc.ma.modules.reader.bmb.intf;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * The <code>RBSetCalibrationDataReq</code> class presents a <B>request</B> command to write data into system.<br><br>
 * 
 * After action is completed, the <code>RBSetCalibrationDataDone</code> response object will return.<br>
 *
 * @see RBSetCalibrationDataDone
 * 
 */
public class RBSetCalibrationDataReq extends ReaderBMBRequest {

	//private String CalibrationData;
	private byte[] calibrationData; 
	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	public RBSetCalibrationDataReq() {
	}
	
	/**
	 * Set Calibration Data
	 * 
	 * @param value The Calibration Data
	 */
	/*
	public void setCalibrationData(String value) {
		CalibrationData = value;
	}
	*/
	
	public void setCalibrationData(byte[] data) {
		calibrationData = data;
	}
	
	/**
	 * Get Calibration Data
	 * 
	 * @return The Calibration Data
	 */
	public byte[] getCalibrationData() {
		//return CalibrationData;
		return calibrationData;
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	@Override
	public String toString() {
		AtomicInteger count = new AtomicInteger(0);
		StringBuilder sb = new StringBuilder();
		sb.append(this.getClass().getSimpleName());
		return sb.toString();
	}	
}
