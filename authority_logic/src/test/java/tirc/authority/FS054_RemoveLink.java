package tirc.authority;

import static org.junit.Assert.*;

import java.util.Collection;

import static org.hamcrest.Matchers.*;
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
public class FS054_RemoveLink extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
	}

	@TestCaseInfo(input = "an existing link", expected="remove link successfully")
	@Test
	public void TC001() {
		Application ap1 = new Application("ap1") ;
		ProgramGroup pg1 = new ProgramGroup("pg1") ;
		authModel.create( ap1 );
		authModel.create( pg1 );
		authModel.addLink( ap1, pg1 );
		Collection<ProgramGroup> pgs = authModel.findProgramGroups(ap1) ;
		assertThat( pgs, hasItems( pg1 ) ) ;
		authModel.removeLinks(ap1, pg1);
		pgs = authModel.findProgramGroups(ap1) ;
		assertThat( pgs.size(), is(0) ) ;
	}


}
