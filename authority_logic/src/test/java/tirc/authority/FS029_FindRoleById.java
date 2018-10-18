package tirc.authority;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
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
public class FS029_FindRoleById extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {

	}
	
	@TestCaseInfo(input = "nonexistent role id", expected="find nothing")
	@Test
	public void TC001() {
		Role role = authModel.findNodeByID("123456", Role.class );
		assertThat( role, is(nullValue()));
	}
	@TestCaseInfo(input = "role id", expected="find role successully")
	@Test
	public void TC002() {
		Role role = new Role("Engineer");
		authModel.create(role);
		Role foundRole = authModel.findNodeByID(role.getID(), Role.class );
		assertThat( foundRole, is(notNullValue()) ) ;
	}
}