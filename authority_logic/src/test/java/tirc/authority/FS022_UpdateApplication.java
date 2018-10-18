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
public class FS022_UpdateApplication extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		TestUtil.createTestData(authModel);
	}
	
	@TestCaseInfo(input = "null object", expected="update fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		Application app = null ;
		authModel.update(app);
	}
	@TestCaseInfo(input = "empty application", expected="update fail and get RuntimeException")
	@Test(expected=RuntimeException.class)
	public void TC002() {
		authModel.update(new Application());
	}
	@TestCaseInfo(input = "application", expected="update application successfully" )
	@Test
	public void TC003() {
		Application app = authModel.findNodeByName("內部網站", Application.class );
		app.setName("test_內部網站");
		authModel.update(app);
		Application foundApp = authModel.findNodeByID(app.getID(), Application.class );
		assertThat( foundApp.getName(), is("test_內部網站") ) ;
	}
}
