package tirc.ma.dexipher_model.account;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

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
import tirc.ma.dexipher_model.ReportDataField;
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
@TestFeatureInfo(id="FS016", desc = "createUser method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS016_CreateUser extends TestMethodCollector {
	@Resource
	private AccountModel accountModel ;
	private Session session ;
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "null object", expected="create fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		User user = null ;
		accountModel.createUser(session, user);
	}
	@TestCaseInfo(input = "empty user", expected="create fail and get RuntimeException")
	@Test(expected=RuntimeException.class)
	public void TC002() {
		accountModel.createUser(session, new User());
	}
	@TestCaseInfo(input = "an user", expected="create a user" )
	@Test
	public void TC003() {
		User user = new User();
		user.setAccount("account");
		user.setDefaultDataRole("Manager");
		user.setLanguage("Eng");
		user.setMaxRepMfiCv(325);
		user.setMinBeadCount(10);
		ReportDataField field = new ReportDataField();
		field.setFrameSeq(false);
		user.setReportDataField(field);
		accountModel.createUser(session, user);
		User foundUser = accountModel.findUserByID(session, user.getID());
		assertThat( foundUser, is(notNullValue()) ) ;
		System.out.println("===============================");
		System.out.println(new Gson().toJson(foundUser));
		System.out.println("===============================");
	}
	@TestCaseInfo(input = "an user", expected="create fail and get IllegalArgumentException" )
//	@Test(expected=IllegalArgumentException.class)
	public void TC004() {
		User user = new User();
		user.setAccount("account");
		user.setDefaultDataRole("Manager");
		accountModel.createUser(session, user);
		accountModel.createUser(session, user);
	}

}
