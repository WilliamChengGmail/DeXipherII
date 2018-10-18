package tirc.ma.modules.reader.bmb.intf;

import tirc.ma.modules.reader.bmb.ReaderBMBResponse;

/**
 * 
 * This class provide a <B>Response</B> object that will be trigger as the Motor Max Step Search Action Complete.<br><br>
 * 
 * This class is the response for request command <B>RBMotorSearchMaxStepReq</B>.  
 *
 *
 */
public class RBMotorSearchMaxStepResp extends ReaderBMBResponse {

	public boolean SearchStepDone = false;
	
	/**
	 * The constructor for this class need a parameter to initial the result of Max Step Search Action.
	 * 
	 * @param Status Set the result of Max Step Search Action
	 */
	public RBMotorSearchMaxStepResp(boolean Status) {
		this.SearchStepDone = Status;
	}
	
	/**
	 * This function provide to get the Max Step Search Action.
	 * 
	 * @return The result of Max Step Search Action
	 */
	public boolean getMaxStepSearchDone() {
		return SearchStepDone;
	}
}
