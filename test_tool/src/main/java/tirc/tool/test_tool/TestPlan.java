package tirc.tool.test_tool;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TestPlan {
	public TestPlan() {
	}

	private String id ;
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
	public List<TestFeature> getTestFeatures() {
		return testFeatures;
	}
	public void setTestFeatures(List<TestFeature> testFeatures) {
		this.testFeatures = testFeatures;
	}
	public TestFeature findTestFeature( String featureId ) {
		for( TestFeature testFeature : testFeatures ) {
			if ( testFeature.getFeatureId().equals(featureId) ) {
				return testFeature ;
			}
		}
		return null;
	}
	private String planId ;
	private String planDesc ;
	private String testType ;
	public String getTestGroup() {
		return testGroup;
	}
	public void setTestGroup(String testGroup) {
		this.testGroup = testGroup;
	}
	public String getProductID() {
		return productID;
	}
	public void setProductID(String productID) {
		this.productID = productID;
	}

	private String testGroup ;
	private String productID ;
	private String targetModel ;
	private String targetCode ;
	private String targetVersion ;
	private long createTS ;
	private List<TestFeature> testFeatures = new ArrayList<TestFeature>() ;
	public String getPlanId() {
		return planId;
	}
	public void setPlanId(String planId) {
		this.planId = planId;
	}
	public String getPlanDesc() {
		return planDesc;
	}
	public void setPlanDesc(String planDesc) {
		this.planDesc = planDesc;
	}
	public String getTestType() {
		return testType;
	}
	public void setTestType(String testType) {
		this.testType = testType;
	}
	public String getTargetModel() {
		return targetModel;
	}
	public void setTargetModel(String targetModel) {
		this.targetModel = targetModel;
	}
	public String getTargetCode() {
		return targetCode;
	}
	public void setTargetCode(String targetCode) {
		this.targetCode = targetCode;
	}
	public String getTargetVersion() {
		return targetVersion;
	}
	public void setTargetVersion(String targetVersion) {
		this.targetVersion = targetVersion;
	}
}
