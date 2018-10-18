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
public class FS008_CreateMethodPrivilege extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;
	@Before
	public void setUp() throws Exception {
		authModel.refresh();
	}

	@TestCaseInfo(input = "null object", expected="create fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		MethodPrivilege mp = null;
		authModel.create( mp );
	}

	@TestCaseInfo(input = "empty method privilege", expected="create fail and get RuntimeException")
	@Test(expected=RuntimeException.class)
	public void TC002() {
		authModel.create(new MethodPrivilege());
	}

	@TestCaseInfo(input = "an method privilege", expected="create a method privilege" )
	@Test
	public void TC003() {
		MethodPrivilege mp = new MethodPrivilege();
		mp.setName("讀取工時");
		authModel.create(mp);
		MethodPrivilege foundMp = authModel.findNodeByID(mp.getID(), MethodPrivilege.class );
		assertThat( foundMp, is(notNullValue()) ) ;
	}
	@TestCaseInfo(input = "an method privilege", expected="create fail and get DuplicateException" )
	@Test(expected=DuplicateException.class)
	public void TC004() {
		MethodPrivilege mp = new MethodPrivilege();
		mp.setName("讀取工時");
		authModel.create(mp);
		authModel.create(mp);
	}
}
