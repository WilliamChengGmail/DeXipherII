package tirc.ma.dexipher_model.test_data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import tirc.ma.dexipher_model.EExpiredFlag;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;


/**
 * 
 * 建立一個QuickRead Assay, 分組填入不同的sample資訊，可供Apply Protocol驗証
 * 
 * @author ryan_hsieh
 *
 */
@Component
public class RawAssayF implements TestDataCreator {
	private static final Logger logger = LoggerFactory.getLogger(RawAssayF.class) ;
	@Resource private RawAssayModel rawAssayModel ;
	@Resource private AssayModel assayModel ;
	private Gson gson = new Gson();
	
	private int UI_WIDTH = 1388;
	private int UI_HEIGHT = 1038;
	private int rowCount = 5;
	private int columnCount = 5;
	
    private class Point { 
        private int x, y;
        public Point(int x, int y) { 
            this.x = x; 
            this.y = y; 
        }
        public int getX() { 
            return x; 
        }
        public int getY() { 
            return y; 
        } 
    }
    
	@Override
	public void create( Session session, String rawAssayId) {
		double factor = 1;
		int blank = 0;
		//create assay
		RawAssay rawAssay = new RawAssay() ;
		rawAssay.setId( rawAssayId );
		rawAssay.setAssayName( rawAssay.getId());
		rawAssay.setCategory( rawAssay.getId() +  " category" );
		rawAssay.setPlateID( "Plate 1" );
		rawAssay.setCalibrationFactor( factor );
		rawAssay.setCalibrationBlank( blank );
		rawAssay.setCalibrationTS( "2018-10-16 13:50:23.123" );
		rawAssay.setInstrumentModel( "Plex100v1" );
		rawAssay.setInstrumentSN( "123546789" );
		rawAssay.setSoftwareVersion("1.0");
		rawAssay.setImageLibVersion("1.3");
		rawAssay.setFirmwareVersion("1.2");
		rawAssay.setViewType(EViewType.TWENTY_ONE_FRAME);
		rawAssay.setCreateType(ECreateType.QUICK_READ);
		rawAssay.setFramePattern("take21");
		rawAssay.setExpiredFlag(EExpiredFlag.EXPIRED);
		rawAssay.setExpiredDay(66);
		
		Assay assay = new Assay() ;
		assay.setId( rawAssayId + "0" );
		assay.setRawAssayId( rawAssayId );
		assay.setRawAssay(rawAssay);
		assay.setAnalyzerType( EAnalyzerType.RAW_ASSAY );
		List<AssaySample> assaySamples = new ArrayList<AssaySample>() ;
		assay.setAssaySamples(assaySamples);
		
		// A1
		assaySamples.addAll(createTestSamples(1, 0, 1, "S001", "P001", "John", "2010-01-23", "Bone") );
		
		//B1, B2
		assaySamples.addAll(createTestSamples(assaySamples.size()+1, 12, 2, "S002", "P002", "Mike", "2011-02-24", "Lung"));

		//C1, C2
		assaySamples.addAll(createTestSamples(assaySamples.size()+1, 24, 2, "S003", "P003", "Stan", "2012-03-11", ""));

		//D1, D2, D3
		assaySamples.addAll(createTestSamples(assaySamples.size()+1, 36, 3, "S004", "P004", "Jimmy", "2013-04-16", "Bone"));
		
		//E1, E2, E3
		assaySamples.addAll(createTestSamples(assaySamples.size()+1, 48, 3, "S005", "P005", "Ivan", "2014-05-10", "Lung"));

		//F1, F2, F3
		assaySamples.addAll(createTestSamples(assaySamples.size()+1, 60, 3, "S006", "P006", "Roger", "2015-06-30", ""));

		//G1, G2, G3, G4
		assaySamples.addAll(createTestSamples(assaySamples.size()+1, 72, 4, "S007", "P007", "Niki", "2016-07-05", "Bone"));
		
		//H1, H2, H3, H4
		assaySamples.addAll(createTestSamples(assaySamples.size()+1, 84, 4, "S008", "P008", "Ken", "2017-08-25", "Lung"));
		
		
		assayModel.createAssay(session, assay);
		
		int[] wells = {0, 12,13, 24,25,  36,37,38, 48,49,50, 60,61,62,   72,73,74,75, 84,85,86,87};
		for (int i=0; i<wells.length; i++) {
			rawAssayModel.updateAssayWell(session, rawAssayId, wells[i], "upload beads", createBeads(), EAssayWellStatus.RECOGNITION_SUCCESS, ERecognitionVersion.V6);
		}
	}
	
