package tirc.ma.dexipher_model.test_data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Component;

import tirc.authority.Session;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;

//2020.2 CR for KitEnc Mapping Rules (定性)
@Component
public class RawAssayH implements TestDataCreator {
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AssayModel assayModel ;
	String[] kitAStr = new String[] {"114", "1009", "1001"};
	String[] kitBStr = new String[] {"14", "118", "209"};
	String[] kitCStr = new String[] {"161", "272", "367"};
	String[] kitDStr = new String[] {"320", "300", "927"};
	String[] kitEStr = new String[] {"332", "294", "802"};
	String[] kitFStr = new String[] {"451", "1021", "541", "984"};
	String[] unknownStr = new String[] {"283", "294", "802"};
	
	public void create( Session session, String rawAssayId ) {
		buildTC01(session, rawAssayId+"TC01");
		buildTC02(session, rawAssayId+"TC02");
		buildTC03(session, rawAssayId+"TC03");
		buildTC04(session, rawAssayId+"TC04");
		buildTC05(session, rawAssayId+"TC05");
	}
	
	private void buildTC01(Session session, String rawAssayId){
		//create assay
		RawAssay rawAssay = buildRawAssay(rawAssayId);
		
		Assay assay = new Assay() ;
		assay.setId( rawAssayId + "0" );
		assay.setRawAssayId( rawAssay.getId() );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.LAYOUT_KIT );
		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples(assaySamples);

