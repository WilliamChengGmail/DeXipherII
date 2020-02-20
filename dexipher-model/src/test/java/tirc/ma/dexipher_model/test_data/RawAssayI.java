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
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;

//2020.2 CR for KitEnc Mapping Rules (定量)
@Component
public class RawAssayI implements TestDataCreator {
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
		S1 ST1 CO1 - KitA  (不可選)               - KitF & KitF-1 (F & F-1)
		 */
		//KitA
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 1, 0)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.STANDARD, 1, 1)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.CONTROL, 1, 2)) ;
		
		assayModel.createAssay(session, assay);
		
		//upload beads
		uploadBead(session, rawAssayId, kitAStr, 0, 1, 2);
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
		Case 2 - 主動配對(僅有一組Kit)
		S1 ST1 CO1 - KitA  (可選A或Unknown ) Complete
		Unknown S2  (可選A或Unknown)   => 主動配給 A
		Unknown ST1  (可選A或Unknown)   => 主動配給 A
		Error CO2  (可選A或Unknown)  => 主動配給 A
		 */
		
		//KitA
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 1, 0)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.STANDARD, 1, 1)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.CONTROL, 1, 2)) ;
		//Unknown
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 2, 12)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.STANDARD, 2, 24)) ;
		//Error
		assaySamples.add(buildAssaySample(EAssayWellType.CONTROL, 2, 36)) ;
		
		assayModel.createAssay(session, assay);
		
		//upload beads
		uploadBead(session, rawAssayId, kitAStr, 0, 1, 2);
		uploadBead(session, rawAssayId, unknownStr, 12, 24);
		uploadError(session, rawAssayId, 36);
				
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
		Case 3 - 無法配對(有多組kit)
		S1 ST1 CO1 - KitA  (可選A~B及F,F-1)  Incomplete
		S2                - KitB  (可選A~B及F,F-1 )  Incomplete
		Unknown S3   (可選A~B及F,F-1 )
		Unknown ST2   (可選A~B及F,F-1 )
		Error CO2   ( 可選A~B及F,F-1 )
		S9               - KitF & KitF-1 ( 可選A~B及F,F-1 )
		 */
		
		//KitA
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 1, 0)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.STANDARD, 1, 1)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.CONTROL, 1, 2)) ;
		//KitB
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 2, 12)) ;
		//Unknown
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 3, 24)) ;
		assaySamples.add(buildAssaySample(EAssayWellType.STANDARD, 2, 36)) ;
		//Error
		assaySamples.add(buildAssaySample(EAssayWellType.CONTROL, 2, 48)) ;
		//KitF
		assaySamples.add(buildAssaySample(EAssayWellType.SAMPLE, 9, 60)) ;
		
		assayModel.createAssay(session, assay);
		
		//upload beads
		uploadBead(session, rawAssayId, kitAStr, 0, 1, 2);
		uploadBead(session, rawAssayId, kitBStr, 12);
		uploadBead(session, rawAssayId, unknownStr, 24, 36);
		uploadError(session, rawAssayId, 48);
		uploadBead(session, rawAssayId, kitFStr, 60);		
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
		rawAssay.setCreateType(ECreateType.MD_QUANTITATIVE);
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
