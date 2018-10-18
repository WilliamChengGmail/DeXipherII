package tirc.authority;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;

import java.util.Collection;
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
public class FS062_FindGrantedObjects extends TestMethodCollector {
	@Resource(type=AuthorityModelImpl.class)
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
	}

	@TestCaseInfo(input = "user, objectType and objectId", expected="find object permission successfully")
	@Test
	public void TC001() {
		DataObject do1 = new DataObject() ;
		do1.setGroupName("manager");
		do1.setAccount("u1");
		do1.setType("type");
		do1.setId("001");
		do1.setUserPermission( 0, false );
		do1.setGroupPermission( 0, false );
		do1.setOtherPermission( 0, false );
		authModel.create( do1 );
		do1.setId("002");
		do1.setUserPermission( 0, false );
		do1.setGroupPermission( 0, false );
		do1.setOtherPermission( 0, true );
		authModel.create( do1 );
		do1.setId("003");
		do1.setUserPermission( 0, false);
		do1.setGroupPermission( 0, true );
		do1.setOtherPermission( 0, false );
		authModel.create( do1 );
		do1.setId("004");
		do1.setUserPermission( 0, false);
		do1.setGroupPermission( 0, true );
		do1.setOtherPermission( 0, true );
		authModel.create( do1 );
		do1.setId("005");
		do1.setUserPermission( 0, true );
		do1.setGroupPermission( 0, false );
		do1.setOtherPermission( 0, false );
		authModel.create( do1 );
		do1.setId("006");
		do1.setUserPermission( 0, true );
		do1.setGroupPermission( 0, false );
		do1.setOtherPermission( 0, true );
		authModel.create( do1 );
		do1.setId("007");
		do1.setUserPermission( 0, true);
		do1.setGroupPermission( 0, true );
		do1.setOtherPermission( 0, false );
		authModel.create( do1 );
		do1.setId("008");
		do1.setUserPermission( 0, true);
		do1.setGroupPermission( 0, true );
		do1.setOtherPermission( 0, true );
		authModel.create( do1 );
		
		User u1 = new User() ;
		u1.setAccount("u1");
		u1.setDefaultDataRole("");
		u1.getGrantedDataRoles().add("manager") ;
		authModel.create( u1 ) ;
		
		User u2 = new User() ;
		u2.setAccount("u2");
		u2.setDefaultDataRole("");
		u2.getGrantedDataRoles().add("manager") ;
		authModel.create( u2 ) ;

		Collection<String> ids1 = authModel.findGrantedObjects( "type", u1.getAccount(), u1.getGrantedDataRoles(), 0 ) ;
		Collection<String> ids2 = authModel.findGrantedObjects( "type", u2.getAccount(), u2.getGrantedDataRoles(), 0 ) ;
		assertThat( ids1, hasItems( "003", "004", "005", "006", "007", "008" ) ) ;
		assertThat( ids2, hasItems( "003", "004", "007", "008" ) ) ;

		u1.getGrantedDataRoles().clear();
		u1.getGrantedDataRoles().add("user") ;
		authModel.update(u1);
		u2.getGrantedDataRoles().clear();
		u2.getGrantedDataRoles().add("user") ;
		authModel.update(u2);
		
		ids1 = authModel.findGrantedObjects( "type", u1.getAccount(), u1.getGrantedDataRoles(), 0 ) ;
		ids2 = authModel.findGrantedObjects( "type", u2.getAccount(), u2.getGrantedDataRoles(), 0 ) ;
		assertThat( ids1, hasItems( "005", "006", "007", "008" ) ) ;
		assertThat( ids2, hasItems( "002", "004", "006", "008" ) ) ;
	}

}
