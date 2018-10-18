package tirc.ma.dexipher_model.log;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThan;
import static org.junit.Assert.assertThat;

import java.time.LocalDate;
import java.time.Month;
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
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.ESourceType;
import tirc.ma.dexipher_model.Log;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.TestConfig;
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
@TestFeatureInfo(id="FS004", desc = "findByFilter method")
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_model.LogModelImpl.class, type=TestType.Integration )
public class FS004_FindByFilter extends TestMethodCollector {
	@Resource private AccountModel accountModel ;
	@Resource private LogModel logModel ;
	private Session session ;
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN,  ELicense.RUO, null ) ;
	}

	@Test
	@TestCaseInfo(input = "id", expected="find log")
	public void TC001() throws Exception {		

		String instrumentSn = null;
		String dexipherSn = null;
		ELogType logType = ELogType.OPERATION;
		String packageName = null;
		String sourceType = null;
		EAction action = null;
		String detail = null;
		String account = null;
		LocalDate begin = LocalDate.of(2018, Month.MARCH, 1);
		LocalDate end = LocalDate.of(2019, Month.MARCH, 10);
		String nickname = null;
		String sourceId = null;
		List<Log> logs = logModel.findByFilter(session,instrumentSn, dexipherSn,
				logType, packageName,sourceType, action, detail, account, begin, end, nickname,sourceId);
		
		assertThat(logs,is(notNullValue()));
		assertThat( logs.size() , greaterThan(0));
	}
}
