package tirc.tool.test_tool;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ResultProcedure {
	private String id ;
	private boolean passed ;
	private long createTS ;
	List<ResultStep> resultSteps = new ArrayList<ResultStep>() ;
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public boolean isPassed() {
		return passed;
	}
	public void setPassed(boolean passed) {
		this.passed = passed;
	}
	public long getCreateTS() {
		return createTS;
	}
	public void setCreateTS(long createTS) {
		this.createTS = createTS;
	}
	public List<ResultStep> getResultSteps() {
		return resultSteps;
	}
	public void setResultSteps(List<ResultStep> resultSteps) {
		this.resultSteps = resultSteps;
	}
}
