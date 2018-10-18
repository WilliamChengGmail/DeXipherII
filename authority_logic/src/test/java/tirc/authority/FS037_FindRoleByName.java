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
public class FS037_FindRoleByName extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
	}
	
	@TestCaseInfo(input = "a non-existing role name", expected="return null")
	@Test
	public void TC001() {
		Role role = authModel.findNodeByName("123456", Role.class );
		assertThat( role, is(nullValue()));
	}
	@TestCaseInfo(input = "an existing role name", expected="find role successully")
	@Test
	public void TC002() {
		Role role = new Role("myRole") ;
		authModel.create(role);
		Role role2 = authModel.findNodeByName("myRole", Role.class );
		assertThat( role2.getName(), is(role.getName() ) ) ;
	}
}
