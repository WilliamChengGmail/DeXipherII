package tirc.ma.dexipher_adapter;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.ClientInfo;
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.ESourceType;
import tirc.ma.dexipher_model.LogModel;
import tirc.ma.dexipher_model.Nickname;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class LogModelTest extends CaseResultCollector{
	private static final Logger logger = LoggerFactory.getLogger( LogModelTest.class ) ;
	@Resource private LogModel logModel ;
	@Resource private AccountModel accountModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.valueOf("RUO"), "dexipher_sn_0327" ) ;
	}
//	@Test
	public void TC001() {
		logger.debug("***  setNickname ***");
		Nickname nickname = new Nickname();
		nickname.setId(session.getSn());
		nickname.setValue("dexipher_sn_0327_nickname");
		logModel.setNickname(session, nickname);
		
		logger.debug("***  getNickname ***");
		String name = logModel.getNickname(session, session.getSn());
		System.out.println(name);
	}
//	@Test
	public void TC02() {
		logger.debug("***  findByFilter ***");
		String id = "234";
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
		String nickname = "client";
		String sourceId = null;
		logModel.findByFilter(session,instrumentSn, dexipherSn, logType,packageName,sourceType, action, detail, account, begin, end, nickname,sourceId);
	}
//	@Test
	public void TC03() {
		logger.debug("***  findAllDexipherSn ***");
		List<String> ids = logModel.findAllDexipherSn(session);
		System.out.println(ids);
		logger.debug("***  findAllInstrumentSn ***");
		ids = logModel.findAllInstrumentSn(session);
		System.out.println(ids);
		
	}
	@Test
	public void TC04() {
		logger.debug("ServerInfo : "+logModel.getServerInfo());
	}
}
