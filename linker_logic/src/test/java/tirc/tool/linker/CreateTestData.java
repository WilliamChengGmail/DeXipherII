package tirc.tool.linker;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

import java.util.UUID;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;
import org.junit.runners.MethodSorters;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.linker.MeshLinker;
import tirc.tool.test_tool.CaseResultCollector;

public class CreateTestData {
	@Autowired private MeshLinker meshLinker ;
	@Autowired private JdbcTemplate jdbcTemplate ;

	public void create() {
		jdbcTemplate.update("DELETE FROM test_linker_node WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM test_linker_link WHERE 1=1") ;

		Application app1 = new Application( "app1" ) ;
		app1.setName("Application 1");

		Application app2 = new Application( "app2" ) ;
		app2.setName("Application 2");

		Application app3 = new Application( "app3" ) ;
		app3.setName("Application 3");

		ProgramGroup pg1 = new ProgramGroup( "pg1" ) ;
		ProgramGroup pg2 = new ProgramGroup( "pg2" ) ;
		ProgramGroup pg3 = new ProgramGroup( "pg3" ) ;
		ProgramGroup pg4 = new ProgramGroup( "pg4" ) ;
		ProgramGroup pg5 = new ProgramGroup( "pg5" ) ;

		Program pgm1 = new Program( "pgm1" ) ;
		Program pgm2 = new Program( "pgm2" ) ;
		Program pgm3 = new Program( "pgm3" ) ;
		Program pgm4 = new Program( "pgm4" ) ;
		Program pgm5 = new Program( "pgm5" ) ;
		Program pgm6 = new Program( "pgm6" ) ;

		MethodPrivilege mp1 = new MethodPrivilege( "mp1" ) ;
		MethodPrivilege mp2 = new MethodPrivilege( "mp2" ) ;
		MethodPrivilege mp3 = new MethodPrivilege( "mp3" ) ;
		MethodPrivilege mp4 = new MethodPrivilege( "mp4" ) ;

		Privilege p1 = new Privilege( "p1" ) ;
		Privilege p2 = new Privilege( "p2" ) ;
		Privilege p3 = new Privilege( "p3" ) ;
		Privilege p4 = new Privilege( "p4" ) ;

		Role r1 = new Role( "r1" ) ;
		Role r2 = new Role( "r2" ) ;
		Role r3 = new Role( "r3" ) ;

		User2 u1 = new User2( "u1" ) ;
		u1.setAccount("anderson");
		u1.setEmail("anderson_yeh@tirc.com.tw");
		u1.setEmpCode("203");
		u1.setUserName("Anderson Yeh");
		User2 u2 = new User2( "u2" ) ;
		u2.setAccount("nick");
		u2.setEmail("nick_tsai@tirc.com.tw");
		u2.setEmpCode("202");
		u2.setUserName("Nick Tsai");
		User2 u3 = new User2( "u3" ) ;
		u3.setAccount("jim");
		u3.setEmail("jim_chen@tirc.com.tw");
		u3.setEmpCode("257");
		u3.setUserName("Jim Chen");
		User2 u4 = new User2( "u4" ) ;
		u4.setAccount("evan");
		u4.setEmail("evan_huang@tirc.com.tw");
		u4.setEmpCode("253");
		u4.setUserName("Jim Chen");

		DataRole dr1 = new DataRole( "dr1" ) ;
		DataRole dr2 = new DataRole( "dr2" ) ;
		DataRole dr3 = new DataRole( "dr3" ) ;

		meshLinker.addNode( app1 );
		meshLinker.addNode( app2 );
		meshLinker.addNode( app3 );

		meshLinker.addNode( pg1 );
		meshLinker.addNode( pg2 );
		meshLinker.addNode( pg3 );
		meshLinker.addNode( pg4 );
		meshLinker.addNode( pg5 );

		meshLinker.addNode( pgm1 );
		meshLinker.addNode( pgm2 );
		meshLinker.addNode( pgm3 );
		meshLinker.addNode( pgm4 );
		meshLinker.addNode( pgm5 );
		meshLinker.addNode( pgm6 );

		meshLinker.addNode( mp1 );
		meshLinker.addNode( mp2 );
		meshLinker.addNode( mp3 );
		meshLinker.addNode( mp4 );

		meshLinker.addNode( p1 );
		meshLinker.addNode( p2 );
		meshLinker.addNode( p3 );
		meshLinker.addNode( p4 );

		meshLinker.addNode( r1 );
		meshLinker.addNode( r2 );
		meshLinker.addNode( r3 );

		meshLinker.addNode( u1 );
		meshLinker.addNode( u2 );
		meshLinker.addNode( u3 );
		meshLinker.addNode( u4 );

		meshLinker.addNode( dr1 );
		meshLinker.addNode( dr2 );
		meshLinker.addNode( dr3 );

		meshLinker.addLink( app1.getID(),pg1.getID(), new AuthorityLink("app1_pg1") );
		meshLinker.addLink( app1.getID(),pg2.getID(), new AuthorityLink("app1_pg2") );
		meshLinker.addLink( app1.getID(),pg3.getID(), new AuthorityLink("app1_pg3") );
		meshLinker.addLink( app3.getID(),pg4.getID(), new AuthorityLink("app3_pg4") );
		meshLinker.addLink( app3.getID(),pg5.getID(), new AuthorityLink("app3_pg5") );

		meshLinker.addLink( pg2.getID(),pgm3.getID(), new AuthorityLink("pg2_pgm3") );
		meshLinker.addLink( pg2.getID(),pgm4.getID(), new AuthorityLink("pg2_pgm4") );
		meshLinker.addLink( pg2.getID(),pgm5.getID(), new AuthorityLink("pg2_pgm5") );
		meshLinker.addLink( pg2.getID(),pgm6.getID(), new AuthorityLink("pg2_pgm6") );
		meshLinker.addLink( pg4.getID(),pgm1.getID(), new AuthorityLink("pg4_pgm1") );
		meshLinker.addLink( pg4.getID(),pgm2.getID(), new AuthorityLink("pg4_pgm2") );

		meshLinker.addLink( pgm3.getID(),p1.getID(), new AuthorityLink("pgm3_p1") );
		meshLinker.addLink( pgm3.getID(),p2.getID(), new AuthorityLink("pgm3_p2") );
		meshLinker.addLink( pgm6.getID(),p4.getID(), new AuthorityLink("pgm6_p4") );

		meshLinker.addLink( mp1.getID(),p1.getID(), new AuthorityLink("mp1_p1") );
		meshLinker.addLink( mp2.getID(),p2.getID(), new AuthorityLink("mp2_p2") );
		meshLinker.addLink( mp3.getID(),p3.getID(), new AuthorityLink("mp3_p3") );
		meshLinker.addLink( mp4.getID(),p4.getID(), new AuthorityLink("mp4_p4") );
		meshLinker.addLink( mp2.getID(),p1.getID(), new AuthorityLink("mp2_p1") );

		meshLinker.addLink( p1.getID(),r3.getID(), new AuthorityLink("p1_r3") );
		meshLinker.addLink( p3.getID(),r3.getID(), new AuthorityLink("p3_r3") );
		meshLinker.addLink( p2.getID(),r1.getID(), new AuthorityLink("p2_r1") );
		meshLinker.addLink( p4.getID(),r1.getID(), new AuthorityLink("p4_r1") );

		meshLinker.addLink( r1.getID(),r2.getID(), new AuthorityLink("r1_r2") );
		meshLinker.addLink( r1.getID(),u1.getID(), new AuthorityLink("role") );
		meshLinker.addLink( r3.getID(),r2.getID(), new AuthorityLink("r3_r2") );
		meshLinker.addLink( r3.getID(),u3.getID(), new AuthorityLink("r3_u3") );
		meshLinker.addLink( r3.getID(),u4.getID(), new AuthorityLink("r3_u4") );
		meshLinker.addLink( r2.getID(),u2.getID(), new AuthorityLink("r2_u2") );

		meshLinker.addLink( dr1.getID(),u1.getID(), new DataAuthorityLink("dataRole").setName("Test") );
		meshLinker.addLink( dr2.getID(),u2.getID(), new DataAuthorityLink("dr2_u2") );
		meshLinker.addLink( dr2.getID(),dr1.getID(), new DataAuthorityLink("dr2_dr1") );
		meshLinker.addLink( dr3.getID(),u3.getID(), new DataAuthorityLink("dr3_u3") );
		meshLinker.addLink( dr3.getID(),u4.getID(), new DataAuthorityLink("dr3_u4") );
		meshLinker.addLink( dr3.getID(),dr1.getID(), new DataAuthorityLink("dr3_dr1") );

	}


}