	private List<AssaySample> createTestSamples(int sn, int begin, int num, String sid, String pid, String name, String dob, String cancer) {
		List<AssaySample> retList = new ArrayList<>();
		for (int i=0; i<num; i++) {
			AssaySample assaySample = new AssaySample() ;			
			assaySample.setWellType( EAssayWellType.RAW);
			assaySample.setWellSN(sn+i);
			assaySample.setSpecimenId(sid);
			assaySample.setSampleDesc(pid);
			assaySample.setPatientName(name);
			assaySample.setPatientDOB(dob);
			assaySample.setCancerType(cancer);
			assaySample.addAssayWells(begin+i);
			retList.add(assaySample) ;
		}
		return retList;
	}
	
	private List<Bead> createBeads() {
		
		List<Bead> allBeads = new ArrayList<>();		
		allBeads.addAll(createBeads("64",  0, 1000,  1000,  100, 100));  //ZA_10
		allBeads.addAll(createBeads("72",  1, 2000,  1000,  200, 100));  //ZA_11
		allBeads.addAll(createBeads("89",  2, 3000,  1000,  300, 100));  //ZA_12
		allBeads.addAll(createBeads("95",  3, 4000,  1000,  400, 100));  //ZA_13
		allBeads.addAll(createBeads("100", 4, 5000,  1000,  500, 100));  //ZA_14
		allBeads.addAll(createBeads("111", 5, 6000,  1000,  600, 100));  //ZA_15
		allBeads.addAll(createBeads("127", 6, 7000,  1000,  700, 100));  //ZA_16
		allBeads.addAll(createBeads("165", 7, 8000,  1000,  800, 100));  //ZA_17
		allBeads.addAll(createBeads("188", 8, 9000,  1000,  900, 100));  //ZA_18
		allBeads.addAll(createBeads("189", 9, 10000, 1000, 1000, 100));  //ZA_19
		
		return allBeads;		
	}
	
	private List<Bead> createBeads(String beadCode, int beadIdx, int f1, int f1_inc, int f2, int f2_inc) {
		
		List<Bead> beads = new ArrayList<>();
		
		//************* add bead ***************
		
		//小於2400
		Integer[] innerAry = new Integer[] {6,7,8,11,12,13,16,17,18};
		for(int idx : innerAry) {				
			int x = getPoint(idx).getX();
			int y = getPoint(idx).getY();
			beads.add(createBead(idx, beadIdx, 2200, beadCode, f1, f2 , x, y, ERecognitionVersion.V6)) ;
			f1 += f1_inc;
			f2 += f2_inc;
		}
		
		//大於2400
		Integer[] outerAry = new Integer[] {1,2,3, 5,9, 10,14, 15,19, 21,22,23};
		for(int idx : outerAry) {
			int x = getPoint(idx).getX();
			int y = getPoint(idx).getY();
			beads.add(createBead(idx, beadIdx, 3100, beadCode, f1, f2, x, y, ERecognitionVersion.V6)) ;
			f1 += f1_inc;
			f2 += f2_inc;
		}
		
		return beads;
	}
	
	private Bead createBead(int frameIdx, int beadIdx, int distance, String beadCode, int Fl1, int Fl2, int x, int y,
			ERecognitionVersion version) {
		Bead bead = new Bead() ;
		bead.setFrameIdx(frameIdx);
		bead.setBeadIdx(beadIdx);
		bead.setDistance(distance);
		bead.setBeadCode(beadCode);
		bead.setFl1(Fl1);
		bead.setFl2(Fl2);
		bead.setVersion(version);
		bead.setX(x);
		bead.setY(y);
		bead.setFront(true);
		return bead;
	}
	
	private Point getPoint(int idx) {
		int x = (int)( (UI_WIDTH / columnCount) * ((idx % columnCount) + 0.5)); //一格多寬 * 格數   
		int y = (int)( (UI_HEIGHT / rowCount) * ((idx / rowCount) + 0.5)); //一格多高 * 格數
		return new Point(x, y);
	}
}
