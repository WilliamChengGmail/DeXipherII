package tirc.tool.linker.ITMeshLinker;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.UUID;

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
import tirc.tool.linker.AuthorityLink;
import tirc.tool.linker.CreateTestData;
import tirc.tool.linker.DuplicateException;
import tirc.tool.linker.MeshLinker;
import tirc.tool.linker.Node;
import tirc.tool.linker.NotFoundException;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS008_AddLink extends TestMethodCollector {
	@Autowired private MeshLinker meshLinker ;
	@Resource private CreateTestData createTestData ;

	@Before
	public void init() {
		meshLinker.refresh();
		createTestData.create();
	}
	//@TestCaseInfo(input = "an new link object", expected="the link is created")
	@Test
	public void TC001() {
		AuthorityLink authority = new AuthorityLink() ;
		authority.setName("test");
		meshLinker.addLink( "app1", "u1", authority );
		Collection<Node> linkerObjs = meshLinker.findChildren("app1", null, null ) ;
		assertThat( linkerObjs, hasItems( hasProperty("ID", is("u1"))  ) ) ;
	}

	//@TestCaseInfo(input = "a new link object point to non-existent node", expected="NotFoundException")
	@Test(expected = NotFoundException.class)
	public void TC002() {
		meshLinker.addLink( "", "", new AuthorityLink() );
    }

	//@TestCaseInfo(input = "an new link object with a duplicated id", expected="DuplicateException")
	@Test(expected = DuplicateException.class)
	public void TC003() {
		meshLinker.addLink( "app1", "u1", new AuthorityLink("test") );
		meshLinker.addLink( "app1", "u2", new AuthorityLink("test") );
	}

	//@TestCaseInfo(input = "an new link object with an existing parent and child", expected="DuplicateException")
	@Test(expected = DuplicateException.class)
	public void TC007() {
		meshLinker.addLink( "app1", "u1", new AuthorityLink("test1") );
		meshLinker.addLink( "app1", "u1", new AuthorityLink("test2") );
	}

}
