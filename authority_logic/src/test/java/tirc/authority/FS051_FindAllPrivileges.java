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
public class FS051_FindAllPrivileges extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		TestUtil.createTestData(authModel);
	}

	@TestCaseInfo(input = "", expected="find all privileges")
	@Test
	public void TC001() {
		Collection<Privilege> ps = authModel.findAllPrivileges() ;
		Privilege p1 = authModel.findNodeByName("工作紀錄撰寫EDIT", Privilege.class );
		Privilege p2 = authModel.findNodeByName("工作紀錄撰寫VIEW", Privilege.class );
		assertThat( ps,	hasItems( p1, p2 ));
	}
}
