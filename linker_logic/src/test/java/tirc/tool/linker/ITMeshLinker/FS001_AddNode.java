package tirc.tool.linker.ITMeshLinker;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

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

import com.google.gson.Gson;

import org.junit.runners.MethodSorters;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;
import tirc.tool.linker.CreateTestData;
import tirc.tool.linker.DuplicateException;
import tirc.tool.linker.MeshLinker;
import tirc.tool.linker.User2;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@ContextConfiguration("classpath:MeshLinker-test-config.xml")
@TestPropertySource("classpath:test.properties")
@Transactional
@TestReportInfo( target=tirc.tool.linker.MeshLinker.class, type=TestType.Integration )
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class FS001_AddNode extends TestMethodCollector {
	@Autowired private MeshLinker meshLinker ;
	@Resource private CreateTestData createTestData ;

	@Before
	public void init() {
		meshLinker.refresh();
		createTestData.create();
	}
	//@TestCaseInfo(input = "a User object", expected="adds a user" )
	@Test
	public void TC002() {
		User2 user = new User2( UUID.randomUUID().toString() ) ;
		user.setName("Befoo Lin");
		user.setEmail("befoo_lin@tirc.com.tw");
		user.setEmpCode("00003");
		user.setAccount("befoo");
		user.getGrantedDataRoles().add("user");
		user.getGrantedDataRoles().add("manager");
		meshLinker.addNode(user);
		User2 user2 = (User2) meshLinker.findNodeByID(user.getID()) ;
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

	//@TestCaseInfo(input = "a User object with a duplicate account value", expected="adds nothing and gets DuplicateException")
	@Test(expected = DuplicateException.class)
	public void TC003() {
		User2 user = new User2() ;
		user.setID(UUID.randomUUID().toString());
		user.setAccount("befoo");
		System.out.println(user);
		meshLinker.addNode(user);

		user = new User2() ;
		user.setID(UUID.randomUUID().toString());
		user.setAccount("befoo");
		System.out.println(user);
		meshLinker.addNode(user);
	}

	//@TestCaseInfo(input = "a User with a duplicate email value", expected="adds nothing and gets DuplicateException")
	@Test(expected = DuplicateException.class)
	public void TC004() {
		User2 user = new User2() ;
		user.setID(UUID.randomUUID().toString());
		user.setEmail("befoo_lin@tirc.com.tw");
		meshLinker.addNode(user);

		user = new User2() ;
		user.setID(UUID.randomUUID().toString());
		user.setEmail("befoo_lin@tirc.com.tw");
		meshLinker.addNode(user);
	}

	//@TestCaseInfo(input = "a User object with a duplicate EmpCode value", expected="adds nothing and gets DuplicateException")
	@Test(expected = DuplicateException.class)
	public void TC005() {
		User2 user = new User2() ;
		user.setID(UUID.randomUUID().toString());
		user.setEmpCode("00006");
		meshLinker.addNode(user);

		user = new User2() ;
		user.setID(UUID.randomUUID().toString());
		user.setEmpCode("00006");
		meshLinker.addNode(user);
	}

	//@TestCaseInfo(input = "a User with a duplicate id value", expected="adds nothing and gets DuplicateException")
	@Test(expected = DuplicateException.class)
	public void TC006() {
		User2 user = new User2() ;
		user.setID(UUID.randomUUID().toString());
		meshLinker.addNode(user);
		meshLinker.addNode(user);
	}

}
