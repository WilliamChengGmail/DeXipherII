package tirc.ma.dexipher_model.protocol;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.time.LocalDate;
import java.util.List;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.ProtocolAbstract;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@TestPropertySource("classpath:test.properties")
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})

@TestFeatureInfo(id="FS003", desc = "find method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.ProtocolModelImpl.class, type=TestType.Integration )
public class FS003_Find extends TestMethodCollector {
	@Resource private ProtocolModel protocolModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "null condition", expected="all protocols")
	public void TC001() throws Exception {
		session = accountModel.createSession( "au1", "au1",  ELicense.RUO, null ) ;
		List<String> ids = protocolModel.find(session, null, null, null, null, null, null ) ;
		for( String id : ids ) {
			ProtocolAbstract pa = protocolModel.findAbstractByID(session, id ) ;
			System.out.println(pa) ;
		}
		assertThat( ids, is(notNullValue()) ) ;
		assertThat( ids.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "QUALITATIVE type condition", expected="QUALITATIVE type protocols")
	public void TC002() throws Exception {
		List<String> ids = protocolModel.find(session, EProtocolType.QUALITATIVE, null, null, null, null, null ) ;
		for( String id : ids ) {
			ProtocolAbstract pa = protocolModel.findAbstractByID(session, id ) ;
			System.out.println(pa) ;
		}
		assertThat( ids, is(notNullValue()) ) ;
		assertThat( ids.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "protocol Name='1'", expected="like '%1%' protocols")
	public void TC003() throws Exception {
		List<String> ids = protocolModel.find(session, null, "1", null, null, null, null ) ;
		for( String id : ids ) {
			ProtocolAbstract pa = protocolModel.findAbstractByID(session, id ) ;
			System.out.println(pa) ;
		}
		assertThat( ids, is(notNullValue()) ) ;
		assertThat( ids.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "owner='au1'", expected="au1 protocols")
	public void TC004() throws Exception {
		List<String> ids = protocolModel.find(session, null, null, "au1", null, null, null ) ;
		for( String id : ids ) {
			ProtocolAbstract pa = protocolModel.findAbstractByID(session, id ) ;
			System.out.println(pa) ;
		}
		assertThat( ids, is(notNullValue()) ) ;
		assertThat( ids.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "dataGroup ='A'", expected="'A' Group protocols")
	public void TC005() throws Exception {
		List<String> ids = protocolModel.find(session, null, null, null, "A", null, null ) ;
		for( String id : ids ) {
			ProtocolAbstract pa = protocolModel.findAbstractByID(session, id ) ;
			System.out.println(pa) ;
		}
		assertThat( ids, is(notNullValue()) ) ;
		assertThat( ids.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "dataGroup ='A' and owner='au1'", expected="'A' Group and au1's protocols")
	public void TC006() throws Exception {
		List<String> ids = protocolModel.find(session, null, null, "au1", "A", null, null ) ;
		for( String id : ids ) {
			ProtocolAbstract pa = protocolModel.findAbstractByID(session, id ) ;
			System.out.println(pa) ;
		}
		assertThat( ids, is(notNullValue()) ) ;
		assertThat( ids.size() , greaterThan(0));
	}

	@Test
	@TestCaseInfo(input = "dataGroup ='A' and owner='au1'", expected="'A' Group and au1's protocols")
	public void TC007() throws Exception {
		LocalDate begin = LocalDate.of(2017, 1, 1 ) ;
		LocalDate end = LocalDate.of(2020, 2, 28 ) ;
		List<String> ids = protocolModel.find(session, null, null, "au1", "A", begin, end ) ;
		for( String id : ids ) {
			ProtocolAbstract pa = protocolModel.findAbstractByID(session, id ) ;
			System.out.println(pa) ;
		}
		assertThat( ids, is(notNullValue()) ) ;
		assertThat( ids.size() , greaterThan(0));
	}
}
