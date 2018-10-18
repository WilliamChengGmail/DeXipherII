package tirc.tool.test_tool;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
//@Target(ElementType.TYPE)
public @interface TestPlanInfo {
	public enum Type { FACTORY, RELIABILITY, PERFORMANCE, STRESS, UNIT, COMPONENT, SUBSYSTEM, SYSTEM }
	String id() ;
	String desc() ;
	Type type() ;
	String target_model() ;
	String target_code() ;
	String target_version() ;
	String productID() ;
	String testGroup() ;
	boolean upload() ;
}
