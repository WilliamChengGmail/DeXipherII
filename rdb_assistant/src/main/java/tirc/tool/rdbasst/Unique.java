package tirc.tool.rdbasst;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Unique {
	String key() ;
}

