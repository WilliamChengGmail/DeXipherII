package tirc.authority;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertThat;

import java.util.Collection;

import javax.annotation.Resource;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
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
import tirc.tool.linker.Node;
import tirc.tool.linker.NotFoundException;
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
public class FS001_AddLink extends TestMethodCollector {

	@Resource private AuthorityModel authModel ;
	@Before
	public void setUp() throws Exception {
		authModel.refresh();
	}


	@TestCaseInfo(input = "addLink with null parent", expected="NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		Application ap1 = null ;
		ProgramGroup pg1 = new ProgramGroup("pg1") ;
		authModel.create( pg1 );
		authModel.addLink( ap1, pg1 );
	}

	@TestCaseInfo(input = "addLink with null child", expected="NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC002() {
		Application ap1 = new Application("ap1") ;
		ProgramGroup pg1 = null ;
		authModel.create( ap1 );
		authModel.addLink( ap1, pg1 );
	}

	@TestCaseInfo(input = "addLink with not existing child", expected="NotFoundException")
	@Test(expected=NotFoundException.class)
	public void TC003() {
		Application ap1 = new Application("ap1") ;
		ProgramGroup pg1 = new ProgramGroup("pg1") ;
		authModel.addLink( ap1, pg1 );
	}

	@TestCaseInfo(input = "a link object", expected="create the link")
	public void TC004() {
		Application ap1 = new Application("ap1") ;
		ProgramGroup pg1 = new ProgramGroup("pg1") ;
		ProgramGroup pg2 = new ProgramGroup("pg2") ;
		authModel.create( ap1 );
		authModel.create( pg1 );
		authModel.create( pg2 );
		authModel.addLink( ap1, pg1 );

		Collection<ProgramGroup> pgs = authModel.findProgramGroups( ap1 ) ;
		assertThat( pgs.size(), is(1) ) ;
		assertThat( pgs, hasItems(
				hasProperty("ID", is("pg1"))
				) ) ;
	}

	@TestCaseInfo(input = "adds two links with same as parent and child object", expected="DuplicateException")
	@Test(expected=DuplicateException.class)
	public void TC005() {
		Application ap1 = new Application("ap1") ;
		ProgramGroup pg1 = new ProgramGroup("pg1") ;
		authModel.create( ap1 );
		authModel.create( pg1 );
		authModel.addLink( ap1, pg1 );
		authModel.addLink( ap1, pg1 );

	}
}
