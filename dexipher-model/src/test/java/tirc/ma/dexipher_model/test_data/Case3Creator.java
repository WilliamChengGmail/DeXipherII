package tirc.ma.dexipher_model.test_data;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.google.gson.Gson;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.DexipherModelConfig;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.PiMask;
import tirc.ma.dexipher_model.PiMaskModel;
import tirc.ma.dexipher_model.TestConfig;
import tirc.tool.rdbasst.ObjectConverter;

@RunWith(SpringRunner.class)
@SpringBootTest()
@EnableAspectJAutoProxy
@ContextConfiguration(classes={DexipherModelConfig.class, TestConfig.class})
@TestPropertySource("classpath:test.properties")
//@Transactional
public class Case3Creator  {
	@Resource private AccountModel accountModel ;
	@Resource private AssayModel assayModel ;
	@Autowired private PiMaskModel piMaskModel ;
	@Autowired private KitEncModel kitEncModel ;
	@Autowired private TestDataCreator rawAssayD ;
	@Autowired private TestDataCreator rawAssayE ;
	@Autowired private TestDataCreator rawAssayF ;
	@Autowired private TestDataCreator rawAssayG ;
	@Autowired private TestDataCreator rawAssayH ;
	@Autowired private TestDataCreator rawAssayI ;
	@Autowired private KitEncA kitEnc ;
	@Autowired private KitEncB kitEncB ;
	
	private Gson gson = new Gson(); 
	private Session session ;

	@Test
	public void TC001() throws Exception {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
		String timestamp = sdf.format(new Date());		
		String rawAssayId = "MD-"+ timestamp;
		//create session
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		
		//create kitEnc
		try {
			kitEnc.create(session, "" );
			createKitEncForV7(rawAssayId);
		}catch(DuplicateKeyException e) {
		}
		
		//create assay
		rawAssayD.create(session, rawAssayId);
	}
	
	@Test
	public void createReloadKitTest() {
		Session session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		// 2,4
		KitEnc kitEnc = new KitEnc();
		kitEnc.setId(UUID.randomUUID().toString());
		kitEnc.setKitId("14");
		kitEnc.setLotNumber("16222");
		kitEnc.setKitName("ReloadKit 2_4");
		kitEnc.setAppName("ReloadApp 2_4");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(118);
		kitEnc.setLotId2(209);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);
		
		// 8
		kitEnc = new KitEnc();
		kitEnc.setId(UUID.randomUUID().toString());
		kitEnc.setKitId("956");
		kitEnc.setLotNumber("16333");
		kitEnc.setKitName("ReloadKit 8");
		kitEnc.setAppName("ReloadApp 8");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(731);
		kitEnc.setLotId2(669);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);
		
		kitEnc = new KitEnc();
		kitEnc.setId(UUID.randomUUID().toString());
		kitEnc.setKitId("669");
		kitEnc.setLotNumber("16444");
		kitEnc.setKitName("ReloadKit 8-1");
		kitEnc.setAppName("ReloadApp 8-1");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(0);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(731);
		kitEnc.setLotId2(956);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);
	}

	
	/**
	 * 建立一個標準可預測的assay, 可用於MFI, 定性公式驗証用
	 */
	@Test
	public void TC002() throws Exception {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
		String timestamp = sdf.format(new Date());		
		String rawAssayId = "GoldenSample_" + timestamp;
								
		//create session
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		//create golden sample
		rawAssayE.create(session, rawAssayId);
//		Assay assay = assayModel.findAssayResult(session, rawAssayId + "0", -1, 4);
//		System.out.println(gson.toJson(assay));
	}
	
	/**
	 * 建立一個QUICKREAD, 並安排有意義的assay samples，可供驗証apply protocol sample描述驗証 
	 * 建立一個標準可預測的assay, 可用於MFI, 定性公式驗証用
	 */
	@Test
	public void TC003() throws Exception {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
		String timestamp = sdf.format(new Date());		
		String rawAssayId = "QuickReadSample_" + timestamp;
								
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		rawAssayF.create(session, rawAssayId);
	}
	
	private void createKitEncForV7(String rawAssayId) {	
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
	}
	/*
	1-95 正常塞對應的bead，對應至 KitA & KitB & KitC & unknown
	96 沒塞任何bead
	 */
	@Test
	public void TC004() throws Exception {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
		String timestamp = sdf.format(new Date());		
		String rawAssayId = "KitAssay" + timestamp;
								
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		rawAssayG.create(session, rawAssayId);
	}
	/*
	kit定性mapping test
	 */
	@Test
	public void TC005() throws Exception {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
		String timestamp = sdf.format(new Date());		
		String rawAssayId = "KitAssay" + timestamp;
								
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		
		//建立所需的KitEnc
//		kitEncB.create(session, "");
		//建立test data
		rawAssayH.create(session, rawAssayId);
	}
	/*
	kit定量mapping test
	 */
	@Test
	public void TC006() throws Exception {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss");
		String timestamp = sdf.format(new Date());		
		String rawAssayId = "KitAssay" + timestamp;
								
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, null ) ;
		
		//建立所需的KitEnc
//		kitEncB.create(session, "");
		//建立test data
		rawAssayI.create(session, rawAssayId);
	}
}
