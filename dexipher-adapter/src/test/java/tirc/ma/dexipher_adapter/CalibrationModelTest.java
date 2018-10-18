package tirc.ma.dexipher_adapter;

import javax.annotation.Resource;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import org.junit.FixMethodOrder;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Calibration;
import tirc.ma.dexipher_model.CalibrationEnc;
import tirc.ma.dexipher_model.CalibrationModel;
import tirc.ma.dexipher_model.ELicense;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class CalibrationModelTest {
	private static final Logger logger = LoggerFactory.getLogger( CalibrationModelTest.class ) ;
	@Resource(name="accountAdapterModelImpl") private AccountModel accountModel ;
	@Resource(name="calibrationAdapterModelImpl") private CalibrationModel calibrationModel ;
	private Session session ;
	
	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.valueOf("RUO"), null ) ;
	}
	@Test
	public void TC001() {
		logger.debug("createEnc");
		CalibrationEnc ce = new CalibrationEnc() ;
		ce.setId("abc");
		ce.setKitId("kit_id");
		ce.setLotNumber("lotNumber");
		ce.setInstrumentModel("Plex100") ;
		ce.setLotId1(3);
		ce.setLotId2(5);
		ce.setSignalValue(new double[]{12,12,51,65,84,32} );
		ce.setUpperLimit(new double[]{12,12,51,65,84,32} );
		ce.setLowerLimit(new double[]{12,12,51,65,84,32} );
		ce.setExpirationDate("2017-12-30 12:45:00.000");
		calibrationModel.createEnc(session, ce );
		
		logger.debug("findEnc");
		CalibrationEnc foundCE = calibrationModel.findEnc(session,"Plex100",3,5);
		
		assertThat( foundCE, is(notNullValue() )) ;
		
		assertNotNull(foundCE);
		assertEquals("kit_id",foundCE.getKitId());
		assertEquals(3,foundCE.getLotId1());
		
		logger.debug("findById");
		foundCE = calibrationModel.findById(session,"abc");
		assertNotNull(foundCE);
		assertEquals("kit_id",foundCE.getKitId());
		assertEquals(3,foundCE.getLotId1());
		
		logger.debug("findAllEncIds");
		List<String> ids = calibrationModel.findAllEncIds(session);
		assertNotNull(ids);
		logger.debug("ids : "+ids);
	}
//	@Test
	public void TC002() {
		Calibration calibration = new Calibration() ;
		calibration.setId("abc");
		calibration.setKitId("kit_id");
		calibration.setInstrumentModel("Plex100");
		calibration.setInstrumentSN("12354") ;
		calibration.setCalibrationFactor( 0.5f ) ;
		calibration.setCalibrationBlank(123);
		calibration.setCreatorId("123");
		calibration.setCreatorName("befoo");
		calibrationModel.createCalibration(session, calibration );
	}
}
