package tirc.ma.dexipher_server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ImportResource;
import org.springframework.scheduling.annotation.EnableScheduling;

import tirc.ma.dexipher_config.ServerSettings;
import tirc.ma.dexipher_config.VersionInfo;


@EnableScheduling
@SpringBootApplication
@ComponentScan( basePackages = {"tirc"} )
@ImportResource("classpath:dexipher-server-config.xml")
public class App
{	
    private static final Logger logger = LoggerFactory.getLogger(App.class);
    
	public App() {
		try {
			ServerSettings setting = ServerSettings.getInstance();

			VersionInfo verInfo = VersionInfo.getInstance();
			logger.info(verInfo.toString());
		} catch (Exception ex) {
			logger.error(ex.getMessage(), ex);
		}
		
	}
	
	public static void main(String[] args) {			
				
		SpringApplication.run(App.class, args);
				
	}
    
//    @Bean
//    public Filter authorityFilter() {
//    	AuthorityFilter authorityFilter = new AuthorityFilter() ;
//    	return authorityFilter ;
//    }
//	@Bean
//	public ByteArrayHttpMessageConverter byteArrayHttpMessageConverter() {
//	    ByteArrayHttpMessageConverter arrayHttpMessageConverter = new ByteArrayHttpMessageConverter();
//	    arrayHttpMessageConverter.setSupportedMediaTypes(getSupportedMediaTypes());
//	    return arrayHttpMessageConverter;
//	}
//
//private List<MediaType> getSupportedMediaTypes() {
//    List<MediaType> list = new ArrayList<MediaType>();
//    list.add(MediaType.IMAGE_JPEG);
//    list.add(MediaType.IMAGE_PNG);
//    list.add(MediaType.APPLICATION_OCTET_STREAM);
//    return list;
//}
}