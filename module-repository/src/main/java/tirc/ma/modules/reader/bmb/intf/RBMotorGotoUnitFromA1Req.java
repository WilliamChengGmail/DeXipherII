package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to move the motor of platform to the <B>User Specified Location</B>.<br>
 * The coordinate of the location refers to the <B>A1 Home coordinate system</B> and the unit of location is <B>Micrometre</B>.<br><br>
 * After the motor got to Home Location, the <B>RBMotorMoveDoneResp</B> response object will be trigger to<br>
 * access user that the motor action is complete. 
 *
 * @return No return value
 *
 */
public class RBMotorGotoUnitFromA1Req extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private float MotorMoveLocation_X;
	private float MotorMoveLocation_Y;
	private float MotorMoveLocation_Z;
	
	/**
	 * The constructor function of RBMotorGotoUnitFromA1Req object.<br>
	 * There are three parameter to initial the location user want to move. 
	 * 
	 * @param MoveStep_X The X-axi coordinate of location.
	 * @param MoveStep_Y The Y-axi coordinate of location.
	 * @param MoveStep_Z The Z-axi coordinate of location.
	 */
	public RBMotorGotoUnitFromA1Req(float MoveStep_X, float MoveStep_Y, float MoveStep_Z) {
		this.MotorMoveLocation_X = MoveStep_X;
		this.MotorMoveLocation_Y = MoveStep_Y;
		this.MotorMoveLocation_Z = MoveStep_Z;
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}

	/**
	 * Read the setting value of X-axi coordinate.
	 * 
	 * @return The X-axi of location
	 */
	public float getMoveLocationX() {
		return MotorMoveLocation_X;
	}
	
	/**
	 * Read the setting value of Y-axi coordinate.
	 * 
	 * @return The Y-axi of location
	 */
	public float getMoveLocationY() {
		return MotorMoveLocation_Y;
	}
	 
	/**
	 * Read the setting value of Z-axi coordinate.
	 * 
	 * @return The Z-axi of location
	 */
	public float getMoveLocationZ() {
		return MotorMoveLocation_Z;
	}
}
