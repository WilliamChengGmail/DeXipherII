package tirc.ma.dexipher2;

import java.io.FileInputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import io.reactivex.Observable;
import io.reactivex.schedulers.Schedulers;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.ECreateType;
import tirc.ma.dexipher_model.EFrameType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.EViewType;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.reader.FrameScanResult;

@RunWith(SpringRunner.class)
@SpringBootTest
public class DeXipher2ApplicationTests {
	
	private static final Logger logger = LoggerFactory.getLogger(DeXipher2ApplicationTests.class);
	
	private static int REPEAT_COUNT = 50;
	private static int CLIENT_NUM = 5;
	private static int WELL_COUNT = 96;
	private static int BEAD_DUP_MIN_COUNT = 5;
	private static int BEAD_DUP_MAX_COUNT = 15;
	private static int BEAD_DISTINCT_TYPE_COUNT = 20;
	private static int ASSAY_DELAY = 10;
	private static int WELL_DELAY = 10;
	
	public String username = "root";
	public String password = "root";
	public ELicense licType = ELicense.BASE;
	public String clientSn = UUID.randomUUID().toString();
	
	
	@Autowired
	private ServerManager server;
	
	@Before
	public void prepare() {
		//user login
		server.login(username, password, licType, clientSn);
		logger.info("user:{}", server.getLoginUser().getAccount());
		
	}
	
	@After
	public void clear()  {
		
	}
	
	@Test
	public void stressTest() {
	
		List<Boolean> result = Observable.range(0, CLIENT_NUM)
		.flatMap(n->{
			String clientId = "CLIENT_"+n;
				return rxSimulateClient(clientId, "JJ")
						.doOnComplete(()->{
							logger.info("{} Completed", clientId);
						});
		})
		.toList()
		.blockingGet();
		
		logger.info("Total Assay Count:{}", result.size());
	}

	private Observable<Boolean> rxSimulateClient(String clientId, String assayPrefixName) {
		return Observable.range(0, REPEAT_COUNT)
		.flatMap(n->rxDelayCreateCompletedAssay(assayPrefixName)
				.doOnComplete(()->{
					logger.info("{}-{}/{}", clientId, n+1, REPEAT_COUNT);					
				})
				,1);
	}
	
	private Observable<Boolean> rxDelayCreateCompletedAssay(String prefixName) {
		int delay = getRandomNumberInRange(0, ASSAY_DELAY);
		return Observable.timer(delay, TimeUnit.SECONDS)
		.flatMap(n->rxCreateCompletedAssay(prefixName)
				.subscribeOn(Schedulers.io()));
		
	}
	
	private Observable<Boolean> rxCreateCompletedAssay(String prefixName) {
		return Observable.fromCallable(()->createCompletedAssay(prefixName));		
	}
	
