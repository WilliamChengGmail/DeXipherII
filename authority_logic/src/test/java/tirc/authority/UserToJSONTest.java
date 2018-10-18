package tirc.authority;

import java.util.UUID;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import org.junit.runners.MethodSorters;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:authority-test-config.xml")
@TestPropertySource("classpath:test.properties")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class UserToJSONTest  {

	@Test
	public void TC001() {
		User user = new User() ;
		user.setID( UUID.randomUUID().toString() );
		user.setName("befoo");
		user.setAccount("befoolin");
		user.setEmail("befoo@gmail.com.tw");
		user.setPassword("tircpasswdfda123");
		if ( user.isCorrectPassword("tircpasswdfda123") ) {
			System.out.println("密碼正確");
		}

		Gson gson = new Gson() ;
		String json = gson.toJson( user ) ;
		User user2 = gson.fromJson(json, User.class ) ;
		System.out.println( json ) ;
		System.out.println( user );
		System.out.println( user2 );
	}


}
