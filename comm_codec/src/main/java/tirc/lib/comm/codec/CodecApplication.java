package tirc.lib.comm.codec;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
//@ComponentScan( basePackages = {"tirc.lib.comm.codec"} )

public class CodecApplication {

	public static void main(String[] args) {
		SpringApplication.run(CodecApplication.class, args);
	}
}
