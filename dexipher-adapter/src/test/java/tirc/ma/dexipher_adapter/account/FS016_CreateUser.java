package tirc.ma.dexipher_adapter.account;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.util.UUID;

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
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_adapter.AccountAdapterModelImpl.class, type=TestType.Integration )
public class FS016_CreateUser extends TestMethodCollector {
	@Resource
	private AccountModel accountModel ;
	private Session session ;
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
	}
	@TestCaseInfo(input = "an user", expected="create a user" )
	@Test
	public void TC001() {
		User user = new User();
		String id = UUID.randomUUID().toString();
		user.setID(id);
		user.setAccount("account123");
		user.setDefaultDataRole("Manager");
		user.setLanguage("Eng");
		user.setMaxRepMfiCv(325);
		user.setMinBeadCount(10);
		ReportDataField field = new ReportDataField();
		field.setFrameSeq(false);
		user.setReportDataField(field);
		user.setEnabled(false);
		accountModel.createUser(session, user);
		User foundUser = accountModel.findUserByID(session, user.getID());
		assertThat( foundUser, is(notNullValue()) ) ;
		System.out.println("===============================");
		System.out.println(new Gson().toJson(foundUser));
		System.out.println("===============================");
		
		//rollback
		accountModel.deleteUser(session, id);
	}
}
