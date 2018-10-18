package tirc.tool.test_tool;

import java.time.LocalDateTime;

public class TestCase {
	private String id ;
	private String caseId ;
	private String caseDesc ;
	private String purpose ;
	private String preconditions ;
	private String input ;
	private String expectedResult ;
	private long createTS ;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public long getCreateTS() {
		return createTS;
	}
	public void setCreateTS(long createTS) {
		this.createTS = createTS;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public String getCaseDesc() {
		return caseDesc;
	}
	public void setCaseDesc(String caseDesc) {
		this.caseDesc = caseDesc;
	}
	public String getPurpose() {
		return purpose;
	}
	public void setPurpose(String purpose) {
		this.purpose = purpose;
	}
	public String getPreconditions() {
		return preconditions;
	}
	public void setPreconditions(String preconditions) {
		this.preconditions = preconditions;
	}
	public String getInput() {
		return input;
	}
	public void setInput(String input) {
		this.input = input;
	}
	public String getExpectedResult() {
		return expectedResult;
	}
	public void setExpectedResult(String expectedResult) {
		this.expectedResult = expectedResult;
	}
}
