package tirc.ma.modules;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class ModuleRepositoryApplication {

	public static void main(String[] args) {
		ApplicationContext ctx =  SpringApplication.run(ModuleRepositoryApplication.class, args);
			
		ModuleManager mm = (ModuleManager)ctx.getBean("moduleManager");	
		mm.init();
	}
}
