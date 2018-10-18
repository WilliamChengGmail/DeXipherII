package tirc.ma.dexipher_model;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LoggerCreate {
	ELogType logType() default ELogType.OPERATION;
	ESourceType sourceType();
	EAction action() ;
	String identifier() default "getId" ;
	
}