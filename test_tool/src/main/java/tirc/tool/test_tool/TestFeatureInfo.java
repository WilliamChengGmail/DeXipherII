package tirc.tool.test_tool;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)

public @interface TestFeatureInfo {
	public enum Priority { URGENT, HIGH, MEDIUM, LOW }
	String id() default "";
	String desc() default "";
	String objective() default "";
	String description() default "";
	String approach() default "" ;
	String traceability() default "";
	Priority priority() default Priority.MEDIUM ;
}
