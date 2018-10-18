package tirc.ma.modules.reader.bmb.intf;

import java.util.HashMap;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as the Sensor Status obtain form platform.<br><br>
 * 
 * This response class will be trigger by <B>RBMotorGetSensorStatusReq</B>. <br>
 * Class provide a type list to get or set information, and the list item as following: <br>
 *  HomeSensor_X,<br>
 *	HomeSensor_Y,<br>
 *	HomeSensor_Z,<br>
 *	HomeSensor_S,<br>
 *	HomeSensor_DC,<br>
 *	EndSensor_X,<br>
 *	EndSensor_Y,<br>
 *	EndSensor_Z,<br>
 *	EndSensor_S,<br>
 *	EndSensor_DC<br>
 *
 * @return No return value
 *
 */
public class RBMotorSensorStatusResp extends ReaderBMBResponse {

	public enum Type {
		HomeSensor_X,
		HomeSensor_Y,
		HomeSensor_Z,
		HomeSensor_S,
		HomeSensor_DC,
		EndSensor_X,
		EndSensor_Y,
		EndSensor_Z,
		EndSensor_S,
		EndSensor_DC,
	}
	
	private HashMap<Type, Boolean> values = new HashMap<Type, Boolean>();
	
	public RBMotorSensorStatusResp() {
		
	}
	
	/**
	 * The function provide for get the specified type information 
	 * 
	 * @param type the type of information that user want to get. 
	 * @return the type information that user want to get
	 */
	public Boolean getValue(Type type) {
		Boolean v =  values.get(type);
		return v;
	}
	
	/**
	 * The function provide for set the specified type information 
	 * 
	 * @param type the type of information that user want to set. 
	 * @param v the value user want to set
	 */
	public void putValue(Type type, Boolean v) {
		values.put(type, v);
	}
	
	/**
	 * Get the all information Hash Map
	 * 
	 * @return the hashMap about all information that have set. 
	 */
	public HashMap<Type, Boolean> getValues() {
		return values;
	}
}
