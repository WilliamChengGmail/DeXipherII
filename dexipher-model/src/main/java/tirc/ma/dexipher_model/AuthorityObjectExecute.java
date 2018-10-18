package tirc.ma.dexipher_model;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthorityObjectExecute {
	String type() ;
	EAction action();
	String identifier() default "getId" ;
}
