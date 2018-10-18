package tirc.tool.test_tool;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface TestCaseInfo {
	String desc() default "";
	String purpose() default "";
	String input() default "";
	String expected() default "";
}
