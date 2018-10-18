package tirc.ma.dexipher_model.account;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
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
@TestFeatureInfo(id="FS030", desc = "findDataObjectByID method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS030_FindDataObjectByID extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}
	@TestCaseInfo(input = "an existing dataObject", expected="find the DataObject successfully")
	@Test
	public void TC001() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		dataObject.setUserPermission( 0, true );
		dataObject.setUserPermission( 1, true );
		dataObject.setGroupPermission( 0, false );
		dataObject.setGroupPermission( 1, false );
		dataObject.setOtherPermission( 0, true );
		dataObject.setOtherPermission( 1, true );
		accountModel.createDataObject(session, dataObject );
		DataObject dataObject2 = accountModel.findDataObjectByID(session, dataObject.getId() ) ;
		Gson gson = new Gson() ;
		String json1 = gson.toJson(dataObject) ;
		assertThat( dataObject2, is(notNullValue())) ;
		String json2 = gson.toJson(dataObject2) ;
		assertThat( json1, is(json2) ) ;
	}

	@TestCaseInfo(input = "a non-existing dataObject", expected="return null")
	@Test
	public void TC003() {
		assertThat(accountModel.findDataObjectByID(session,"123456789"),
				is(nullValue()));
	}
}
