package tirc.ma.dexipher_model.account;
import static org.hamcrest.CoreMatchers.is;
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
@TestFeatureInfo(id="FS035", desc = "transferUserGrantedObjects method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS035_TransferUserGrantedObjects extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "sourceUserId and destUserId", expected="transfer user grantedObject")
	@Test
	public void TC001() {		
		Collection<DataObject> objs_1 = accountModel.findDataObjectByAccount("au1");
		Collection<DataObject> objs_2 = accountModel.findDataObjectByAccount("au2");
		assertThat(objs_1.isEmpty(),is(false));
		assertThat(objs_2.isEmpty(),is(true));
		System.out.println("au1:"+objs_1.size()+", au2:"+objs_2.size());
		
		accountModel.transferUserGrantedObjects(session, "au1", "au2");

		objs_1 = accountModel.findDataObjectByAccount("au1");
		objs_2 = accountModel.findDataObjectByAccount("au2");
		assertThat(objs_1.isEmpty(),is(true));
		assertThat(objs_2.isEmpty(),is(false));
		System.out.println("au1:"+objs_1.size()+", au2:"+objs_2.size());
	}

}
