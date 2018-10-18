package tirc.ma.modules.reader.bmb.intf;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as the Platform Homing Action Complete.<br><br>
 * 
 * This class is the response for request command <B>RBMotorHomingReq</B>.  
 *
 * @return No return value
 *
 */
public class RBMotorHomingDoneResp extends ReaderBMBResponse {

	private boolean MotorHomingDone = false;
	
	/**
	 * The constructor for this class need a parameter to initial the result of homing action.
	 * 
	 * @param Status Set the result of homing action
	 */
	public RBMotorHomingDoneResp(boolean Status) {
		this.MotorHomingDone = Status;
	}
	
	
	/**
	 * This function provide to get the homing result.
	 * 
	 * @return The result of homing action
	 */
	public boolean getMotorHomingDone() {
		return MotorHomingDone;
	}
	
}
