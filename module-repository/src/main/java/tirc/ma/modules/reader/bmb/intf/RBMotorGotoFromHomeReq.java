package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to move the motor of platform to the <B>User Specified Location</B>.<br>
 * The coordinate of the location refers to the <B>Home coordinate system</B>.<br><br>
 * After the motor got to Home Location, the <B>RBMotorMoveDoneResp</B> response object will be trigger to<br>
 * access user that the motor action is complete. 
 *
 * @return No return value
 *
 */
public class RBMotorGotoFromHomeReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int MotorMoveLocation_X;
	private int MotorMoveLocation_Y;
	private int MotorMoveLocation_Z;
	
	/**
	 * The constructor function of RBMotorGotoFromHomeReq object.<br>
	 * There are three parameter to initial the location user want to move. 
	 * 
	 * @param X_Location The X-axi coordinate of location.
	 * @param Y_Location The Y-axi coordinate of location.
	 * @param Z_Location The Z-axi coordinate of location.
	 */
	public RBMotorGotoFromHomeReq(int X_Location, int Y_Location, int Z_Location) {
		this.MotorMoveLocation_X = X_Location;
		this.MotorMoveLocation_Y = Y_Location;
		this.MotorMoveLocation_Z = Z_Location;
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
	public int getMoveLocationX() {
		return MotorMoveLocation_X;
	}
	
	/**
	 * Read the setting value of Y-axi coordinate.
	 * 
	 * @return The Y-axi of location
	 */
	public int getMoveLocationY() {
		return MotorMoveLocation_Y;
	}
	
	/**
	 * Read the setting value of Z-axi coordinate.
	 * 
	 * @return The Z-axi of location
	 */
	public int getMoveLocationZ() {
		return MotorMoveLocation_Z;
	}
	
}
