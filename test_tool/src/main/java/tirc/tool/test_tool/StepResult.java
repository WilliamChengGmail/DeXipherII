package tirc.tool.test_tool;

import java.util.HashMap;
import java.util.Map;

public class StepResult {
	private String case_id ;
	private String log_data ;
	private String condition ;
	private String status ;
	private Map<String, Object> parameters = new HashMap<String, Object>();
	private Map<String, Object> data = new HashMap<String, Object>();

	public void setParameter( String key, Object value ) {
		parameters.put(key, value) ;
	}

	public void setData( String key, Object value ) {
		data.put(key, value) ;
	}

	public void setExeStatus( String v ) {
		data.put("exeStatus", v) ;
	}

	public void setSpend_seconds( double seconds ) {
		data.put("spend_seconds", seconds ) ;
	}

	public void setErrorCode( String s) {
		data.put("errorCode", s) ;
	}

	public void setErrorMsg( String s ) {
		data.put("errorMsg", s) ;
	}

	public void setResult( Map<String, Object> result ) {
		data.put("result", result) ;
	}

	public String getLog_data() {
		return log_data;
	}

	public void setLog_data(String log_data) {
		this.log_data = log_data;
	}

	public String getCondition() {
		return condition;
	}

	public void setCondition(String condition) {
		this.condition = condition;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Map<String, Object> getParameters() {
		return parameters;
	}

	public void setParameters(Map<String, Object> parameters) {
		this.parameters = parameters;
	}

	public Map<String, Object> getData() {
		return data;
	}

	public void setData(Map<String, Object> data) {
		this.data = data;
	}

	public String getCase_id() {
		return case_id;
	}

	public void setCase_id(String case_id) {
		this.case_id = case_id;
	}
}
