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

import tirc.tool.linker.DuplicateException;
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
public class FS009_CreateDataObject extends TestMethodCollector {

	@Resource
	private AuthorityModel authModel ;
	@Before
	public void setUp() throws Exception {
		authModel.refresh();
	}

	@TestCaseInfo(input = "null object", expected="create fail and get NullPointerException")
	@Test(expected=NullPointerException.class)
	public void TC001() {
		DataObject dataObject = null;
		authModel.create(dataObject);
	}

	@TestCaseInfo(input = "a dataObject with null id", expected="IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC002() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId(null);
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		authModel.create( dataObject );
	}

	@TestCaseInfo(input = "a dataObject with null groupName", expected="IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC003() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName(null);
		dataObject.setAccount("account");
		dataObject.setType("type");
		authModel.create( dataObject );
	}

	@TestCaseInfo(input = "a dataObject with null account", expected="IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC004() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount(null);
		dataObject.setType("type");
		authModel.create( dataObject );
	}

	@TestCaseInfo(input = "a dataObject with null type", expected="IllegalArgumentException")
	@Test(expected=IllegalArgumentException.class)
	public void TC005() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType(null);
		authModel.create( dataObject );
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
		authModel.create( dataObject );
		DataObject dataObject2 = authModel.findDataObject( dataObject.getId() ) ;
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
		authModel.create( dataObject );
		authModel.create( dataObject );
	}
	
}
