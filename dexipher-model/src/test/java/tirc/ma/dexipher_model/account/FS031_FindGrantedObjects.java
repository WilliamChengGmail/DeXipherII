package tirc.ma.dexipher_model.account;

import static org.hamcrest.CoreMatchers.hasItems;
import static org.junit.Assert.assertThat;

import java.util.Collection;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.TestConfig;
import tirc.ma.dexipher_model.User;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})

@TestPropertySource("classpath:test.properties")
@TestFeatureInfo(id="FS031", desc = "findGrantedObjects method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS031_FindGrantedObjects extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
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
		accountModel.createDataObject(session, do1 );
		do1.setId("002");
		do1.setUserPermission( 0, false );
		do1.setGroupPermission( 0, false );
		do1.setOtherPermission( 0, true );
		accountModel.createDataObject(session, do1 );
		do1.setId("003");
		do1.setUserPermission( 0, false);
		do1.setGroupPermission( 0, true );
		do1.setOtherPermission( 0, false );
		accountModel.createDataObject(session, do1 );
		do1.setId("004");
		do1.setUserPermission( 0, false);
		do1.setGroupPermission( 0, true );
		do1.setOtherPermission( 0, true );
		accountModel.createDataObject(session, do1 );
		do1.setId("005");
		do1.setUserPermission( 0, true );
		do1.setGroupPermission( 0, false );
		do1.setOtherPermission( 0, false );
		accountModel.createDataObject(session, do1 );
		do1.setId("006");
		do1.setUserPermission( 0, true );
		do1.setGroupPermission( 0, false );
		do1.setOtherPermission( 0, true );
		accountModel.createDataObject(session, do1 );
		do1.setId("007");
		do1.setUserPermission( 0, true);
		do1.setGroupPermission( 0, true );
		do1.setOtherPermission( 0, false );
		accountModel.createDataObject(session, do1 );
		do1.setId("008");
		do1.setUserPermission( 0, true);
		do1.setGroupPermission( 0, true );
		do1.setOtherPermission( 0, true );
		accountModel.createDataObject(session, do1 );
		
		User u1 = new User() ;
		u1.setAccount("u1");
		u1.setDefaultDataRole("");
		u1.getGrantedDataRoles().add("manager") ;
		accountModel.createUser(session, u1 ) ;
		
		User u2 = new User() ;
		u2.setAccount("u2");
		u2.setDefaultDataRole("");
		u2.getGrantedDataRoles().add("manager") ;
		accountModel.createUser(session, u2 ) ;

		Collection<String> ids1 = accountModel.findGrantedObjects( "type", u1.getAccount(), u1.getGrantedDataRoles(), 0 ) ;
		Collection<String> ids2 = accountModel.findGrantedObjects( "type", u2.getAccount(), u2.getGrantedDataRoles(), 0 ) ;
		assertThat( ids1, hasItems( "003", "004", "005", "006", "007", "008" ) ) ;
		assertThat( ids2, hasItems( "003", "004", "007", "008" ) ) ;

		u1.getGrantedDataRoles().clear();
		u1.getGrantedDataRoles().add("user") ;
		accountModel.updateUser(session,u1);
		u2.getGrantedDataRoles().clear();
		u2.getGrantedDataRoles().add("user") ;
		accountModel.updateUser(session,u2);
		
		ids1 = accountModel.findGrantedObjects( "type", u1.getAccount(), u1.getGrantedDataRoles(), 0 ) ;
		ids2 = accountModel.findGrantedObjects( "type", u2.getAccount(), u2.getGrantedDataRoles(), 0 ) ;
		assertThat( ids1, hasItems( "005", "006", "007", "008" ) ) ;
		assertThat( ids2, hasItems( "002", "004", "006", "008" ) ) ;
	}

}
