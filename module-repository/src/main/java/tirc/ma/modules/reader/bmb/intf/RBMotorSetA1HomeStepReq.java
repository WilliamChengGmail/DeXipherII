package tirc.ma.modules.reader.bmb.intf;

import java.util.function.Function;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleRequest;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.ReaderBMBRequest;

/**
 * 
 * This class provide a <B>request</B> command to set the <B>A1 Home Location</B> to the platform.<br><br>
 * 
 * After the action is over, the <B>RBMotorSetA1HomeStepResp</B> response object will be trigger.<br>
 *
 * @return No return value
 *
 */
public class RBMotorSetA1HomeStepReq extends ReaderBMBRequest {

	public static Function<ModuleRequest,Observable<ModuleResponse>> executeMethod = null;
	
	private int A1Position_X = 0;
	private int A1Position_Y = 0;
	private int A1Position_Z = 0;
	
	/**
	 * The Constructor for this class need three parameters to initial the setting value of A1 Location.
	 * 
	 * @param A1Pos_X X-axi Location of A1 Location 
	 * @param A1Pos_Y Y-axi Location of A1 Location 
	 * @param A1Pos_Z Z-axi Location of A1 Location 
	 */
	public RBMotorSetA1HomeStepReq(int A1Pos_X, int A1Pos_Y, int A1Pos_Z) {
		this.A1Position_X = A1Pos_X;
		this.A1Position_Y = A1Pos_Y;
		this.A1Position_Z = A1Pos_Z;
	}
	
	@Override
	public Function<ModuleRequest, Observable<ModuleResponse>> getExecuteMethod() {
		return executeMethod;
	}
	
	/**
	 * The function provide to get the setting of X-axi A1 Location
	 * 
	 * @return the setting of X-axi A1 Location
	 */
	public int getA1PositionX() {
		return A1Position_X;
	}
	
	/**
	 * The function provide to get the setting of Y-axi A1 Location
	 * 
	 * @return the setting of Y-axi A1 Location
	 */
	public int getA1PositionY() {
		return A1Position_Y;
	}
	
	/**
	 * The function provide to get the setting of Z-axi A1 Location
	 * 
	 * @return the setting of Z-axi A1 Location
	 */
	public int getA1PositionZ() {
		return A1Position_Z;
	}
	
}
