package tirc.authority;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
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
public class FS061_FindObjectPermission extends TestMethodCollector {
	@Resource(type=AuthorityModelImpl.class)
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
	}

	@TestCaseInfo(input = "user, objectType and objectId", expected="find object permission successfully")
	@Test
	public void TC001() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("001");
		dataObject.setGroupName("manager");
		dataObject.setAccount("u1");
		dataObject.setType("type");
		dataObject.setUserPermission( 0, true );
		dataObject.setUserPermission( 1, false );
		dataObject.setGroupPermission( 1, true );
		dataObject.setGroupPermission( 0, false );
		dataObject.setOtherPermission( 0, true );
		dataObject.setOtherPermission( 1, false );
		authModel.create( dataObject );
		
		User u1 = new User() ;
		u1.setAccount("u1");
		u1.setDefaultDataRole("");
		u1.getGrantedDataRoles().add("manager") ;
		authModel.create( u1 ) ;
		
		User u2 = new User() ;
		u2.setAccount("u2");
		u2.setDefaultDataRole("");
		u2.getGrantedDataRoles().add("user") ;
		authModel.create( u2 ) ;

		ObjectRight or1 = authModel.findObjectPermission( u1, dataObject.getId() ) ;
		assertThat( or1.hasRight(0), is(true) ) ;
		assertThat( or1.hasRight(1), is(true) ) ;
		ObjectRight or2 = authModel.findObjectPermission( u2, dataObject.getId() ) ;
		assertThat( or2.hasRight(0), is(true) ) ;
		assertThat( or2.hasRight(1), is(false) ) ;

		u1.getGrantedDataRoles().clear(); 
		u1.getGrantedDataRoles().add("user") ;
		u2.getGrantedDataRoles().clear(); 
		u2.getGrantedDataRoles().add("manager") ;
		authModel.update( u1 );
		authModel.update( u2 );
		
		or1 = authModel.findObjectPermission( u1, dataObject.getId() ) ;
		assertThat( or1.hasRight(0), is(true) ) ;
		assertThat( or1.hasRight(1), is(false) ) ;
		or2 = authModel.findObjectPermission( u2, dataObject.getId() ) ;
		assertThat( or2.hasRight(0), is(false) ) ;
		assertThat( or2.hasRight(1), is(true) ) ;
	}

}
