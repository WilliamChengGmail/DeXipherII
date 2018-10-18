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
@TestFeatureInfo(id="FS028", desc = "updateDataObject method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.AccountModelImpl.class, type=TestType.Integration )
public class FS028_UpdateDataObject extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	private Session session ;
	
	@Before
	public void init() {
		accountModel.refresh();
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@TestCaseInfo(input = "null object", expected="update fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		DataObject dataObject = null;
		accountModel.updateDataObject(session,dataObject);
	}
	
	@TestCaseInfo(input = "data object", expected="update data object successfully" )
	@Test
	public void TC002() {
		Gson gson = new Gson() ;
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		System.out.println( gson.toJson("before:"+dataObject) );
		accountModel.createDataObject(session, dataObject );
		dataObject = accountModel.findDataObjectByID(session, dataObject.getId() ) ;
		System.out.println( gson.toJson("after:"+dataObject) );
		assertThat( dataObject, is(notNullValue()) ) ;
		dataObject.setAccount("befoo");
		dataObject.setType("tt");
		dataObject.setGroupName("User");
		dataObject.setUserPermission( 0, true );
		dataObject.setUserPermission( 1, true );
		dataObject.setGroupPermission( 0, true );
		dataObject.setGroupPermission( 1, true );
		dataObject.setOtherPermission( 0, true );
		dataObject.setOtherPermission( 1, true );
		accountModel.updateDataObject(session,dataObject);
		DataObject dataObject2 = accountModel.findDataObjectByID(session, dataObject.getId() ) ;
		assertThat( dataObject2, is(notNullValue() )) ;

		String json1 = gson.toJson( dataObject ) ;
		String json2 = gson.toJson( dataObject2 ) ;
		System.out.println( json1 );
		System.out.println( json2 );
		assertThat( json1, is(json2) ) ;
	}
}
