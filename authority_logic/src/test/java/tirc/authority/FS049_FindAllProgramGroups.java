package tirc.authority;

import static org.hamcrest.CoreMatchers.hasItems;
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
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
@RunWith(SpringRunner.class)
@SpringBootTest
@TestPropertySource("classpath:test.properties")
@ContextConfiguration("classpath:authority-test-config.xml")
@TestReportInfo( target=tirc.authority.AuthorityModelImpl.class, type=TestType.Integration )
@Transactional
public class FS049_FindAllProgramGroups extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		TestUtil.createTestData(authModel);
	}

	@TestCaseInfo(input = "", expected="find all program groups")
	@Test
	public void TC001() {
		Collection<ProgramGroup> pgs = authModel.findAllProgramGroups() ;
		ProgramGroup pg1 = authModel.findNodeByName("研發工作", ProgramGroup.class ) ;
		ProgramGroup pg2 = authModel.findNodeByName("行政管理", ProgramGroup.class ) ;
		assertThat(pgs,	hasItems( pg1,pg2));
	}
}