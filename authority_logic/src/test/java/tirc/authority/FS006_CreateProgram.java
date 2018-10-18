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
public class FS006_CreateProgram extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;
	@Before
	public void setUp() throws Exception {
		authModel.refresh();
	}

	@TestCaseInfo(input = "null object", expected="create fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		Program program = null ;
		authModel.create(program);
	}

	@TestCaseInfo(input = "empty program", expected="create fail and get RuntimeException")
	@Test(expected=RuntimeException.class)
	public void TC002() {
		Program p = new Program();
		authModel.create(p);
	}

	@TestCaseInfo(input = "an program", expected="create a program group" )
	@Test
	public void TC003() {
		Program p = new Program();
		p.setName("工作紀錄撰寫");
		authModel.create(p);
		Program foundProgram = authModel.findNodeByID(p.getID(), Program.class );
		assertThat( foundProgram, is(notNullValue()) ) ;
	}
	@TestCaseInfo(input = "an program", expected="create fail and get DuplicateException" )
	@Test(expected=DuplicateException.class)
	public void TC004() {
		Program p = new Program();
		p.setName("工作紀錄撰寫");
		authModel.create(p);
		authModel.create(p);
	}
}