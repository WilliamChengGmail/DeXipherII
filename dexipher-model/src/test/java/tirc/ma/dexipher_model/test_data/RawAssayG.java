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

@Component
public class RawAssayG implements TestDataCreator {
	@Resource private ProtocolModel protocolModel ;
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AssayModel assayModel ;

	public void create( Session session, String rawAssayId ) {
		//create assay
		RawAssay rawAssay = buildRawAssay(rawAssayId);
		
		Assay assay = new Assay() ;
		assay.setId( rawAssayId + "0" );
		assay.setRawAssayId( rawAssay.getId() );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.LAYOUT_KIT );
		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples(assaySamples);

		for(int i=0;i<96;i++) {
			AssaySample assaySample = new AssaySample() ;
			assaySample.setWellType( EAssayWellType.SAMPLE);
			assaySample.setSampleDesc("desc_"+i);
			assaySample.setSpecimenId("s_"+i);
			assaySample.setWellSN(i+1);
			assaySample.addAssayWells( i );
			assaySamples.add(assaySample) ;
		}
		
		assayModel.createAssay(session, assay);
		
		for(int i=0;i<95;i++) {
			if(i%4 == 0) {
				//Set Kit A
				rawAssayModel.updateAssayWell(session, rawAssayId, i, "upload beads", buildBeads(new String[] {"114", "906", "1009", "1001"}), EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
			}else if(i%4 == 1) {
				//Set Kit B
				rawAssayModel.updateAssayWell(session, rawAssayId, i, "upload beads", buildBeads(new String[] {"14", "118", "209", "281", "450", "518"}), EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
			}else if(i%4 == 2) {
				//Set Kit C
				rawAssayModel.updateAssayWell(session, rawAssayId, i, "upload beads", buildBeads(new String[] {"161", "272", "367", "48", "268", "151", "844"}), EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
			}else {
				//Set UNKNOWN
				rawAssayModel.updateAssayWell(session, rawAssayId, i, "upload beads", buildBeads(new String[] {"669", "956", "731"}), EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
			}
		}
		rawAssayModel.updateAssayWell(session, rawAssayId, 95, "upload failed", null, EAssayWellStatus.RECOGNITION_ERROR, ERecognitionVersion.V6);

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
