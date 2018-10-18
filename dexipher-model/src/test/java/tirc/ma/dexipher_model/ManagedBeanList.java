package tirc.ma.dexipher_model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@ContextConfiguration(locations="classpath:dexipher-model-test-config.xml",classes=DexipherModelConfig.class)
@TestPropertySource("classpath:test.properties")

public class ManagedBeanList {
	private static Logger logger = LoggerFactory.getLogger( ManagedBeanList.class ) ;
	@Autowired private ApplicationContext appContext;

	@Test
	public void test1()
    {
    	logger.info("===================== test1 ========================");
    	String[] names = appContext.getBeanDefinitionNames() ;
    	for( String s : names ) {
    		System.out.println(s);
    	}
    }

}
