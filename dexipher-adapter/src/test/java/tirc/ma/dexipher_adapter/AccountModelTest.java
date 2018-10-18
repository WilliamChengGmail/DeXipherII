package tirc.ma.dexipher_adapter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EObjectRight;
import tirc.ma.dexipher_model.EPrivilege;
import tirc.ma.dexipher_model.FunctionPrivilege;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.SecurityModel;
import tirc.ma.dexipher_model.ServerSettings;
import tirc.ma.dexipher_model.User;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)

public class AccountModelTest extends CaseResultCollector {
	private static final Logger logger = LoggerFactory.getLogger( AccountModelTest.class ) ;
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Resource
	private SecurityModel securityModel ;
	
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.valueOf("RUO"), null ) ;
	}

//	@Test
	public void TC001() {
		logger.warn("*** createSession ***");
		assertNotNull(session);
		
		logger.warn("*** createRole ***");
		Role role = new Role();
		role.setCreateTS(ObjectConverter.convert(LocalDateTime.now(), String.class) );
		role.setDesc("role_0326_desc");
		role.setID(UUID.randomUUID().toString());
		role.setName("role_0326_name");
		accountModel.createRole(session, role);
		
		logger.warn("*** findRoleByID ***");
		role = accountModel.findRoleByID(session,role.getID());
		
		assertEquals(role.getName(),"createRole-20171205");
		
		logger.warn("*** updateRole ***");
		role.setName("createRole-20171205_update");
		accountModel.updateRole(session, role);
		role = accountModel.findRoleByID(session,role.getID());

		assertEquals(role.getName(),"createRole-20171205_update");

		logger.warn("*** removeRole ***");
		accountModel.deleteRole(session, role.getID());
		role = accountModel.findRoleByID(session,role.getID());
		
		assertNull(role);


	}
//	@Test
	public void TC002() {
		logger.warn("*** createUser ***");
		User user = new User();
		
		user.setAccount("evan9876");
		user.setCreateTS(ObjectConverter.convert(LocalDateTime.now(), String.class) );
		user.setDefaultDataRole("root");
		user.setEmail("evan9876@tirc.com.tw");
		user.setEnabled(true);
		String[] grantedDataRoles = {"admin","service"}; 
		Set<String> dataRoleSet = new HashSet<String>(Arrays.asList(grantedDataRoles));
		user.setGrantedDataRoles(dataRoleSet);
		user.setID(UUID.randomUUID().toString());
		user.setLanguage("English");
		user.setName("Name1254");
		user.setPassword("123456");
		user.setUserName("evan_user_name");
		
		accountModel.createUser(session, user);
	
		logger.warn("*** findUserByID ***");
		user = accountModel.findUserByID(session,user.getID());
		logger.warn(user.toString());
		logger.warn("*** updateUser ***");
		accountModel.updateUser(session, user);
		user = accountModel.findUserByID(session,user.getID());

		logger.warn("*** removeUser ***");
		accountModel.deleteUser(session, user.getID());
		user = accountModel.findUserByID(session,user.getID());
			
		assertNull(user);
	}
//	@Test
	public void TC003() {
		logger.warn("*** findAllUsers ***");
		Collection<User> users = accountModel.findAllUsers(session);
		assertNotNull(users);

		//change session id
//		session.setId("123456");
		
		logger.warn("*** findAllRole ***");
		Collection<Role> roles = accountModel.findAllRoles(session);
		assertNotNull(roles);
		
		
		logger.warn("*** findUserPrivilege ***");
		List<FunctionPrivilege> list = accountModel.findUserPrivilege(session, session.getAccount());
		assertNotNull(list);
		
		logger.warn("*** findUserByAccount ***");
		User user = accountModel.findUserByAccount(session, session.getAccount());
		assertNotNull(user);
		
		logger.warn("*** findGrantedRoles ***");
		user = accountModel.findUserByAccount(session, "root"); 
		roles = accountModel.findGrantedRoles(session,user);
		assertNotNull(roles);
		
		logger.warn("*** findRoleByName ***"); 
		Role role = accountModel.findRoleByName(session,"admin");
		logger.error("role : "+role);
		assertNotNull(role);
		
	}
//	@Test
	public void TC004() {
		Role role = accountModel.findRoleByName(session, "admin");
		User user = accountModel.findUserByAccount(session, "ryancool");
		EPrivilege privilege = EPrivilege.F_About_View;
		
		logger.warn("*** grant ***"); 
		accountModel.grant(session, role, privilege);
		accountModel.grant(session, user, role);
		
		logger.warn("*** revoke ***"); 
		accountModel.revoke(session, role, privilege);
		accountModel.revoke(session, user, role);
	}
//	@Test
	public void TC005() {
		logger.warn("*** createDataObject ***");
		Role role = accountModel.findRoleByName(session, "admin");
		
    	DataObject dataObject = new DataObject() ;
    	dataObject.setType( "Role" );
    	dataObject.setId( role.getID() );
    	dataObject.setAccount( session.getAccount() );
    	dataObject.setGroupName( session.getDefaultDataRole() );
    	dataObject.setUserPermission( EObjectRight.READ.ordinal(), true );
    	dataObject.setUserPermission( EObjectRight.WRITE.ordinal(), true );
    	dataObject.setGroupPermission( EObjectRight.READ.ordinal(), true );
    	dataObject.setGroupPermission( EObjectRight.WRITE.ordinal(), true );
    	dataObject.setOtherPermission( EObjectRight.READ.ordinal(), false );
    	dataObject.setOtherPermission( EObjectRight.WRITE.ordinal(), false );
		
		accountModel.createDataObject(session, dataObject);
		
		logger.warn("*** findDataObject ***");
		dataObject = accountModel.findDataObjectByID(session, dataObject.getId());
		logger.debug(dataObject.toString());
		
		logger.warn("*** updateDataObject ***");
		dataObject.setType("User"); 
		accountModel.updateDataObject(session, dataObject);
		dataObject = accountModel.findDataObjectByID(session, dataObject.getId());
		logger.debug("DataObject Type"+dataObject.getType());
		
		logger.warn("*** deleteDataObject ***");
		accountModel.deleteDataObject(session, dataObject.getId());
		dataObject = accountModel.findDataObjectByID(session, role.getID());
		logger.debug(dataObject.toString());
	}
//	@Test
	public void TC006() {
		logger.warn("*** findAllDataGroup ***");
		Collection<String> ids = accountModel.findAllDataGroup(session);	
		System.out.println(ids);
	}
//	@Test
	public void TC007() {
		logger.warn("*** hasWritePermission ***");
		boolean bPermission = accountModel.hasWritePermission(session,"assay_A11");
		System.out.println("root Permission : "+ bPermission);
	}
//	@Test
	public void TC008() {
		logger.warn("*** getServerSettings ***");
		ServerSettings setting = accountModel.getServerSettings(session);
		System.out.println("SeverSettings : "+ new Gson().toJson(setting));
		setting.setStorageWarningSize(100);
		accountModel.setServerSettings(session, setting);
		setting = accountModel.getServerSettings(session);
		System.out.println("SeverSettings (update): "+ new Gson().toJson(setting));
	}
	@Test
	public void TC009() {
		logger.warn("*** isStorageWarning ***");
		logger.debug("isStorageWarning:"+accountModel.isStorageWarning());
	}
}
