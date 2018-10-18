package tirc.tool.linker.ITMeshLinker;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.assertThat;

import java.util.Arrays;
import java.util.Collection;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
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
import tirc.tool.linker.Application;
import tirc.tool.linker.CreateTestData;
import tirc.tool.linker.MeshLinker;
import tirc.tool.linker.Node;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS002_RemoveNode extends TestMethodCollector {
	@Autowired private MeshLinker meshLinker ;
	@Resource private CreateTestData createTestData ;

	@Before
	public void init() {
		meshLinker.refresh();
		createTestData.create();
	}
	//@TestCaseInfo(input = "an existing node", expected="the target node is removed")
	@Test
	public void TC001() {
		Collection<Node> linkerObjects = meshLinker.findParents( "u1", null, null ) ;
		assertThat( linkerObjects, hasItems( hasProperty("ID", is("dr1")), hasProperty("ID", is("r1") ) ) ) ;
		linkerObjects = meshLinker.findChildren( "r1", null, null ) ;
		assertThat( linkerObjects, hasItems( hasProperty("ID", is("u1")) ) ) ;

		meshLinker.removeNodeByID("u1") ;
		linkerObjects = meshLinker.findParents( "u1", null, null ) ;
		assertThat( linkerObjects.size(), is(0) ) ;
		linkerObjects = meshLinker.findChildren( "r1", null, null ) ;
		assertThat( linkerObjects, not(hasItems( hasProperty("ID", is("u1")))) ) ;
	}

	//@TestCaseInfo(input="an object type", expected = "removes all existing nodes of type")
	@Test
	public void TC002() {
		meshLinker.removeNodes( Arrays.asList(Application.class) ) ;
		assertThat( meshLinker.findNodeByID("app1"), is(nullValue()) ) ;
		assertThat( meshLinker.findNodeByID("app2"), is(nullValue()) ) ;
		assertThat( meshLinker.findNodeByID("app3"), is(nullValue()) ) ;
	}

}
