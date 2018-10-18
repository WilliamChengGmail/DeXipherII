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

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.linker.DuplicateException;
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
@TestFeatureInfo(id="FS027", desc = "createDataObject method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS027_CreateDataObject extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "null object", expected="create fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		DataObject dataObject = null;
		accountModel.createDataObject(session,dataObject);
	}

	@TestCaseInfo(input = "a dataObject with null id", expected="IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC002() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId(null);
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		accountModel.createDataObject(session,dataObject);
	}

	@TestCaseInfo(input = "a dataObject with null groupName", expected="IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC003() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName(null);
		dataObject.setAccount("account");
		dataObject.setType("type");
		accountModel.createDataObject(session,dataObject);
	}

	@TestCaseInfo(input = "a dataObject with null account", expected="IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC004() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount(null);
		dataObject.setType("type");
		accountModel.createDataObject(session,dataObject);
	}

	@TestCaseInfo(input = "a dataObject with null type", expected="IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC005() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType(null);
		accountModel.createDataObject(session,dataObject);
	}

	@TestCaseInfo(input = "a dataObject", expected="create the dataObject")
	public void TC006() {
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
		accountModel.createDataObject(session,dataObject);
		DataObject dataObject2 = accountModel.findDataObjectByID( session,dataObject.getId() ) ;
		Gson gson = new Gson() ;
		String json1 = gson.toJson(dataObject) ;
		assertThat( dataObject2, is(notNullValue())) ;
		String json2 = gson.toJson(dataObject2) ;
		assertThat( json1, is(json2) ) ;
	}

	@TestCaseInfo(input = "two same id objects", expected="DuplicateException" )
	@Test(expected=DuplicateException.class)
	public void TC007() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		accountModel.createDataObject(session,dataObject);
		accountModel.createDataObject(session,dataObject);
	}
}
