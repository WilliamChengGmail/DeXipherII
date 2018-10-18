package tirc.ma.dexipher_model;

import javax.sql.DataSource;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.ImportResource;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.EnableScheduling;

import tirc.authority.AuthorityLogicConfig;

@EnableScheduling
@SpringBootApplication
@ComponentScan( basePackages = {"tirc"} )
//@ImportResource("classpath:dexipher-model-config.xml")

public class DexipherModelConfig
{
	public static void main(String[] args) {
		SpringApplication.run( AuthorityLogicConfig.class, args );
	}

}
