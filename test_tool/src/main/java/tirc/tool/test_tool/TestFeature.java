package tirc.tool.test_tool;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TestFeature {
	private String id ;
	private String featureId ;
	private String featureDesc ;
	private String objective ;
	private String description ;
	private String approach ;
	private String traceability ;
	private long createTS ;
	private List<TestCase> testCases = new ArrayList<TestCase>();
	private List<TestProcedure> testProcedures = new ArrayList<TestProcedure>();
	public TestCase findTestCase( String caseId ) {
		for( TestCase testCase : testCases ) {
			if ( testCase.getCaseId().equals(caseId))
				return testCase ;
		}
		return null;
	}
	public TestProcedure findTestProcedure( String procedureId ) {
		for( TestProcedure testProceture : testProcedures ) {
			if ( testProceture.getProcedureId().equals(procedureId) )
				return testProceture ;
		}
		return null;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
	public String getObjective() {
		return objective;
	}
	public void setObjective(String objective) {
		this.objective = objective;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getApproach() {
		return approach;
	}
	public void setApproach(String approach) {
		this.approach = approach;
	}
	public String getTraceability() {
		return traceability;
	}
	public void setTraceability(String traceability) {
		this.traceability = traceability;
	}
	public long getCreateTS() {
		return createTS;
	}
	public void setCreateTS(long createTS) {
		this.createTS = createTS;
	}
	public List<TestProcedure> getTestProcedures() {
		return testProcedures;
	}
	public void setTestProcedures(List<TestProcedure> testProcedures) {
		this.testProcedures = testProcedures;
	}
	public String getFeatureId() {
		return featureId;
	}
	public void setFeatureId(String featureId) {
		this.featureId = featureId;
	}
	public String getFeatureDesc() {
		return featureDesc;
	}
	public void setFeatureDesc(String featureDesc) {
		this.featureDesc = featureDesc;
	}
	public List<TestCase> getTestCases() {
		return testCases;
	}
	public void setTestCases(List<TestCase> testCases) {
		this.testCases = testCases;
	}
}
