package tirc.authority;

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
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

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
public class FS018_RemoveDataObject extends TestMethodCollector {
	@Resource
	private AuthorityModel authModel ;

	@Before
	public void setUp() throws Exception {
		authModel.refresh();
	}

	@TestCaseInfo(input = "data object", expected="remove data object successfully")
	@Test
	public void TC001() {
		DataObject dataObject = new DataObject() ;
		dataObject.setId("id");
		dataObject.setGroupName("groupName");
		dataObject.setAccount("account");
		dataObject.setType("type");
		authModel.create( dataObject );
		DataObject dataObject2 = authModel.findDataObject( dataObject.getId() ) ;
		assertThat( dataObject2.getId(), is(dataObject.getId()) ) ;
		authModel.removeDataObject( dataObject.getId() );
		dataObject2 = authModel.findDataObject( dataObject.getId() ) ;
		assertThat( dataObject2, is(nullValue()) ) ;
	}
	@Test
	@TestCaseInfo(input = "a non-existing dataObject", expected="nothing to do")
	public void TC002() {
		authModel.removeDataObject("id");
	}
	
	@TestCaseInfo(input = "null", expected="nothing to do")
	public void TC003() {
		authModel.removeDataObject(null);
	}
	
}
