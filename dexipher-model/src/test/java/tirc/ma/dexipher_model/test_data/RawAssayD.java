package tirc.ma.dexipher_model.test_data;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Component;

import com.google.gson.Gson;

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
public class RawAssayD implements TestDataCreator {
	@Resource private ProtocolModel protocolModel ;
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AssayModel assayModel ;

	public void create( Session session, String rawAssayId ) {
		//create assay
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setId( rawAssayId );
		rawAssay.setAssayName( rawAssay.getId() + " assayName" );
		rawAssay.setCategory( rawAssay.getId() +  " category" );
		rawAssay.setPlateID( "Plate 1" );
		rawAssay.setCalibrationFactor( 1.3 );
		rawAssay.setCalibrationBlank( 2 );
		rawAssay.setCalibrationTS( "2018-10-16 13:50:23.123" );
		rawAssay.setInstrumentModel( "Plex100v1" );
		rawAssay.setInstrumentSN( "123546789" );
		rawAssay.setSoftwareVersion("1.0");
		rawAssay.setImageLibVersion("1.3");
		rawAssay.setFirmwareVersion("1.2");
		rawAssay.setViewType(EViewType.TWENTY_ONE_FRAME);
		rawAssay.setCreateType(ECreateType.MD_QUANTITATIVE);
		
		Assay assay = new Assay() ;
		assay.setId( rawAssayId + "0" );
		assay.setRawAssayId( rawAssay.getId() );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.LAYOUT_KIT );
		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples(assaySamples);

		AssaySample assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.SAMPLE);
		assaySample.setWellSN(1);
		assaySample.setSampleDesc("a");
		assaySample.addAssayWells( 0, 12 );
		assaySample.setSpecimenId("a1");
		assaySamples.add(assaySample) ;

		assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.SAMPLE);
		assaySample.setWellSN(2);
		assaySample.setSampleDesc("b");
		assaySample.addAssayWells( 1, 13 );
		assaySample.setSpecimenId("b1");
		assaySamples.add(assaySample) ;

		assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.SAMPLE);
		assaySample.setWellSN(3);
		assaySample.setSampleDesc("c");
		assaySample.addAssayWells( 5, 17 );
		assaySample.setSpecimenId("c1");
		assaySamples.add(assaySample) ;

		assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.SAMPLE);
		assaySample.setWellSN(4);
		assaySample.setSampleDesc("d");
		assaySample.addAssayWells( 7, 19 );
		assaySample.setSpecimenId("d1");
		assaySamples.add(assaySample) ;
		
		assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.STANDARD);
		assaySample.setWellSN(1);
		assaySample.setSampleDesc("e");
		assaySample.addAssayWells( 2, 14 );
		assaySamples.add(assaySample) ;
		
		assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.STANDARD);
		assaySample.setWellSN(2);
		assaySample.setSampleDesc("f");
		assaySample.addAssayWells( 3, 15 );
		assaySamples.add(assaySample) ;
		
		assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.CONTROL);
		assaySample.setWellSN(1);
		assaySample.setSampleDesc("g");
		assaySample.addAssayWells( 4, 16 );
		assaySamples.add(assaySample) ;
		
		assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.CONTROL);
		assaySample.setWellSN(2);
		assaySample.setSampleDesc("h");
		assaySample.addAssayWells( 6, 18 );
		assaySamples.add(assaySample) ;
		
		//FOR V7 USE
		assaySample = new AssaySample() ;
		assaySample.setWellType( EAssayWellType.CONTROL);
		assaySample.setWellSN(3);
		assaySample.setSampleDesc("i");
		assaySample.addAssayWells( 8, 20 );
		assaySamples.add(assaySample) ;
		
		assayModel.createAssay(session, assay);
		
		int beadIdx = 0;
		//Set Kit A
		Collection<Bead> beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<5;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("114");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("906"); 
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("1009"); 
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("1001");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
		} 

		rawAssayModel.updateAssayWell(session, rawAssayId, 0, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 2, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 12, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 14, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//4,16 是多重複組合，但bead code組成卻不同
		rawAssayModel.updateAssayWell(session, rawAssayId, 4, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		
		for(int i=0;i<5;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("450");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
		}
		rawAssayModel.updateAssayWell(session, rawAssayId, 16, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//Set Kit B
		beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<5;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("14");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("118");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("209");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("281");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("450");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("518");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
		} 
		
		rawAssayModel.updateAssayWell(session, rawAssayId, 1, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 3, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 13, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 15, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//Set Kit C
		beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<5;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("161");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("272");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("367");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("48");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("268");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("151");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("844");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
		} 
		
		rawAssayModel.updateAssayWell(session, rawAssayId, 5, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 6, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 17, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 18, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//Set UNKNOWN
		beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<5;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("669");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("956");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("731");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
		} 
		
		rawAssayModel.updateAssayWell(session, rawAssayId, 7, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		rawAssayModel.updateAssayWell(session, rawAssayId, 19, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		
		//Set V7 beads
		beads = new ArrayList<Bead>() ;
		// add bead four time
		for(int i=0;i<5;i++) {
			Bead bead = new Bead() ;
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("669");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("956");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
			
			bead = new Bead();
			bead.setFrameIdx(10);
			bead.setBeadIdx(beadIdx++);
			bead.setBeadCode("731");
			bead.setX(0);
			bead.setY(0);
			bead.setFl1(100);
			bead.setFl2(32);
			bead.setFront(true);
			bead.setDistance(1600);
			beads.add(bead) ;
		} 
		
		rawAssayModel.updateAssayWell(session, rawAssayId, 8, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V7);
		rawAssayModel.updateAssayWell(session, rawAssayId, 20, "upload beads", beads, EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V7);
	}
}
