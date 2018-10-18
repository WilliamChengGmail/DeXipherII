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
public class FS023_UpdateProgramGroup extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		TestUtil.createTestData(authModel);
	}
	
	@TestCaseInfo(input = "null object", expected="update fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		ProgramGroup pg = null ;
		authModel.update(pg);
	}
	@TestCaseInfo(input = "empty program group", expected="update fail and get RuntimeException")
	@Test(expected=RuntimeException.class)
	public void TC002() {
		authModel.update(new ProgramGroup());
	}
	@TestCaseInfo(input = "program group", expected="update program group successfully" )
	@Test
	public void TC003() {
		ProgramGroup pg = authModel.findNodeByName("研發工作", ProgramGroup.class );
		pg.setName("test_研發工作");
		authModel.update(pg);
		ProgramGroup foundPg = authModel.findNodeByID(pg.getID(), ProgramGroup.class );
		assertThat( foundPg.getName(), is("test_研發工作") ) ;
	}
}