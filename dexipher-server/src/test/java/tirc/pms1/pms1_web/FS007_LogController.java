package tirc.pms1.pms1_web;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.test.context.junit4.SpringRunner;

import com.google.gson.Gson;

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.EAction;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.ESourceType;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.Log;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.test_tool.TestCaseInfo;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootConfiguration
@EnableAspectJAutoProxy
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.dexipher_server.service.LogController.class, type=TestType.Integration )
public class FS007_LogController extends TestMethodCollector{
	private Session session;
	private Gson gson = new Gson();
	private String logId = "test_log_ID";
	@Before
	public void init() {
		//CREATE SESSION
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("userID", AccountModel.PLEXBIO_ADMIN);
		map.put("password", AccountModel.PLEXBIO_ADMIN);
		map.put("licenseType", ELicense.RUO);
		map.put("sn", null);
		
		try {
			String response = Util.sendRequest(null,"POST","common/session",null,gson.toJson(map));
			if(response != null) {
				session = gson.fromJson(response, Session.class);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	@Test
	@TestCaseInfo(desc="create log")
	public void TC001() throws Exception {
		//create log object
		Log log = new Log();
		log.setId(logId);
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
		
		String method = "POST";
		String url = "api/log";
		Util.sendRequest(session,method,url,null,gson.toJson(log));
	}
	@Test
	@TestCaseInfo(desc="find log by id")
	public void TC002() throws Exception {
		String method = "GET";
		String url = "api/log/" + logId;
		Log log = null;
		
		String response = Util.sendRequest(session, method, url, null, null);
		
		if(response != null) {
			log = gson.fromJson(response, Log.class);
		}	
		System.out.println("Log : "+gson.toJson(log));
		assertThat(log,is(notNullValue()));
	}
	@Test
	@TestCaseInfo(desc="delete log by id")
	public void TC003() throws Exception {
		String method = "DELETE";
		String url = "api/log/" + logId;
		
		Util.sendRequest(session, method, url, null, null);
	}
}