package tirc.ma.modules.reader.bmb.intf;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as the Platform Motor Move Complete.<br><br>
 * 
 * This response class will be trigger by each requests, such as <br>
 * <B>RBMotorGoA1HomeReq</B>,<br>
 * <B>RBMotorGoHomeReq</B>,<br>
 * <B>RBMotorGotoFromA1Req</B>,<br>
 * <B>RBMotorGotoFromHomeReq</B>,<br>
 * <B>RBMotorGotoUnitFormHomeReq</B>,<br>
 * <B>RBMotorGotoUnitFromA1Req</B>,<br>
 * <B>RBMotorMoveStepReq</B>,<br>  
 * <B>RBMotorMoveUnitReq</B>.<br>  
 *
 * @return No return value
 *
 */
public class RBMotorMoveDoneResp extends ReaderBMBResponse {

	private boolean MotorMoveDone = false;
	
	/**
	 * The constructor for this class need a parameter to initial the result of motor move action.
	 * 
	 * @param Status To set the result of motor move action.
	 */
	public RBMotorMoveDoneResp(boolean Status) {
		this.MotorMoveDone = Status;
	}
	
	/**
	 * The function provide to get the result of motor move action. 
	 * 
	 * @return the result of motor move action
	 */
	public boolean getMotorMoveDone() {
		return MotorMoveDone;
	}
}
