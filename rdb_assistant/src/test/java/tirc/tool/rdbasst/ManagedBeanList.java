package tirc.tool.rdbasst;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;
import org.junit.Test;
import org.junit.runner.RunWith;

import javax.annotation.*;
@SpringBootTest
@RunWith(SpringRunner.class)
@TestPropertySource(locations="classpath:test.properties")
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