	private boolean createCompletedAssay(String prefixName) {
				
		Assay assay = createAssay(prefixName);
		
		logger.debug("assay begin:{}", assay.getRawAssay().getAssayName());
		
		for (int i=0; i<WELL_COUNT; i++) {
			
			int delay = getRandomNumberInRange(0, WELL_DELAY);
			try {
				TimeUnit.SECONDS.sleep(delay);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			
			List<FrameScanResult> frameList = this.prepareFrameResultList(i);
			uploadWellImages(assay.getRawAssayId(), frameList).blockingLast();
			
			List<Bead> beads = createWellBeads();
			server.updateWellBeads(assay.getRawAssayId(), 
					i, 
					EAssayWellStatus.RECOGNITION_SUCCESS, 
					beads, 
					ERecognitionVersion.V6);
		}
		
		logger.debug("assay end:{}", assay.getRawAssay().getAssayName());
		
		return true;
	}
	
	
	private Assay createAssay(String prefixName) {
		
    	RawAssay rawAssay = new RawAssay();
	    rawAssay.setAssayName(getAssayName(prefixName));
	    rawAssay.setViewType(EViewType.TWENTY_ONE_FRAME); //TODO: CR
	    rawAssay.setCreateType(ECreateType.QUICK_READ);
	    
		List<AssaySample> samples = new ArrayList<>();
		
		for (int i=0; i<WELL_COUNT; i++) {
			AssaySample sample = createSample(i);
			samples.add(sample);
		}
		
    	Assay assay =  server.createAssay(rawAssay, EAnalyzerType.RAW_ASSAY, "", samples);	
    	
    	return assay;
	}
	
	private AssaySample createSample(int wellIdx) {
		AssaySample sample = new AssaySample();
		sample.setWellType(EAssayWellType.RAW);
		sample.setWellSN(wellIdx+1);
		sample.addAssayWells(wellIdx);
		return sample;
	}
	

	private int getFrameIdx() {
		while (true) {
			int idx = getRandomNumberInRange(0, 24);
			if (0==idx || 4==idx || 20==idx || 24==idx) continue;
			return idx;
		}
	}
	
	private List<Bead> createWellBeads() {
		List<Bead> beads = new ArrayList<>();
		int beadIdx = 0;
		
		for (int bi=0; bi<BEAD_DISTINCT_TYPE_COUNT; bi++) {
			String beadCode = String.valueOf(getRandomNumberInRange(0, 4095));
			int dup = getRandomNumberInRange(BEAD_DUP_MIN_COUNT, BEAD_DUP_MAX_COUNT);
			for (int di=0; di<dup; di++) {
				int frmIdx = getFrameIdx();
				Bead bead = createBead(frmIdx, beadIdx++, beadCode);
				beads.add(bead);
			}
		}
		
		return beads;
	}
	

	
	private Bead createBead(int frmIdx, int beadIdx, String beadCode) {

		int fl1 = getRandomNumberInRange(12252, 35000);
		int fl2 = getRandomNumberInRange(2000, 6000);
		int x  = getRandomNumberInRange(0, 1300);
		int y  = getRandomNumberInRange(0, 1000);
		Bead bead = new Bead(frmIdx, beadIdx, beadCode, fl1, fl2, x, y);
		return bead;
	}

	private List<FrameScanResult> prepareFrameResultList(int wellIdx) {
		
		List<FrameScanResult> frames = new ArrayList<>();
		
		for (int fi=0; fi<25; fi++) {
			if (0==fi || 4==fi || 20==fi || 24==fi) continue;
			FrameScanResult frame = new FrameScanResult();
			frame.setWellIdx(wellIdx);
			frame.setIdx(fi);
			
			String img = String.format("well_images/%d.jpg", fi);
			String path = DeXipher2ApplicationTests.class.getClassLoader().getResource(img).getFile();
			//logger.debug("std path:{}", path);
			frame.setStdImgPath(path);
			
			img = String.format("well_images/%d_1_FL.jpg", fi);
			path = DeXipher2ApplicationTests.class.getClassLoader().getResource(img).getPath();
			//logger.debug("fl1 path:{}", path);
			frame.addFluImgPath(path);
			
			img = String.format("well_images/%d_2_FL.jpg", fi);
			path = DeXipher2ApplicationTests.class.getClassLoader().getResource(img).getPath();
			//logger.debug("fl2 path:{}", path);
			frame.addFluImgPath(path);
			
			frames.add(frame);
		}
		
		return frames;
	}
	
	// upload well images (multiple thread version)	
	private Observable<Boolean> uploadWellImages(String rawAssayId, List<FrameScanResult> frameList ) {
		
		return Observable.fromIterable(frameList)
					.flatMap(frameResult->{
						return uploadFrameImages(rawAssayId, frameResult)
								.subscribeOn(Schedulers.io());
					});
	}
	
	private Observable<Boolean> uploadFrameImages(String rawAssayId, FrameScanResult frameResult) {
		
		int wellIdx = frameResult.getWellIdx();
		int frameIdx =  frameResult.getIdx();
		
		List<Observable<Boolean>> obTasks = new ArrayList<>();
		// BL
		String path = frameResult.getStdImgPath();
		obTasks.add(uploadImage(rawAssayId, wellIdx, frameIdx, EFrameType.WL, path).subscribeOn(Schedulers.io()));			
		// FL1
		path = frameResult.getFluImgPath().get(0);
		obTasks.add(uploadImage(rawAssayId, wellIdx, frameIdx, EFrameType.F1, path).subscribeOn(Schedulers.io()));
		// FL2
		path = frameResult.getFluImgPath().get(1);
		obTasks.add(uploadImage(rawAssayId, wellIdx, frameIdx, EFrameType.F2, path).subscribeOn(Schedulers.io()));
			
		return Observable.merge(obTasks)
					.subscribeOn(Schedulers.io());
	}
	
	private Observable<Boolean> uploadImage(String rawAssayId, int wellIdx, int frameIdx, EFrameType type, String path) {
		return Observable.fromCallable(()-> {
			InputStream is = new FileInputStream(path);	
			server.uploadFrameImage(rawAssayId, wellIdx, frameIdx, type, is);
			return true;
		});
	}
	
	private static int getRandomNumberInRange(int min, int max) {
		
		Random r = new Random();
		return r.ints(min, (max + 1)).limit(1).findFirst().getAsInt();
		
	}
	public static String Date2String(String format, long time) {
		String szTime = new SimpleDateFormat(format).format(new Date(time));
		return szTime;
	}
	
	public static String getAssayName(String prefixName) {
		
		String ts = Date2String("MMddHHmmssSSS", System.currentTimeMillis());
		int rd = getRandomNumberInRange(0, 1000);
		
		return String.format("%s_%s_%d", prefixName, ts, rd);
		
	}
}
