package tirc.authority;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;

import java.util.Collection;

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
public class FS010_RemoveNode extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		authModel.refresh();		
		TestUtil.createTestData(authModel);
	}

	@TestCaseInfo(input = "an existing ProgramGroup", expected="remove the ProgramGroup successfully")
	@Test
	public void TC001() {
		Application app = new Application("myApp") ;
		ProgramGroup pg = new ProgramGroup("myPG") ;
		authModel.create(app);
		authModel.create(pg);
		authModel.addLink( app, pg );
		Collection<ProgramGroup> pgs = authModel.findProgramGroups(app) ;
		assertThat( pgs.size(), is(1) ) ;
		assertThat( pgs, hasItems( pg ) ) ;
		assertThat( authModel.findNodeByID(pg.getID(), ProgramGroup.class), is(notNullValue() ) ) ;
		authModel.remove( pg );
		pgs = authModel.findProgramGroups(app) ;
		assertThat( pgs.size(), is(0) ) ;
		assertThat( authModel.findNodeByID(pg.getID(), ProgramGroup.class), is(nullValue() ) ) ;
	}
	
	@TestCaseInfo(input = "null", expected="remove fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC002() {
		User user = null;
		authModel.remove( user );
	}
	
	@Test
	@TestCaseInfo(input = "a not existing node", expected="nothing to do")
	public void TC003() {
		User user = new User() ;
		authModel.remove( user );
	}

}
