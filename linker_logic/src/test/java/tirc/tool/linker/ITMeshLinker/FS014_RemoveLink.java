package tirc.tool.linker.ITMeshLinker;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;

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
import tirc.tool.linker.Link;
import tirc.tool.linker.LinkerObject;
import tirc.tool.linker.MeshLinker;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS014_RemoveLink extends TestMethodCollector {
	@Resource private MeshLinker meshLinker ;
	@Resource private CreateTestData createTestData ;

	@Before
	public void init() {
		meshLinker.refresh();
		createTestData.create();
	}
	//@TestCaseInfo(input = "the id of an existing object", expected="the object is removed")
	@Test
	public void TC001() {
		Collection<Link> objs = meshLinker.findLinks("u3", "r3") ;
		assertThat( objs.size(), is(1) ) ;
		LinkerObject obj = objs.iterator().next() ;
		meshLinker.removeLinkByID( obj.getID() );

		Collection<Link> objs2 = meshLinker.findLinks("u3", "r3") ;
		assertThat( objs2.size(), is(0) ) ;


		LinkerObject obj2 = meshLinker.findLinkByID( obj.getID() ) ;
		assertThat( obj2, is(nullValue() )) ;
	}

}
