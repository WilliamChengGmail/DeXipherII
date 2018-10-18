package tirc.ma.dexipher_model.log;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.Assert.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.ESourceType;
import tirc.ma.dexipher_model.Log;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestFeatureInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
@TestFeatureInfo(id="FS008", desc = "findAllInstrumentSn method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.LogModelImpl.class, type=TestType.Integration )
public class FS008_FindAllInstrumentSn extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private LogModel logModel ;
	private Session session ;
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, "dexipher_sn_123" ) ;
		
		Log log = new Log();
		String id = UUID.randomUUID().toString(); 
		log.setId(id);
		log.setAccount(session.getAccount());
		log.setAction(EAction.LOGIN);
		log.setDetail("create test log");
		log.setDexipherSn("dexipherSn7814");
		log.setInstrumentSn("Instrument_sn_78423");
		log.setLogType(ELogType.OPERATION);
		log.setSourceId("test log");
		log.setSourceType(Session.class.getName());
		log.setCreatedTs(ObjectConverter.convert(LocalDateTime.now(), String.class));
		log.setNickname("test_nickname");
		
		logModel.create(log);
	}

	@Test
	@TestCaseInfo(input = "", expected="instrument sn")
	public void TC001() throws Exception {
		List<String> ids = logModel.findAllInstrumentSn(session);
		assertThat(ids,is(notNullValue()));
		assertThat( ids.size() , greaterThan(0));
		System.out.println(ids);
	}
}
