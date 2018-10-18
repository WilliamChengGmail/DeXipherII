package tirc.ma.dexipher_model.test_data;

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
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;

@Component
public class RawAssayC implements TestDataCreator {
	@Resource private ProtocolModel protocolModel ;
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AssayModel assayModel ;

	public void create( Session session, String assayId ) {
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setId( assayId );
		rawAssay.setAssayName( rawAssay.getId() + " assayName" );
		rawAssay.setCategory( rawAssay.getId() +  " category" );
		rawAssay.setPlateID( "Plate 1" );
		rawAssay.setCalibrationFactor( 1.3 );
		rawAssay.setCalibrationBlank( 2 );
		rawAssay.setCalibrationTS( "2017-10-31 13:50:23.123" );
		rawAssay.setInstrumentModel( "Plex100v1" );
		rawAssay.setInstrumentSN( "123546789" );
		rawAssay.setSoftwareVersion("1.0");
		rawAssay.setImageLibVersion("1.3");
		rawAssay.setFirmwareVersion("1.2");
		rawAssay.setViewType(EViewType.TWENTY_ONE_FRAME);
		
		Assay assay = new Assay() ;
		assay.setId( assayId + "1" );
		assay.setAnalyzerType( EAnalyzerType.RAW_ASSAY );
		assay.setSn(0);
		assay.setRawAssay(rawAssay);

		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples( assaySamples );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("a");
		assaySamples.get(assaySamples.size()-1).setWellSN(1);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 0, 1 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("b");
		assaySamples.get(assaySamples.size()-1).setWellSN(2);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 2, 3 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("c");
		assaySamples.get(assaySamples.size()-1).setWellSN(3);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 4, 5 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("d");
		assaySamples.get(assaySamples.size()-1).setWellSN(4);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 6, 7 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("e");
		assaySamples.get(assaySamples.size()-1).setWellSN(5);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 8, 9 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("f");
		assaySamples.get(assaySamples.size()-1).setWellSN(6);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 10, 11 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("g");
		assaySamples.get(assaySamples.size()-1).setWellSN(7);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 12, 13 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("h");
		assaySamples.get(assaySamples.size()-1).setWellSN(8);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 14, 15 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("i");
		assaySamples.get(assaySamples.size()-1).setWellSN(9);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 16, 17 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("j");
		assaySamples.get(assaySamples.size()-1).setWellSN(10);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 18, 19 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("k");
		assaySamples.get(assaySamples.size()-1).setWellSN(11);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 20, 21 );
		assaySamples.add( new AssaySample() );
		assaySamples.get(assaySamples.size()-1).setWellType(EAssayWellType.RAW);
		assaySamples.get(assaySamples.size()-1).setSampleDesc("l");
		assaySamples.get(assaySamples.size()-1).setWellSN(12);
		assaySamples.get(assaySamples.size()-1).addAssayWells( 22, 23 );
		assayModel.createAssay(session, assay );
}
}
