package tirc.authority;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.Assert.assertThat;

import java.util.Collection;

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
import static org.hamcrest.CoreMatchers.hasItems;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
@RunWith(SpringRunner.class)
@SpringBootTest
@TestPropertySource("classpath:test.properties")
@ContextConfiguration("classpath:authority-test-config.xml")
@TestReportInfo( target=tirc.authority.AuthorityModelImpl.class, type=TestType.Integration )
@Transactional
public class FS052_FindAllMethodPrivileges extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		TestUtil.createTestData(authModel);
	}

	@TestCaseInfo(input = "", expected="find all method privileges")
	@Test
	public void TC001() {
		Collection<MethodPrivilege> mps = authModel.findAllMethodPrivileges() ;
		MethodPrivilege mp1 = authModel.findNodeByName("讀取工作日誌", MethodPrivilege.class ) ;
		MethodPrivilege mp2 = authModel.findNodeByName("讀取工時", MethodPrivilege.class ) ;
		assertThat( mps , hasItems( mp1, mp2 ));
	}
}
