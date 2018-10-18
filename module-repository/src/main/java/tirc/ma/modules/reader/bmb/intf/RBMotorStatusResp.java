package tirc.ma.modules.reader.bmb.intf;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as get the response form platform.<br><br>
 * 
 * This response class will be trigger by <B>RBMotorStatusReq</B>.
 *
 * @return No return value
 *
 */
public class RBMotorStatusResp extends ReaderBMBResponse {
	
	private boolean MotorStatus_X;
	private boolean MotorStatus_Y;
	private boolean MotorStatus_Z;
	private boolean MotorStatus_S;
	private boolean MotorStatus_DC;
	
	/**
	 * The constructor for class need five parameters to set the result of motor status.
	 * 
	 * @param Status_X The motor status X-axi Motor 
	 * @param Status_Y The motor status Y-axi Motor 
	 * @param Status_Z The motor status Z-axi Motor 
	 * @param Status_S The motor status S-axi Motor 
	 * @param Status_DC The motor status DC-axi Motor 
	 */
	public RBMotorStatusResp(boolean Status_X, boolean Status_Y, boolean Status_Z,
			boolean Status_S, boolean Status_DC) 
	{
		this.MotorStatus_X 	= Status_X;
		this.MotorStatus_Y 	= Status_Y;
		this.MotorStatus_Z 	= Status_Z;
		this.MotorStatus_S 	= Status_S;
		this.MotorStatus_DC = Status_DC;
	}
	
	/**
	 * The function provide for get the Motor Status of X-axi Motor
	 * 
	 * @return the Motor Status of X-axi Motor
	 */
	public boolean getMotorStatusX() {
		return MotorStatus_X;
	}
	
	/**
	 * The function provide for get the Motor Status of Y-axi Motor
	 * 
	 * @return the Motor Status of Y-axi Motor
	 */
	public boolean getMotorStatusY() {
		return MotorStatus_Y;
	}
	
	/**
	 * The function provide for get the Motor Status of Z-axi Motor
	 * 
	 * @return the Motor Status of Z-axi Motor
	 */
	public boolean getMotorStatusZ() {
		return MotorStatus_Z;
	}
	
	/**
	 * The function provide for get the Motor Status of S-axi Motor
	 * 
	 * @return the Motor Status of S-axi Motor
	 */
	public boolean getMotorStatusS() {
		return MotorStatus_S;
	}
	
	/**
	 * The function provide for get the Motor Status of DC-axi Motor
	 * 
	 * @return the Motor Status of DC-axi Motor
	 */
	public boolean getMotorStatusDC() {
		return MotorStatus_DC;
	}
}
