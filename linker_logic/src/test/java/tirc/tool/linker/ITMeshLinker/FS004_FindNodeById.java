package tirc.tool.linker.ITMeshLinker;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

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
import tirc.tool.linker.User2;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS004_FindNodeById extends TestMethodCollector {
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
		User2 user = new User2( UUID.randomUUID().toString() ) ;
		user.setName("Befoo Lin");
		user.setEmail("befoo_lin@tirc.com.tw");
		user.setEmpCode("00003");
		user.setAccount("befoo");
		meshLinker.addNode(user);
		User2 user2 = (User2) meshLinker.findNodeByID(user.getID()) ;
		assertThat( user2.getID(), is(user.getID()) ) ;
		assertThat( user2.getName(), is(user.getName()) ) ;
		assertThat( user2.getAccount(), is(user.getAccount()) ) ;
		assertThat( user2.getEmail(), is(user.getEmail()) ) ;
		assertThat( user2.getEmpCode(), is(user.getEmpCode()) ) ;
	}
}
