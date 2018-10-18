package tirc.authority;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertThat;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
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
public class FS044_FindDataObject extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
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
		authModel.create( dataObject );
		DataObject dataObject2 = authModel.findDataObject( dataObject.getId() ) ;
		Gson gson = new Gson() ;
		String json1 = gson.toJson(dataObject) ;
		assertThat( dataObject2, is(notNullValue())) ;
		String json2 = gson.toJson(dataObject2) ;
		assertThat( json1, is(json2) ) ;
	}

	@TestCaseInfo(input = "a non-existing dataObject", expected="return null")
	@Test
	public void TC003() {
		assertThat(authModel.findDataObject("123456789"),
				is(nullValue()));
	}
}
