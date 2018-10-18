package tirc.tool.test_tool;

import java.time.LocalDateTime;

public class TestMethodResult {
	private String testMethod ;
	private LocalDateTime begin ;
	private LocalDateTime end ;
	private boolean passed ;
	private String code ;
	private String log ;
	public String getTestMethod() {
		return testMethod;
	}
	public void setTestMethod(String testMethod) {
		this.testMethod = testMethod;
	}
	public LocalDateTime getBegin() {
		return begin;
	}
	public void setBegin(LocalDateTime begin) {
		this.begin = begin;
	}
	public LocalDateTime getEnd() {
		return end;
	}
	public void setEnd(LocalDateTime end) {
		this.end = end;
	}
	public boolean isPassed() {
		return passed;
	}
	public void setPassed(boolean passed) {
		this.passed = passed;
	}
	public String getCode() {
		return code;
	}
	public void setCode(String code) {
		this.code = code;
	}
	public String getLog() {
		return log;
	}
	public void setLog(String result) {
		this.log = result;
	}

}
