package tirc.ma.reader;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("tirc.ma")
public class ReaderCoreApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReaderCoreApplication.class, args);
	}
}
