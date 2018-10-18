package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to move <B>the Specified Number of Step</B> for the motor of platform.<br><br>
 * 
 * After the motor is stop, the <B>RBMotorMoveDoneResp</B> response object will be trigger to<br>
 * access user that the motor action is complete. 
 *
 * @return No return value
 *
 */
public class RBMotorMoveStepReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int MotorMoveLocation_X;
	private int MotorMoveLocation_Y;
	private int MotorMoveLocation_Z;
	
	/**
	 * The constructor need three parameters to set the move step for each motors.
	 * 
	 * @param MoveStep_X The move step for X-axi motor
	 * @param MoveStep_Y The move step for Y-axi motor
	 * @param MoveStep_Z The move step for Z-axi motor
	 */
	public RBMotorMoveStepReq(int MoveStep_X, int MoveStep_Y, int MoveStep_Z) {
		this.MotorMoveLocation_X = MoveStep_X;
		this.MotorMoveLocation_Y = MoveStep_Y;
		this.MotorMoveLocation_Z = MoveStep_Z;
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	
	/**
	 * The function provide to get the move step for X-axi motor
	 * 
	 * @return the move step for X-axi motor
	 */
	public int getMoveLocationX() {
		return MotorMoveLocation_X;
	}
	
	/**
	 * The function provide to get the move step for Y-axi motor
	 * 
	 * @return the move step for Y-axi motor
	 */
	public int getMoveLocationY() {
		return MotorMoveLocation_Y;
	}
	
	/**
	 * The function provide to get the move step for Z-axi motor
	 * 
	 * @return the move step for Z-axi motor
	 */
	public int getMoveLocationZ() {
		return MotorMoveLocation_Z;
	}
}
