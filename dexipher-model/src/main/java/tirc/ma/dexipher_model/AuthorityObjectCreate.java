package tirc.ma.dexipher_model;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface AuthorityObjectCreate {
	String type() ;
	String identifier() default "getId" ;
}

