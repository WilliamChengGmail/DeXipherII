package tirc.tool.linker.ITMeshLinker;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.beans.HasPropertyWithValue.hasProperty;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
import tirc.tool.linker.AuthorityLink;
import tirc.tool.linker.CreateTestData;
import tirc.tool.linker.EventHandler;
import tirc.tool.linker.Link;
import tirc.tool.linker.LinkerObject;
import tirc.tool.linker.MeshLinker;
import tirc.tool.linker.Node;
import tirc.tool.linker.Program;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS006_TraceDescendants extends TestMethodCollector {
	@Resource private MeshLinker meshLinker ;
	@Resource private CreateTestData createTestData ;

	@Before
	public void init() {
		meshLinker.refresh();
		createTestData.create();
	}

	//@TestCaseInfo(input = "the app1 node with Program.class type", expected="pgm3, pgm4, pgm5, pgm6 is found")
	@Test
	public void TC001() {
		List<LinkerObject> linkerObjs = new ArrayList<LinkerObject>() ;
		meshLinker.traceDescendants( meshLinker.findNodeByID("app1")
				, Arrays.asList( Program.class )
				, Arrays.asList( AuthorityLink.class )
				, new EventHandler() {

					@Override
					public boolean event(int level, Link link, Node node) {
						System.out.println( level + "=====" + node );
						linkerObjs.add( node ) ;
						return true ;
					}
		});
		assertThat( linkerObjs, hasItems(
				hasProperty("ID", is("pgm3"))
				, hasProperty("ID", is("pgm4"))
				, hasProperty("ID", is("pgm5"))
				, hasProperty("ID", is("pgm6"))
				)) ;
	}

	//@TestCaseInfo(input = "the app1 node without node type", expected="all descendants is found")
	@Test
	public void TC002() {
		Set<LinkerObject> linkerObjs = new HashSet<LinkerObject>() ;
		meshLinker.traceDescendants( meshLinker.findNodeByID("app1")
				, null
				, Arrays.asList( AuthorityLink.class )
				, new EventHandler() {

					@Override
					public boolean event(int level, Link link, Node node) {
						linkerObjs.add( node ) ;
						return true ;
					}
		});
		for( LinkerObject object : linkerObjs ) {
			 System.out.print( object.getID() + "," ) ;
		}
		assertThat( linkerObjs.size(), is(17) ) ;
	}

}
