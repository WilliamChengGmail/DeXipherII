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
public class FS034_FindPrivilegeById extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
	}
	
	@TestCaseInfo(input = "nonexistent privilege id", expected="find nothing")
	@Test
	public void TC001() {
		Privilege privilege = authModel.findNodeByID("123456", Privilege.class );
		assertThat( privilege, is(nullValue()));
	}
	@TestCaseInfo(input = "privilege id", expected="find privilege successully")
	@Test
	public void TC002() {
		Program program = new Program("工作紀錄撰寫");
		authModel.create(program);
		Privilege privilege = new Privilege();
		privilege.setName("工作紀錄撰寫EDIT");
		authModel.create(privilege);
		Privilege foundPrivilege = authModel.findNodeByID(privilege.getID(), Privilege.class );
		assertThat( foundPrivilege, is(notNullValue()) ) ;
	}
}