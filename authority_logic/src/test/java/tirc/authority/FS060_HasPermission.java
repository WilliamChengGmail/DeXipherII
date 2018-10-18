package tirc.authority;

import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;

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
public class FS060_HasPermission extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
	}

	@TestCaseInfo(input = "an existing user", expected="has permission")
	@Test
	public void TC001() {
		Application app1 = new Application("app1") ; 
		Application app2 = new Application("app2") ;
		ProgramGroup pg1 = new ProgramGroup("pg1") ;
		ProgramGroup pg2 = new ProgramGroup("pg2") ;
		Program pm1 = new Program("pm1") ;
		Program pm2 = new Program("pm2") ;
		Privilege p1 = new Privilege("p1") ;
		Privilege p2 = new Privilege("p2") ;
		Role r1 = new Role("r1") ;
		Role r2 = new Role("r2") ;
		User u1 = new User() ;
		u1.setAccount("befoo");
		u1.setDefaultDataRole("manager");
		User u2 = new User() ;
		u2.setAccount("evan");
		u2.setDefaultDataRole("user");
		authModel.create(app1);
		authModel.create(app2);
		authModel.create(pg1);
		authModel.create(pg2);
		authModel.create(pm1);
		authModel.create(pm2);
		authModel.create(p1);
		authModel.create(p2);
		authModel.create(r1);
		authModel.create(r2);
		authModel.create(u1);
		authModel.create(u2);
		authModel.addLink( app1, pg1 ) ;
		authModel.addLink( pg1, pm1 ) ;
		authModel.addLink( pm1, p1 ) ;
		authModel.addLink( p1, r1 ) ;
		authModel.addLink( r1, u1 ) ;
		authModel.addLink( app2, pg2 ) ;
		authModel.addLink( pg2, pm2 ) ;
		authModel.addLink( pm2, p2 ) ;
		authModel.addLink( p2, r2 ) ;
		authModel.addLink( r2, u2 ) ;
		assertThat( authModel.hasPermission(r1, p1), is(true) ) ;
		assertThat( authModel.hasPermission(u1, app1), is(true) ) ;
		assertThat( authModel.hasPermission(u1, pg1), is(true) ) ;
		assertThat( authModel.hasPermission(u1, pm1), is(true) ) ;
		assertThat( authModel.hasPermission(u1, r1), is(true) ) ;
		assertThat( authModel.hasPermission(r1, p2), is(false) ) ;
		assertThat( authModel.hasPermission(u1, app2), is(false) ) ;
		assertThat( authModel.hasPermission(u1, pg2), is(false) ) ;
		assertThat( authModel.hasPermission(u1, pm2), is(false) ) ;
		assertThat( authModel.hasPermission(u1, r2), is(false) ) ;
	}
}
