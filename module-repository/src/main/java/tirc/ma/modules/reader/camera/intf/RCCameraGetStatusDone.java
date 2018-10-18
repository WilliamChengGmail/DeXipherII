package tirc.ma.modules.reader.camera.intf;

import java.util.HashMap;
import java.util.Map;

import tirc.ma.modules.reader.camera.ReaderCameraResponse;

/**
 * 
 * The <code>RCCameraGetStatusDone</code> class represents the response of <code>RCCameraGetStatusReq</code>.
 * 
 * @see RCCameraGetStatusReq
 *
 */
public class RCCameraGetStatusDone extends ReaderCameraResponse {

	/**
	 * Camera status type definition 
	 */
	public enum Type {
		/**
		 * Camera service is online or not. (TRUE:online, FALSE:offline)
		 */
		CAMERA_ONLINE;     //Boolean (TRUE:online, FALSE:offline)
	}
	
	private Map<Type, Object> statusMap = new HashMap<Type, Object>();

	public RCCameraGetStatusDone() {
	}
	
	/**
	 * Get the value of the specified type
	 * @param type the specified type
	 * @return the value of the specified type
	 */
	@SuppressWarnings("unchecked")
	public <T> T getStatus(Type type) {
	    return (T) statusMap.get(type);
	}
		
	/*
	public Object getStatus(Type type) {
		return statusMap.get(type);
	}
	 */
	public void putStatus(Type type, Object o) {
		statusMap.put(type, o);
	}
	
	public Map<Type, Object> getAllStatus() {
		return statusMap;
	}
	
}
