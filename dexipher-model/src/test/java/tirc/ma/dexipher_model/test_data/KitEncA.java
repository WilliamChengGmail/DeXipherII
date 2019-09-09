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
public class KitEncA implements TestDataCreator {
	@Resource private KitEncModel kitEncModel ;

	public void create( Session session, String id) {
		//Kit A
		KitEnc kitEnc = new KitEnc() ;
		kitEnc.setId(UUID.randomUUID().toString());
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
		
		//Kit A-2
		kitEnc.setId(UUID.randomUUID().toString());
		kitEnc.setKitId("906");
		kitEnc.setLotNumber("11321");
		kitEnc.setKitName("Kit A-1");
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
		kitEnc.setId(UUID.randomUUID().toString());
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
		kitEnc.setLotIdV2("[[\"281\",\"450\",\"518\",\"77\",\"11\",\"22\"]]");
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);		
		
		//Kit C
		kitEnc.setId(UUID.randomUUID().toString());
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
		kitEnc.setLotIdV2("[[\"272\",\"367\",\"161\",\"48\",\"268\",\"151\",\"844\"],[\"272\",\"367\",\"161\",\"48\",\"151\",\"844\"]]");
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);			
		
		//Kit C-2
		kitEnc.setId(UUID.randomUUID().toString());
		kitEnc.setKitId("48");
		kitEnc.setLotNumber("11475");
		kitEnc.setKitName("Kit C-1");
		kitEnc.setAppName("App C");
		kitEnc.setAppMajor1(1);
		kitEnc.setAppMinor1(2);
		kitEnc.setAppMinor2(3);
		kitEnc.setAppBranch(1);
		kitEnc.setLotId1(272);
		kitEnc.setLotId2(367);
		kitEnc.setLotIdV2("[[\"272\",\"367\",\"161\",\"268\",\"151\",\"844\"]]"); //少48
		kitEnc.setExpirationDate(ObjectConverter.convert(LocalDate.now(), String.class));
		kitEnc.setVersion(ERecognitionVersion.V6);
		kitEncModel.create(session, kitEnc);	
	}
}
