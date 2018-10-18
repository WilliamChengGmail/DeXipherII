package tirc.authority;

import javax.sql.DataSource;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.Primary;

@SpringBootApplication
@ComponentScan( basePackages = {"tirc"} )
//@ImportResource("classpath:authority-spring-config.xml")由於是基礎元件與DB相關，由引用者設定
public class AuthorityLogicConfig {
	public static void main(String[] args) {
		SpringApplication.run( AuthorityLogicConfig.class, args );
	}

}
