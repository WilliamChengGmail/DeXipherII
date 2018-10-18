package tirc.ma.dexipher_model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import org.junit.Test;
import org.junit.runner.RunWith;

@SpringBootTest
@RunWith(SpringRunner.class)
@TestPropertySource("classpath:test.properties")
@Transactional
public class GeneralTest {
	private static Logger logger = LoggerFactory.getLogger( GeneralTest.class ) ;

	@Test
	public void loadModelTest() {
		Gson gson = new Gson() ;
		User user = new User() ;
		user.setID("bu2");
		user.setAccount("bu2");
		user.setUserName("a user 2");
		user.setPassword("test");
		user.setDefaultDataRole("B");
		user.getGrantedDataRoles().add("dd" );

		System.out.println( gson.toJson(user) );

	}

	@Test
	public void test() {
		String s = "hello" ;
		String b = s ;
		System.out.println( s.toString() + " " + b.toString() ) ;
		s = "abc" ;
		System.out.println( s.toString() + " " + b.toString() ) ;
	}


}
