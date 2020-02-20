package tirc.ma.dexipher_model.test_data;

import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.PiMask;
import tirc.ma.dexipher_model.PiMaskModel;
import tirc.ma.dexipher_model.TestConfig;

@RunWith(SpringRunner.class)
@SpringBootTest()
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
//@Transactional
public class Case1Creator  {
	@Resource private AccountModel accountModel ;
	@Autowired private TestDataCreator rawAssayA ;
	@Autowired private TestDataCreator rawAssayB ;
	@Autowired private TestDataCreator rawAssayC ;
	@Autowired private TestDataCreator rawAssayD ;
	@Autowired private TestDataCreator rawAssayE ;
	@Autowired private TestDataCreator panelA ;
	@Autowired private TestDataCreator panelB ;
	@Autowired private TestDataCreator protocolA ;
	@Autowired private TestDataCreator protocolB ;

	@Autowired private UserA userA ;
	@Autowired private UserB userB ;
	@Autowired private ManagerA managerA ;
	@Autowired private ManagerB managerB ;
	@Autowired private KitEncB kitEnc ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Autowired private PiMaskImport piMaskImport ;
	@Autowired private PiMaskModel piMaskModel ;
	@Autowired private KitEncModel kitEncModel ;
	private Session session ;

	@Before
	public void init() {
		jdbcTemplate.update("DELETE FROM assay WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM assay_sample WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM assay_well WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM bead WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM calibration WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM calibration_enc WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM data_object WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM kit_enc WHERE 1=1") ;
//		jdbcTemplate.update("DELETE FROM linker_link WHERE 1=1") ;
//		jdbcTemplate.update("DELETE FROM linker_node WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM logger WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM nickname WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM panel WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM panel_bead WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM pi_mask WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM protocol WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM protocol_bead_def WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM raw_assay WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM raw_assay_well WHERE 1=1") ;
		jdbcTemplate.update("DELETE FROM license WHERE 1=1") ;
	}

	@Test
	public void TC001() throws Exception {
		//create session
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		//create user
		userA.create(session, "au1" );
		userA.create(session, "au2" );
		userB.create(session, "bu1" );
		userB.create(session, "bu2" );
		managerA.create( session, "am1" );
		managerB.create( session, "bm1" );
		
		session = accountModel.createSession( "au1", "au1",  ELicense.RUO, null ) ;
		piMaskImport.create(session,"PICodeDB_20160201.csv");
		kitEnc.create(session, "" );
		panelA.create(session, "panelA1" );
		panelA.create(session, "panelA2" );
		panelA.create(session, "panelA3" );
		panelB.create(session, "panelB1" );
		panelB.create(session, "panelB2" );
		panelB.create(session, "panelB3" );
		protocolA.create(session, "protocol_A1" );
		protocolA.create(session, "protocol_A2" );
		protocolA.create(session, "protocol_A3" );
		protocolB.create(session, "protocol_B1" );
		protocolB.create(session, "protocol_B2" );
		protocolB.create(session, "protocol_B3" );
		
		rawAssayA.create(session, "assay_A1" );
		rawAssayB.create(session, "assay_B1" );
		rawAssayA.create(session, "assay_A2" );
		rawAssayB.create(session, "assay_B2" );
		rawAssayA.create(session, "assay_A3" );
		rawAssayB.create(session, "assay_B3" );
		rawAssayC.create(session, "assay_C1" );
		rawAssayE.create(session, "assay_E1" );
		
//		createDataForV7("assay_D1");
	}
	public void createDataForV7(String rawAssayId) {	
		//create PiMask
		PiMask piMask = new PiMask();
		piMask.setId("YQ_10");
		piMask.setBeadCode("669");
		piMask.setMaskGroup("YQ");
		piMaskModel.create(session, piMask);
		
		piMask = new PiMask();
		piMask.setId("YQ_20");
		piMask.setBeadCode("956");
		piMask.setMaskGroup("YQ");
		piMaskModel.create(session, piMask);
		
		piMask = new PiMask();
		piMask.setId("YQ_30");
		piMask.setBeadCode("731");
		piMask.setMaskGroup("YQ");
		piMaskModel.create(session, piMask);
		
		//create KitEnc
		KitEnc kitEnc = new KitEnc() ;
		kitEnc.setId( UUID.randomUUID().toString() );
		kitEnc.setKitId( "669" );
		kitEnc.setLotNumber( "102475" );
		kitEnc.setKitName( "Kit D" );
		kitEnc.setAppName( "App D" );
		kitEnc.setAppMajor1( 1 );
		kitEnc.setAppMinor1( 2 );
		kitEnc.setAppMinor2( 2 );
		kitEnc.setAppBranch( 567 );
		kitEnc.setLotId1( 956 );
		kitEnc.setLotId2( 731 );
		kitEnc.setExpirationDate( "2018-12-22" );
		kitEnc.setVersion(ERecognitionVersion.V7);
		kitEncModel.create(session, kitEnc);
		
		//create assay
		rawAssayD.create(session, rawAssayId);
	}
//	@Test
	public void TC002() throws Exception {
		//create session
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		//import piMask
		piMaskImport.create(session,"PICodeDB_20160201.csv");
	}

}
