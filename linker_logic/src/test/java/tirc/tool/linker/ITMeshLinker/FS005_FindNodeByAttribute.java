package tirc.tool.linker.ITMeshLinker;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.List;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;
import org.junit.runners.MethodSorters;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
import tirc.tool.linker.CreateTestData;
import tirc.tool.linker.MeshLinker;
import tirc.tool.linker.Node;
import tirc.tool.linker.User2;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS005_FindNodeByAttribute extends TestMethodCollector {
	@Resource private MeshLinker meshLinker ;
	@Resource private CreateTestData createTestData ;

	@Before
	public void init() {
		meshLinker.refresh();
		createTestData.create();
	}
	//@TestCaseInfo(input = "the name attribute is 'Jim Chen'", expected="object is found")
	@Test
	public void TC001() {
		Collection<Node> linkerObjs = meshLinker.findNodesByAttribute( User2.class, "userName", "Jim Chen" ) ;
		assertThat( linkerObjs.size(), is(2) ) ;
		assertThat( linkerObjs, hasItems( hasProperty("ID", is("u3")), hasProperty("ID", is("u4") ) )  ) ;
	}

	//@TestCaseInfo(input = "the name account is 'anderson'", expected="object is found")
	@Test
	public void TC002() {
		Collection<Node> linkerObjs = meshLinker.findNodesByAttribute( User2.class, "account", "anderson" ) ;
		assertThat( linkerObjs.size(), is(1) ) ;
		assertThat( linkerObjs, hasItems( hasProperty("ID", is("u1")) ) )   ;
	}

}
