package tirc.tool.test_tool;

import java.util.HashMap;
import java.util.Map;

import net.minidev.json.JSONStyle;
import net.minidev.json.JSONValue;

public class ProcedureResult {
	private String model_name ;
	private String module_name ;
	private String test_plan ;
	private String target_code ;
	private String plan_id ;
	private String feature_id ;
	private String procedure_id ;
	private Map<String, String> instance_attributes = new HashMap<String, String>();
	private Map<String, String> test_plan_attributes = new HashMap<String, String>();
	private Map<String, Object> test_result = new HashMap<String, Object>();

	/*
	 * 	    	TestResult tr = new TestResult();
	    	tr.setModel_name("pma1_v01");
	    	tr.setModule_name("A9MRD1001");
	    	tr.setTest_plan("TP01v01");
	    	tr.setTarget_code("A9MRD1001");
	    	tr.setPlan_id("TP01V01");
	    	tr.setFeature_id("TP100");
	    	tr.setProcedure_id("TP100");

	    	//tr.addInstance_attributes("sn","A9MRD1001_1");

	    	tr.setTestGroup("Factory Test");
	    	tr.setTestType( "FUNCTION ");
	    	tr.setTester("Befoo");

	    	StepResult sr = new StepResult();
	    	tr.addTest_result("1", sr);

	    	Map<String, Object>parameters = new HashMap<String, Object>() ;
	    	parameters.put("paramLed1", "2") ;
	    	parameters.put("paramLed2", "2") ;
	    	sr.setStatus("pass");
	    	sr.setParameters(parameters);
	    	sr.setExeStatus("processed");
	    	sr.setSpend_seconds(0.056);
	    	sr.setErrorCode("0x08");
	    	sr.setErrorMsg("this is error msg");
	    	Map<String, Object> result = new HashMap<String, Object>() ;
	    	result.put("value", 689) ;
	    	result.put("ver", "0.0.1") ;
	    	sr.setResult( result );

	    	String json2 = JSONValue.toJSONString(tr, JSONStyle.NO_COMPRESS);
	    	System.out.println( json2 ) ;
	 */
	public void setTestGroup( String group ) {
		test_plan_attributes.put("test_group", "Factory Test") ;
	}

	public void setTestType( String type ) {
		test_plan_attributes.put("test_type", type ) ;
	}

	public void setTester( String tester ) {
		test_plan_attributes.put("tester", tester) ;
	}

	public String getTest_plan() {
		return test_plan;
	}
	public void setTest_plan(String test_plan) {
		this.test_plan = test_plan;
	}
	public String getTarget_code() {
		return target_code;
	}
	public void setTarget_code(String target_code) {
		this.target_code = target_code;
	}
	public String getPlan_id() {
		return plan_id;
	}
	public void setPlan_id(String plan_id) {
		this.plan_id = plan_id;
	}
	public String getFeature_id() {
		return feature_id;
	}
	public void setFeature_id(String feature_id) {
		this.feature_id = feature_id;
	}
	public String getProcedure_id() {
		return procedure_id;
	}
	public void setProcedure_id(String procedure_id) {
		this.procedure_id = procedure_id;
	}
	public Map<String, String> getInstance_attributes() {
		return instance_attributes;
	}
	public void addInstance_attributes( String k, String v) {
		this.instance_attributes.put(k, v) ;
	}

	public void setInstance_attributes(Map<String, String> instance_attributes) {
		this.instance_attributes = instance_attributes;
	}
	public Map<String, String> getTest_plan_attributes() {
		return test_plan_attributes;
	}
	public void setTest_plan_attributes(Map<String, String> test_plan_attributes) {
		this.test_plan_attributes = test_plan_attributes;
	}
	public Map<String, Object> getTest_result() {
		return test_result;
	}
	public void addTest_result( String stepIdx, StepResult sr ) {
		this.test_result.put( stepIdx, sr ) ;
	}
	public void setTest_result(Map<String, Object> test_result) {
		this.test_result = test_result;
	}
	public String getModel_name() {
		return model_name;
	}
	public void setModel_name(String model_name) {
		this.model_name = model_name;
	}
	public String getModule_name() {
		return module_name;
	}
	public void setModule_name(String module_name) {
		this.module_name = module_name;
	}
}
