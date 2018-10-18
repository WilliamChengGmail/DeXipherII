package tirc.tool.linker;

import javax.sql.DataSource;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.Primary;

@SpringBootApplication
@ComponentScan( basePackages = {"tirc"} )
@ImportResource("classpath:linker-config.xml")
//@ImportResource("classpath:MeshLinker-config.xml")如果這裡指定，那引用者也會有這些物件，所以統一讓引用的人定義（定義內容參考MeshLinker-test-config.xml)
public class LinkerLogicConfig {
	public static void main(String[] args) {
		SpringApplication.run( LinkerLogicConfig.class, args );
	}


}
