package tirc.authority;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import tirc.tool.linker.NotFoundException;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
@RunWith(SpringRunner.class)
@SpringBootTest
@TestPropertySource("classpath:test.properties")
@ContextConfiguration("classpath:authority-test-config.xml")
@TestReportInfo( target=tirc.authority.AuthorityModelImpl.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS019_UpdateUser extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;

	@TestCaseInfo(input = "null object", expected="update fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		User user = null ;
		authModel.update(user);
	}
	@TestCaseInfo(input = "a not existing user", expected="update fail and get NotFoundException")
	@Test(expected=NotFoundException.class)
	public void TC002() {
		User user = new User() ;
		user.setAccount("account");
		user.setDefaultDataRole("Power");
		authModel.update( user );
	}
	@TestCaseInfo(input = "user", expected="update user successfully" )
	@Test
	public void TC003() {
		User user = new User();
		user.setAccount("account");
		user.setDefaultDataRole("Manager");
		authModel.create(user);
		User foundUser = authModel.findNodeByID(user.getID(), User.class );
		assertThat( foundUser, is(notNullValue()) ) ;
		
		foundUser.setAccount("befoo");
		foundUser.setDefaultDataRole("User");
		foundUser.setEmail("befoo@lin");
		foundUser.setEnabled(false);
		foundUser.setName("Befoo Lin");
		foundUser.setPassword("password");
		foundUser.setUserName("Befoo Lin");
		
		authModel.update( foundUser ) ;
		User user2 = authModel.findNodeByID(foundUser.getID(), User.class ) ;
		Gson gson = new Gson() ;
		String json1 = gson.toJson(foundUser) ;
		String json2 = gson.toJson(user2) ;
		assertThat( json1, is(json2) ) ;
	}
}