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
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS021_FindLinkIDsByNodeIDs extends TestMethodCollector {
	@Resource private MeshLinker meshLinker ;
	@Resource private CreateTestData createTestData ;

	@Before
	public void init() {
		meshLinker.refresh();
		createTestData.create();
	}
	//@TestCaseInfo(input = "the id of an existing object", expected="object is found")
	@Test
	public void TC001() {
		Collection<String> linkIDs = meshLinker.findLinkIDsByNodeIDs( Arrays.asList("pg2", "pg4") ) ;
		assertThat( linkIDs.size(), is(8) ) ;
		assertThat( linkIDs, hasItems(
				is("app1_pg2")
				,is("pg4_pgm1")
				,is("pg4_pgm2")
				,is("pg2_pgm3")
				,is("pg2_pgm4")
				,is("pg2_pgm5")
				,is("pg2_pgm6")
				,is("app3_pg4")
				) );
	}
}
