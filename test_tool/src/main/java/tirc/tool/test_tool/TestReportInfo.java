package tirc.tool.test_tool;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
public @interface TestReportInfo {
	Class<?> target() ;
	TestType type() default TestType.Unit;
}
