package tirc.ma.dexipher_model.account;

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

import com.google.gson.Gson;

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
@TestFeatureInfo(id="FS019", desc = "updateUser method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS019_UpdateUser extends TestMethodCollector {
	@Resource
	private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
	}

	@Test//(expected = DuplicateException.class)
	@TestCaseInfo(input = "create user object and update again", expected="user profile is updated")
	public void TC001() throws Exception {
		{
			User user = new User() ;
			user.setID("t1");
			user.setAccount("t1");
			user.setUserName("a user t1");
			user.setPassword("t1");
			user.setDefaultDataRole("Q");
			user.getGrantedDataRoles().add("X");
			user.getGrantedDataRoles().add("Y");
			user.getGrantedDataRoles().add("Z");
			accountModel.createUser(session, user);
		}
		{
			User user = accountModel.findUserByID(session, "t1") ;
			System.out.println(user.toString()) ;
			for( String s : user.getGrantedDataRoles() )
				System.out.print( s ) ;
			System.out.println();

			user.setAccount("t2");
			user.setUserName("a user t2");
			user.setPassword("t2");
			user.setDefaultDataRole("P");
			//user.setGrantedDataRole(new String[] {"X","Y","Z"} );
			accountModel.updateUser(session, user);
		}
		{
			User user = accountModel.findUserByID(session, "t1") ;
			System.out.println(user.toString()) ;
			for( String s : user.getGrantedDataRoles() )
				System.out.print( s ) ;
			System.out.println();

			user.setAccount("t3");
			user.setUserName("a user t3");
			user.setPassword("t3");
			user.setDefaultDataRole("T");
			//user.setGrantedDataRole(new String[] {"X","Y","Z"} );
			accountModel.updateUser(session, user);
		}
		{
			User user = accountModel.findUserByID(session, "t1") ;
			System.out.println(user.toString()) ;
			for( String s : user.getGrantedDataRoles() )
				System.out.print( s ) ;
			System.out.println();
		}
		{
			User user = accountModel.findUserByID(session, "t1") ;
			System.out.println(user.toString()) ;
			for( String s : user.getGrantedDataRoles() )
				System.out.print( s ) ;
			System.out.println();

			user.setAccount("t3");
			user.setUserName("a user t3");
			user.setPassword("t3");
			user.setDefaultDataRole("T");
			//user.setGrantedDataRole(new String[] {"X","Y","Z"} );
			accountModel.updateUser(session, user);
		}
		{
			User user = accountModel.findUserByID(session, "t1") ;
			System.out.println(user.toString()) ;
			for( String s : user.getGrantedDataRoles() )
				System.out.print( s ) ;
			System.out.println();
		}
	}

	@Test
	@TestCaseInfo(input = "update dataRow of root", expected="root profile is updated")
	public void TC002() throws Exception {
		User user = accountModel.findUserByAccount( session, AccountModel.PLEXBIO_ADMIN ) ;
		user.getGrantedDataRoles().add("ALLDATA");
		accountModel.updateUser(session, user);
	}

//	@Test
	public void TC003() throws Exception {
		Collection<User> users = accountModel.findAllUsers(session);
		int enableCount = 0;
		for(User u : users) {
			if(u.isEnabled())
				enableCount++;
		}
		System.out.println("enableCount : " + enableCount);
		
		for(int i = 0; i < 5 ; i++) {
			User user = new User();
			user.setAccount("A_"+i);
			user.setEnabled(false);
			user.setDefaultDataRole("A");
			accountModel.createUser(session, user);
			
			user = accountModel.findUserByAccount( session, "A_"+i ) ;
			user.setEnabled(true);
			accountModel.updateUser(session, user);
		}		
	}


}
