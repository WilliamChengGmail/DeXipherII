package tirc.authority;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.hasProperty;
import static org.junit.Assert.assertThat;

import java.util.Collection;
import java.util.List;
import java.util.Set;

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
public class FS063_UpdatePermissionByRole extends TestMethodCollector {
	@Resource(type=AuthorityModelImpl.class)
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
	}

	@TestCaseInfo(input = "user, objectType and objectId", expected="find object permission successfully")
	@Test
	public void TC001() {
		Application app = new Application("app") ;
		ProgramGroup pg1 = new ProgramGroup("pg1") ;
		ProgramGroup pg2 = new ProgramGroup("pg2") ;
		Program pm1 = new Program("pm1") ;
		Program pm2 = new Program("pm2") ;
		Program pm3 = new Program("pm3") ;
		Privilege p1 = new Privilege("p1") ;
		Privilege p2 = new Privilege("p2") ;
		Privilege p3 = new Privilege("p3") ;
		Privilege p4 = new Privilege("p4") ;
		Role role = new Role("role") ;
		authModel.create(app) ;
		authModel.create(pg1) ;
		authModel.create(pg2) ;
		authModel.create(pm1) ;
		authModel.create(pm2) ;
		authModel.create(pm3) ;
		authModel.create(p1) ;
		authModel.create(p2) ;
		authModel.create(p3) ;
		authModel.create(p4) ;
		authModel.create(role) ;
		authModel.addLink(app, pg1);
		authModel.addLink(app, pg2);
		authModel.addLink(pg1, pm1) ;
		authModel.addLink(pg1, pm2);
		authModel.addLink(pg2, pm3);
		authModel.addLink(pm1, p1);
		authModel.addLink(pm1, p2);
		authModel.addLink(pm2, p3);
		authModel.addLink(pm3, p4);
		authModel.addLink(p1, role) ;
		authModel.addLink(p2, role) ;
		authModel.addLink(p3, role) ;
		List<Menu> menus = authModel.findMenusByRole( "app", role ) ;
		assertThat( menus, hasItems( 
				hasProperty("privilege", is("p1") ) 
				,hasProperty("privilege", is("p2") ) 
				,hasProperty("privilege", is("p3") ) 
				,hasProperty("privilege", is("p4") ) 
						) );
		for( Menu m : menus ) {
			switch( m.getPrivilege() ) {
			case "p1":
			case "p2":
			case "p3":
				assertThat( m.isEnabled(), is(true) ) ;
				m.setEnabled( false ) ;
				break;
			case "p4":
				assertThat( m.isEnabled(), is(false) ) ;
				m.setEnabled( true ) ;
			}
		}
		
		authModel.updatePermissionByRole( role, menus);
		List<Menu> menus2 = authModel.findMenusByRole( "app", role ) ;
		assertThat( menus2, hasItems( 
				hasProperty("privilege", is("p1") ) 
				,hasProperty("privilege", is("p2") ) 
				,hasProperty("privilege", is("p3") ) 
				,hasProperty("privilege", is("p4") ) 
						) );
		for( Menu m : menus2 ) {
			switch( m.getPrivilege() ) {
			case "p1":
			case "p2":
			case "p3":
				assertThat( m.isEnabled(), is(false) ) ;
				break;
			case "p4":
				assertThat( m.isEnabled(), is(true) ) ;
			}
		}

		
	}

}
