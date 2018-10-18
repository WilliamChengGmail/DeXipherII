package tirc.tool.test_tool;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestClassResult {
	private Class<?> testClass ;
	private Class<?> target ;
	private TestType testType ;
	private String targetPackage;
	private String javaVersion ;
	private String userName ;
	private String osName ;
	private String javaBits ;
	private LocalDateTime begin ;
	private LocalDateTime end ;
	private Map<String, String> sourceCodes ;
	private List<TestMethodResult> testMethodResults = new ArrayList<TestMethodResult>(20) ;
	public Class<?> getTestClass() {
		return testClass;
	}
	public void setTestClass(Class<?> testClass) {
		this.testClass = testClass;
	}
	public List<TestMethodResult> getTestMethodResults() {
		return testMethodResults;
	}
	public void addTestMethodResult( TestMethodResult testMethodResult ) {
		testMethodResults.add( testMethodResult ) ;
		if ( begin == null )
			begin = testMethodResult.getBegin() ;
		end = testMethodResult.getEnd() ;
	}
	public String toString() {
		return testClass.getName() + ", method count=" + testMethodResults.size() ;
	}
	public String getTargetPackage() {
		return targetPackage;
	}
	public void setTargetPackage(String targetPackage) {
		this.targetPackage = targetPackage;
	}
	public String getJavaVersion() {
		return javaVersion;
	}
	public void setJavaVersion(String javaVersion) {
		this.javaVersion = javaVersion;
	}
	public String getUserName() {
		return userName;
	}
	public void setUserName(String userName) {
		this.userName = userName;
	}
	public String getOsName() {
		return osName;
	}
	public void setOsName(String osName) {
		this.osName = osName;
	}
	public String getJavaBits() {
		return javaBits;
	}
	public void setJavaBits(String javaBits) {
		this.javaBits = javaBits;
	}
	public Map<String, String> getSourceCodes() {
		return sourceCodes;
	}
	public void setSourceCodes(Map<String, String> sourceCodes) {
		this.sourceCodes = sourceCodes;
	}
	public int passCount() {
		if ( testMethodResults == null )
			return 0 ;
		int count = 0 ;
		for( TestMethodResult tmr : testMethodResults ) {
			if ( tmr.isPassed() )
				count ++;
		}
		return count ;
	}
	public int errorCount() {
		if ( testMethodResults == null )
			return 0 ;
		return testMethodResults.size() - passCount() ;
	}
	public LocalDateTime getBegin() {
		return begin;
	}
	public LocalDateTime getEnd() {
		return end;
	}
	public Class<?> getTarget() {
		return target;
	}
	public void setTarget(Class<?> target) {
		this.target = target;
	}
	public TestType getTestType() {
		return testType;
	}
	public void setTestType(TestType testType) {
		this.testType = testType;
	}

}
