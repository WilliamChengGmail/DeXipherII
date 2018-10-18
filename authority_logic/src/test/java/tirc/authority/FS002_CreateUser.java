package tirc.authority;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import javax.annotation.Resource;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.tool.linker.DuplicateException;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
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
public class FS002_CreateUser extends TestMethodCollector {

	@Resource private AuthorityModel authModel ;
	@Before
	public void setUp() throws Exception {
		authModel.refresh();
	}

	@TestCaseInfo(input = "null object", expected="create fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		User user = null ;
		authModel.create(user);
	}
	@TestCaseInfo(input = "empty user", expected="create fail and get RuntimeException")
	@Test(expected=RuntimeException.class)
	public void TC002() {
		authModel.create(new User());
	}
	@TestCaseInfo(input = "an user", expected="create a user" )
	@Test
	public void TC003() {
		User user = new User();
		user.setAccount("account");
		user.setDefaultDataRole("Manager");
		authModel.create(user);
		User foundUser = authModel.findNodeByID(user.getID(), User.class );
		assertThat( foundUser, is(notNullValue()) ) ;
	}
	@TestCaseInfo(input = "an user", expected="create fail and get DuplicateException" )
	@Test(expected=DuplicateException.class)
	public void TC004() {
		User user = new User();
		user.setAccount("account");
		user.setDefaultDataRole("Manager");
		authModel.create(user);
		authModel.create(user);
	}
}
