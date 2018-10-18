package tirc.ma.modules.reader.bmb.intf;

import tirc.ma.modules.ModuleException;

/**
 * This <code>RBSystemException</code> class presents the exception of the reader bmb module.
 * 
 * 
 *
 */
public class RBSystemException extends ModuleException {
	
	/**
	 *  error definition
	 */
	public enum RBErrorType {
		/**
		 * Unknown error
		 */
		UNKNOWN_ERROR,
		/**
		 * Device not connected
		 */
		DEVICE_NOT_CONNECTED,
		/**
		 * Failed to execute the command
		 */
		EXECUTE_CMD_FAILED,
		/**
		 * Execute the command timeout
		 */
		EXECUTE_CMD_TIMEOUT,
		/**
		 * Incorrect response
		 */
		INCORRECT_RESPONSE,
		/**
		 * Lid is opened when executing a command. 
		 */
		LID_OPENED_EXCEPTION
	}
	
	private RBErrorType type = RBErrorType.UNKNOWN_ERROR;
	
	public RBSystemException(String message) {
		super(message);
	}
	
	public RBSystemException(RBErrorType type, String message) {
		super(message);
		this.type = type;
	}

	public RBErrorType getType() {
		return type;
	}

	public void setType(RBErrorType type) {
		this.type = type;
	}
	
}
