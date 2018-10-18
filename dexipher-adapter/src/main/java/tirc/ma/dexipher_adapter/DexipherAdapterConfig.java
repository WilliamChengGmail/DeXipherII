package tirc.ma.dexipher_adapter;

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

import tirc.authority.AuthorityLogicConfig;

@SpringBootApplication
@ComponentScan( basePackages = {"tirc"} )
@ImportResource("classpath:dexipher-adapter-config.xml")
public class DexipherAdapterConfig
{
	public static void main(String[] args) {
		SpringApplication.run( DexipherAdapterConfig.class, args );
	}

}
