package tirc.tool.test_tool;

public class TestStep {
	private String id ;
	private String caseId ;
	private int sn ;
	private String activity ;
	private String expectedResult ;
	private ResultStep resultStep ;
	public ResultStep getResultStep() {
		return resultStep;
	}
	public void setResultStep(ResultStep resultStep) {
		this.resultStep = resultStep;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getCaseId() {
		return caseId;
	}
	public void setCaseId(String caseId) {
		this.caseId = caseId;
	}
	public int getSn() {
		return sn;
	}
	public void setSn(int sn) {
		this.sn = sn;
	}
	public String getActivity() {
		return activity;
	}
	public void setActivity(String activity) {
		this.activity = activity;
	}
	public String getExpectedResult() {
		return expectedResult;
	}
	public void setExpectedResult(String expectedResult) {
		this.expectedResult = expectedResult;
	}
}
