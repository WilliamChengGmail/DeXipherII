package tirc.ma.modules.reader.bmb.intf;

import java.util.HashMap;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as get the response form platform.<br><br>
 * 
 * This response class will be trigger by each requests, such as <br>
 * <B>RBMotorGetCurStepReq</B>,<br>
 * <B>RBMotorGetMaxStepReq</B>,<br>
 * <B>RBMotorGetA1HomeStepReq</B>.<br><br>
 *   
 * Class provide a type list to get or set information, and the list item as following: <br>
 *  A1Home_X,<br>
 *  A1Home_Y,<br>
 *  A1Home_Z,<br>
 *  MotorMaxStep_X,<br>
 *  MotorMaxStep_Y,<br>
 *  MotorMaxStep_Z,<br>
 *  CurPos_X_fromHome,<br>
 *  CurPos_Y_fromHome,<br>
 *  CurPos_Z_fromHome.<br>
 * 
 * @return No return value
 *
 */
public class RBMotorStepInfoResp extends ReaderBMBResponse {

	public enum Type {
		A1Home_X,
		A1Home_Y,
		A1Home_Z,
		MotorMaxStep_X,
		MotorMaxStep_Y,
		MotorMaxStep_Z,
		CurPos_X_fromHome,
		CurPos_Y_fromHome,
		CurPos_Z_fromHome,
	}
	
	private HashMap<Type, Integer> values = new HashMap<Type, Integer>();
	
	public RBMotorStepInfoResp() {
		
	} 
	
	/**
	 * The function provide for get the specified type information 
	 * 
	 * @param type the type of information that user want to get. 
	 * @return the type information that user want to get
	 */
	public Integer getValue(Type type) {
		Integer v =  values.get(type);
		return v;
	}
	
	/**
	 * The function provide for set the specified type information 
	 * 
	 * @param type the type of information that user want to set. 
	 * @param v the value user want to set
	 */
	public void putValue(Type type, Integer v) {
		values.put(type, v);
	}
	
	/**
	 * Get the all information Hash Map
	 * 
	 * @return the hashMap about all information that have set. 
	 */
	public HashMap<Type, Integer> getValues() {
		return values;
	}
}
