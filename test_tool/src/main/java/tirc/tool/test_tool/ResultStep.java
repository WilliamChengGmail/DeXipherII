package tirc.tool.test_tool;

import java.time.LocalDateTime;

public class ResultStep {
	private String id ;
	private String inputData ;
	private String outputData ;
	private String logData ;
	private String testCondition ;
	private boolean passed ;
	private String msg ;
	private long spendMS ;
	private long createTS ;
	public String getId() {
		return id;
	}
	public long getSpendMS() {
		return spendMS;
	}
	public void setSpendMS(long spendMS) {
		this.spendMS = spendMS;
	}
	public long getCreateTS() {
		return createTS;
	}
	public void setCreateTS(long createTS) {
		this.createTS = createTS;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getInputData() {
		return inputData;
	}
	public void setInputData(String inputData) {
		this.inputData = inputData;
	}
	public String getOutputData() {
		return outputData;
	}
	public void setOutputData(String outputData) {
		this.outputData = outputData;
	}
	public String getLogData() {
		return logData;
	}
	public void setLogData(String logData) {
		this.logData = logData;
	}
	public String getTestCondition() {
		return testCondition;
	}
	public void setTestCondition(String testCondition) {
		this.testCondition = testCondition;
	}
	public boolean isPassed() {
		return passed;
	}
	public void setPassed(boolean passed) {
		this.passed = passed;
	}
	public String getMsg() {
		return msg;
	}
	public void setMsg(String msg) {
		this.msg = msg;
	}
}
