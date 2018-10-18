package tirc.authority;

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
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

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
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS027_UpdateDataObject extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		TestUtil.createTestData(authModel);
	}

	@TestCaseInfo(input = "null object", expected="update fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		DataObject dataObject = null;
		authModel.updateDataObject(dataObject);
	}
	@TestCaseInfo(input = "a non-existing dataObject", expected="create the dataObject")
	public void TC002() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		authModel.updateDataObject( dataObject );
	}
	
	@TestCaseInfo(input = "data object", expected="update data object successfully" )
	@Test
	public void TC003() {
		Gson gson = new Gson() ;
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		System.out.println( gson.toJson("before:"+dataObject) );
		authModel.create( dataObject );
		dataObject = authModel.findDataObject( dataObject.getId() ) ;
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
		authModel.updateDataObject(dataObject);
		DataObject dataObject2 = authModel.findDataObject( dataObject.getId() ) ;
		assertThat( dataObject2, is(notNullValue() )) ;

		String json1 = gson.toJson( dataObject ) ;
		String json2 = gson.toJson( dataObject2 ) ;
		System.out.println( json1 );
		System.out.println( json2 );
		assertThat( json1, is(json2) ) ;
	}
}
