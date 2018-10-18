package tirc.authority;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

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
public class FS036_FindUserByAccount extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		TestUtil.createTestData(authModel);
	}
	
	@TestCaseInfo(input = "a non-existing account", expected="return null")
	@Test
	public void TC001() {
		User user = authModel.findUserByAccount("123456");
		assertThat( user, is(nullValue()));
	}
	@TestCaseInfo(input = "an existing account", expected="find user successully")
	@Test
	public void TC002() {
		User user = new User();
		user.setAccount("account");
		user.setDefaultDataRole("Manager");
		authModel.create(user);
		User user2 = authModel.findUserByAccount("account");
		assertThat( user2, is(notNullValue()) ) ;
		Gson gson = new Gson() ;
		String json1 = gson.toJson(user) ;
		String json2 = gson.toJson(user2) ;
		assertThat( json1, is(json2) ) ;
	}
}
