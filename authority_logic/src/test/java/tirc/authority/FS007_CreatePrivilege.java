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

import tirc.tool.linker.DuplicateException;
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
public class FS007_CreatePrivilege extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;
	@Before
	public void setUp() throws Exception {
		authModel.refresh();
	}

	@TestCaseInfo(input = "null object", expected="create fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		Program p = null ;
		authModel.create(p);
	}

	@TestCaseInfo(input = "empty privilege", expected="create fail and get RuntimeException")
	@Test(expected=RuntimeException.class)
	public void TC002() {
		Privilege p = new Privilege();
		authModel.create(p);
	}

	@TestCaseInfo(input = "an privilege", expected="create a privilege" )
	@Test
	public void TC003() {
		Privilege privilege = new Privilege();
		privilege.setName("工作紀錄撰寫EDIT");
		authModel.create(privilege);
		Privilege foundPrivilege = authModel.findNodeByID(privilege.getID(), Privilege.class );
		assertThat( foundPrivilege, is(notNullValue()) ) ;
	}
	@TestCaseInfo(input = "an privilege", expected="create fail and get DuplicateException" )
	@Test(expected=DuplicateException.class)
	public void TC004() {
		Privilege privilege = new Privilege();
		privilege.setName("工作紀錄撰寫EDIT");
		authModel.create(privilege);
		authModel.create(privilege);
	}
}