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
public class FS035_FindMethodPrivilegeById extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
	}
	
	@TestCaseInfo(input = "nonexistent method privilege id", expected="find nothing")
	@Test
	public void TC001() {
		MethodPrivilege mp = authModel.findNodeByID("123456", MethodPrivilege.class );
		assertThat( mp, is(nullValue()));
	}
	@TestCaseInfo(input = "method privilege id", expected="find method privilege successully")
	@Test
	public void TC002() {
		MethodPrivilege mp = new MethodPrivilege();
		mp.setName("讀取工時");
		authModel.create(mp);
		MethodPrivilege foundMp = authModel.findNodeByID(mp.getID(), MethodPrivilege.class );
		assertThat( foundMp, is(notNullValue()) ) ;
	}
}
