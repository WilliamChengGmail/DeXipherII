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

import com.google.gson.Gson;

import org.junit.runners.MethodSorters;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
import tirc.tool.linker.CreateTestData;
import tirc.tool.linker.MeshLinker;
import tirc.tool.linker.NotFoundException;
import tirc.tool.linker.User;
import tirc.tool.linker.User2;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS003_UpdateNode extends TestMethodCollector {
	@Resource private MeshLinker meshLinker ;
	@Resource private CreateTestData createTestData ;

	@Before
	public void init() {
		meshLinker.refresh();
		createTestData.create();
	}
	//@TestCaseInfo(input = "an existing object", expected="the object is updated")
	@Test
	public void TC001() {
		User2 user = (User2) meshLinker.findNodeByID("u1") ;
		user.setName("Befoo Lin");
		user.setEmail("befoo_lin@tirc.com.tw");
		user.setEmpCode("00003");
		user.setAccount("befoo");
		user.getGrantedDataRoles().add("user");
		user.getGrantedDataRoles().add("manager");
		meshLinker.updateNode(user);
		User2 user2 = (User2) meshLinker.findNodeByID( user.getID() ) ;
		Gson gson = new Gson() ;
		String json = gson.toJson(user) ;
		String json2 = gson.toJson(user2) ;
		System.out.println( json );
		System.out.println( json2 );
		assertThat( json, is(json2) ) ;
		assertThat( user2.getID(), is(user.getID()) ) ;
		assertThat( user2.getName(), is(user.getName()) ) ;
		assertThat( user2.getAccount(), is(user.getAccount()) ) ;
		assertThat( user2.getEmail(), is(user.getEmail()) ) ;
		assertThat( user2.getEmpCode(), is(user.getEmpCode()) ) ;
	}

	//@TestCaseInfo(input = "a non-existent object", expected="NotFoundException")
	@Test(expected=NotFoundException.class)
	public void TC002() {
		User user = new User( UUID.randomUUID().toString() ) ;
		meshLinker.updateNode( user );
	}
}