		/*
		Case 1 - 正確
		S1 PC1 NC1 - KitA  (不可選)
		S2 PC2 NC2 - KitB  (不可選)
		S9                - KitF & KitF-1 (F & F-1)
		 */
		//KitA
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 1, 0)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 1, 1)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 1, 2)) ;
		//KitB
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 2, 12)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 2, 13)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 2, 14)) ;
		//KitF
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 9, 24)) ;
		
		assayModel.createAssay(session, assay);
		
		//upload beads
		uploadBead(session, rawAssayId, kitAStr, 0, 1, 2);
		uploadBead(session, rawAssayId, kitBStr, 12, 13, 14);
		uploadBead(session, rawAssayId, kitFStr, 24);
	}
	private void buildTC02(Session session, String rawAssayId){
		//create assay
		RawAssay rawAssay = buildRawAssay(rawAssayId);
		
		Assay assay = new Assay() ;
		assay.setId( rawAssayId + "0" );
		assay.setRawAssayId( rawAssay.getId() );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.LAYOUT_KIT );
		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples(assaySamples);

		/*
		Case 2 - 主動配對(NC/PC被視為其他Kit)
		S1 PC1          - KitA  (可選A~F)  Complete
		S2 NC1         - KitB  (可選A~F)   Complete
		NC2              - KitC  (可選A~D)  => 主動配給 A (須從incomplete list移除)
		PC2               - KitD  (可選A~D) => 主動配給 B  (須從incomplete list 移除)
		S3 PC3 NC3  - KitE   (不可選) 
		S9                 - KitF & KitF-1 (F & F-1)
		 */
		
		//KitA
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 1, 0)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 1, 1)) ;
		//KitB
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 2, 12)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 1, 13)) ;
		//KitC
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 2, 24)) ;
		//KitD
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 2, 36)) ;
		//KitE
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 3, 48)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 3, 49)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 3, 50)) ;
		//KitF
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 9, 60)) ;
		
		assayModel.createAssay(session, assay);
		
		//upload beads
		uploadBead(session, rawAssayId, kitAStr, 0, 1);
		uploadBead(session, rawAssayId, kitBStr, 12, 13);
		uploadBead(session, rawAssayId, kitCStr, 24);
		uploadBead(session, rawAssayId, kitDStr, 36);
		uploadBead(session, rawAssayId, kitEStr, 48, 49, 50);
		uploadBead(session, rawAssayId, kitFStr, 60);		
	}
	private void buildTC03(Session session, String rawAssayId){
		//create assay
		RawAssay rawAssay = buildRawAssay(rawAssayId);
		
		Assay assay = new Assay() ;
		assay.setId( rawAssayId + "0" );
		assay.setRawAssayId( rawAssay.getId() );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.LAYOUT_KIT );
		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples(assaySamples);

		/*
		Case 3 - 主動配對(NC/PC/PC為Unknown或Error)
		S1 PC1          - KitA  (可選A~F)   Complete
		S2 NC1         - KitB   (可選A~F)   Complete
		NC2              - Unknown  (可選A~B)  => 主動配給 A
		PC2               - Error          (可選A~B)  => 主動配給 B
		S3 PC3 NC3  - KitE   (不可選)
		S9                 - KitF & KitF-1 (F & F-1)
		 */
		
		//KitA
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 1, 0)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 1, 1)) ;
		//KitB
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 2, 12)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 1, 13)) ;
		//Unknown
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 2, 24)) ;
		//Error
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 2, 36)) ;
		//KitE
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 3, 48)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 3, 49)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 3, 50)) ;
		//KitF
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 9, 60)) ;
		
		assayModel.createAssay(session, assay);
		
		//upload beads
		uploadBead(session, rawAssayId, kitAStr, 0, 1);
		uploadBead(session, rawAssayId, kitBStr, 12, 13);
		uploadBead(session, rawAssayId, unknownStr, 24);
		uploadError(session, rawAssayId, 36);
		uploadBead(session, rawAssayId, kitEStr, 48, 49, 50);
		uploadBead(session, rawAssayId, kitFStr, 60);		
	}
	private void buildTC04(Session session, String rawAssayId){
		//create assay
		RawAssay rawAssay = buildRawAssay(rawAssayId);
		
		Assay assay = new Assay() ;
		assay.setId( rawAssayId + "0" );
		assay.setRawAssayId( rawAssay.getId() );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.LAYOUT_KIT );
		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples(assaySamples);

		/*
		Case 4 - 無法配對(皆無一對一情形)
		S1 PC1   - KitA (可選A~F)   Incomplete
		S2 NC1  - KitB (可選A~F)    Incomplete
		S3 NC2  - KitC  (可選A~F)   Incomplete
		NC3       - KitD  (可選A~D)  Incomplete
		NC4       - Unknown  (可選A~D)
		PC2        - Error  (可選A~D)
		S4 PC3 NC5  - KitE   (不可選)
		S9                 - KitF & KitF-1 (F & F-1)
		 */
		
		//KitA
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 1, 0)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 1, 1)) ;
		//KitB
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 2, 12)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 1, 13)) ;
		//KitC
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 3, 24)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 2, 25)) ;
		//KitD
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 3, 36)) ;
		//Unknown
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 4, 48)) ;
		//Error
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 2, 60)) ;
		//KitE
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 4, 72)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 3, 73)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 5, 74)) ;
		//KitF
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 9, 84)) ;
		
		assayModel.createAssay(session, assay);
		
		//upload beads
		uploadBead(session, rawAssayId, kitAStr, 0, 1);
		uploadBead(session, rawAssayId, kitBStr, 12, 13);
		uploadBead(session, rawAssayId, kitCStr, 24, 25);
		uploadBead(session, rawAssayId, kitDStr, 36);
		uploadBead(session, rawAssayId, unknownStr, 48);
		uploadError(session, rawAssayId, 60);
		uploadBead(session, rawAssayId, kitEStr, 72, 73, 74);
		uploadBead(session, rawAssayId, kitFStr, 84);		
	}
	private void buildTC05(Session session, String rawAssayId){
		//create assay
		RawAssay rawAssay = buildRawAssay(rawAssayId);
		
		Assay assay = new Assay() ;
		assay.setId( rawAssayId + "0" );
		assay.setRawAssayId( rawAssay.getId() );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.LAYOUT_KIT );
		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples(assaySamples);

		/*
		Case 5 - 自動配對 與 無法配對MIX
		S1 PC1   - KitA (可選A~F)   Complete
		S2 NC1  - KitB (可選A~F)    Incomplete
		S3 NC2  - KitC  (可選A~F)   Incomplete
		NC3       - KitD  (可選A~D)  => 主動配給 A (須從incomplete list移除)
		PC2        - Error  (可選A~D)
		S4 PC3 NC4  - KitE   (不可選)
		S9                 - KitF & KitF-1 (F & F-1)
		 */
		
		//KitA
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 1, 0)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 1, 1)) ;
		//KitB
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 2, 12)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 1, 13)) ;
		//KitC
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 3, 24)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 2, 25)) ;
		//KitD
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 3, 36)) ;
		//Error
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 2, 48)) ;
		//KitE
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 4, 60)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.POS_CTRL, 3, 61)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.NEG_CTRL, 4, 62)) ;
		//KitF
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 9, 72)) ;
		
		assayModel.createAssay(session, assay);
		
		//upload beads
		uploadBead(session, rawAssayId, kitAStr, 0, 1);
		uploadBead(session, rawAssayId, kitBStr, 12, 13);
		uploadBead(session, rawAssayId, kitCStr, 24, 25);
		uploadBead(session, rawAssayId, kitDStr, 36);
		uploadError(session, rawAssayId, 48);
		uploadBead(session, rawAssayId, kitEStr, 60, 61, 62);
		uploadBead(session, rawAssayId, kitFStr, 72);		
	}
	private AssaySample buildAssaySample(EAssayWellType type, int sn, int... wellIdxs) {
		AssaySample assaySample = new AssaySample() ;
		assaySample.setSpecimenId(String.valueOf(sn));
		assaySample.setWellType(type);
		assaySample.setWellSN(sn);
		assaySample.addAssayWells(wellIdxs);
		return assaySample;
	}
	private void uploadBead(Session session, String rawAssayId, String[] ary, int... wellIdxs) {
		for(int wellIdx : wellIdxs)
			rawAssayModel.updateAssayWell(session, rawAssayId, wellIdx, "upload beads", buildBeads(ary), EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
	}
	private void uploadError(Session session, String rawAssayId, int...wellIdxs) {
		for(int wellIdx : wellIdxs)
			rawAssayModel.updateAssayWell(session, rawAssayId, wellIdx, "upload failed", null, EAssayWellStatus.RECOGNITION_ERROR, ERecognitionVersion.V6);
	}
	
	private RawAssay buildRawAssay (String rawAssayId) {
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setId( rawAssayId );
		rawAssay.setAssayName( rawAssay.getId() + " assayName" );
		rawAssay.setCategory( rawAssay.getId() +  " category" );
		rawAssay.setPlateID( "Plate 1" );
		rawAssay.setCalibrationFactor( 1.3 );
		rawAssay.setCalibrationBlank( 2 );
		rawAssay.setCalibrationTS( "2019-10-16 13:50:23.123" );
		rawAssay.setInstrumentModel( "Plex100v1" );
		rawAssay.setInstrumentSN( "123546789" );
		rawAssay.setSoftwareVersion("1.0");
		rawAssay.setImageLibVersion("1.3");
		rawAssay.setFirmwareVersion("1.2");
		rawAssay.setViewType(EViewType.TWENTY_ONE_FRAME);
		rawAssay.setCreateType(ECreateType.MD_QUALITATIVE);
		return rawAssay;
	}
	
	int beadIdx = 0;
	private Collection<Bead> buildBeads(String[] beadCodes){
		Collection<Bead> beads = new ArrayList<Bead>() ;
		
		for(String beadCode : beadCodes) {
			for(int i=0;i<5;i++) {
				Bead bead = new Bead() ;
				bead.setFrameIdx(10);
				bead.setBeadIdx(beadIdx++);
				bead.setBeadCode(beadCode);
				bead.setX(0);
				bead.setY(0);
				bead.setFl1(100);
				bead.setFl2(32);
				bead.setFront(true);
				bead.setDistance(1600);
				beads.add(bead) ;
			}
		}
		return beads;
	}
}
