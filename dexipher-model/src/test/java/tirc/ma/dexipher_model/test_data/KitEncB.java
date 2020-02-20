package tirc.ma.dexipher_model.test_data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.springframework.stereotype.Component;

import tirc.authority.Session;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.KitEnc;
import tirc.ma.dexipher_model.KitEncModel;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.tool.rdbasst.ObjectConverter;

@Component
public class KitEncB implements TestDataCreator {
	@Resource private KitEncModel kitEncModel ;

	public void create( Session session, String id) {
		//Kit A
		KitEnc kitEnc = new KitEnc() ;
		kitEnc.setId("KIT_A");
		kitEnc.setKitId("114");
		kitEnc.setLotNumber("11320");
		kitEnc.setKitName("Kit A");
		kitEnc.setAppName("App A");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(1009);
		kitEnc.setLotId2(1001);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);
		

		//Kit B
		kitEnc.setId("KIT_B");
		kitEnc.setKitId("14");
		kitEnc.setLotNumber("11345");
		kitEnc.setKitName("Kit B");
		kitEnc.setAppName("App B");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(118);
		kitEnc.setLotId2(209);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);		
		
		//Kit C
		kitEnc.setId("KIT_C");
		kitEnc.setKitId("161");
		kitEnc.setLotNumber("11470");
		kitEnc.setKitName("Kit C");
		kitEnc.setAppName("App C");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(272);
		kitEnc.setLotId2(367);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);				
		
		//Kit D
		kitEnc = new KitEnc() ;
		kitEnc.setId("KIT_D");
		kitEnc.setKitId("320");
		kitEnc.setLotNumber("12458");
		kitEnc.setKitName("Kit D");
		kitEnc.setAppName("App D");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(300);
		kitEnc.setLotId2(927);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);
		
		//Kit E
		kitEnc = new KitEnc() ;
		kitEnc.setId("KIT_E");
		kitEnc.setKitId("332");
		kitEnc.setLotNumber("13451");
		kitEnc.setKitName("Kit E");
		kitEnc.setAppName("App E");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(294);
		kitEnc.setLotId2(802);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);
		
		//Kit F
		kitEnc = new KitEnc() ;
		kitEnc.setId("KIT_F");
		kitEnc.setKitId("451");
		kitEnc.setLotNumber("12789");
		kitEnc.setKitName("Kit F");
		kitEnc.setAppName("App F");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(541);
		kitEnc.setLotId2(984);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);
		
		//Kit F-1
		kitEnc = new KitEnc() ;
		kitEnc.setId("KIT_F_1");
		kitEnc.setKitId("1021");
		kitEnc.setLotNumber("12790");
		kitEnc.setKitName("Kit F-1");
		kitEnc.setAppName("App F");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(541);
		kitEnc.setLotId2(984);
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);
	}
}
