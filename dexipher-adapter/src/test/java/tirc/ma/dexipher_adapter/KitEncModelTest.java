package tirc.ma.dexipher_adapter;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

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

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.tool.rdbasst.ObjectConverter;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class KitEncModelTest {
	private static final Logger logger = LoggerFactory.getLogger( KitEncModelTest.class ) ;
	@Resource private AccountModel accountModel ;
	@Resource private KitEncModel kitEncModel ;
	private Session session ;
	
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.valueOf("RUO"), null ) ;
	}
//	@Test
	public void TC001() {
		logger.debug("create");
		KitEnc ke = new KitEnc();
		String kitEnceId = "kitEncB1";
		
		ke.setAppBranch(1);
		ke.setAppMajor1(2);
		ke.setAppMinor1(3);
		ke.setAppMinor2(4);
		ke.setAppName("kitEncB1 appName");
		ke.setCreatedTs(ObjectConverter.convert(LocalDateTime.now(), String.class));
		ke.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		ke.setId(kitEnceId);
		ke.setKitId("kitB1");
		ke.setKitName("kitEncB1 name");
		ke.setLotId1(11);
		ke.setLotId2(22);
		ke.setLotIdV2(null);
		ke.setLotNumber("51489");
		kitEncModel.create(session, ke);
		
		logger.debug("findByID");
		KitEnc foundKitEnc = kitEncModel.findByID(session, kitEnceId);
		assertNotNull(foundKitEnc);
		
		logger.debug("findAllKitEncIds");
		List<String> ids = kitEncModel.findAllKitEncIds(session);
		assertNotNull(ids);
		assertThat(ids.size(),is(2));
		
		logger.debug("deleteById");
		kitEncModel.deleteById(session, kitEnceId);
		foundKitEnc = kitEncModel.findByID(session, kitEnceId);
		assertThat( foundKitEnc, is(notNullValue()) ) ;
	}
//	@Test
	public void TC002() throws IOException {
	    File file = new File("D:\\PMS1\\dexipher-adapter\\src\\test\\resources\\APP FoodTest Kit ENC File_1.0.0.1473.enc");
	    InputStream is = new FileInputStream(file);
		kitEncModel.uploadKitEnc(session, "kitEncA1", is);
	}
//	@Test
	public void TC003() throws IOException {
	    
	    InputStream is = kitEncModel.downloadKitEnc(session, "kitEncA1");
	    
	    logger.warn("save inputstream");
	    byte[] buffer = new byte[is.available()];
	    is.read(buffer);
	    File file = new File("D:\\PMS1\\dexipher-adapter\\src\\test\\resources\\encFromServer.enc");
	    OutputStream outStream = new FileOutputStream(file);
	    outStream.write(buffer);	
	    outStream.close();
		
	}
	@Test
	public void TC004() throws IOException{
		KitEnc kitEnc = kitEncModel.findByID(session, "kitEncA1");
		System.out.println("KitEnc : "+new Gson().toJson(kitEnc));
	}
}
