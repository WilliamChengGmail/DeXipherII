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
public class FS021_UpdateRole extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		TestUtil.createTestData(authModel);
	}
	
	@TestCaseInfo(input = "null object", expected="update fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		Role role = null ;
		authModel.update(role);
	}
	@TestCaseInfo(input = "role", expected="update role successfully" )
	@Test
	public void TC002() {
		Role role = authModel.findNodeByName("Engineer", Role.class );
		role.setName("test_Engineer");
		authModel.update(role);
		Role foundRole = authModel.findNodeByID(role.getID(), Role.class );
		assertThat( foundRole.getName(), is("test_Engineer") ) ;
	}
}
