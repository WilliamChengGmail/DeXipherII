package tirc.ma.reader;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import org.junit.After;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.opencv.core.Core;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.sun.javafx.application.PlatformImpl;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.schedulers.Schedulers;
import tirc.ma.modules.ModuleException;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.reader.bmb.intf.RBMotorStepInfoResp;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@RunWith(SpringRunner.class)
@SpringBootTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.reader.ReaderManager.class, type=TestType.Integration )
public class ReaderManagerTest_TS001 extends TestMethodCollector{

	private static final Logger logger = LoggerFactory.getLogger(ReaderManagerTest_TS001.class);
	
	@Resource
	private ModuleManager moduleManager;
	@Resource
	private ReaderManager readerManager;
	
	
	@Before
	public void prepare() throws ModuleException, InterruptedException, IOException {
		moduleManager.init();
		readerManager.init();	
		
		// load opencv lib
		System.loadLibrary("./libs/"+Core.NATIVE_LIBRARY_NAME);

		// enable javafx thread
		PlatformImpl.startup(() -> {});

		runCameraApp();
		
		readerManager.startStatusEnquiry(1000);
		
		
	}
	
	@After
	public void clear()  {
		
		readerManager.stopStatusEnquiry();
		
		try {
			TimeUnit.MILLISECONDS.sleep(1500);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		readerManager.deinit();
		moduleManager.deinit();	
	}
	
    private void runCameraApp() throws IOException {

			File folder = new File("D:\\GoogleCloud\\Release\\PMS1_camera\\TmpExecute\\PMS1_Camera\\");
			File app = new File(folder, "runConsole.bat");
		
			ProcessBuilder pb = new ProcessBuilder(app.getCanonicalPath()); 
			pb.directory(folder);
			
			pb.start();
						
			try {
				TimeUnit.MILLISECONDS.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
    }
	
	
	@Test
	public void TC001_Execute_PlateScan() {
		
		Observable.interval(1000, TimeUnit.MILLISECONDS)
		.map(n->readerManager.initializedProperty().get())
		.doOnNext(n->logger.debug("system status:{}", n))
		.filter(init->(true==init))
		.map(n->readerManager.cameraOnlineProperty().get())
		.doOnNext(n->logger.debug("camera status:{}", n))
		.filter(init->(true==init))
		.takeUntil(init->(true==init))
		.timeout(10, TimeUnit.SECONDS)
		.blockingSubscribe();

		FramePattern pattern = readerManager.getFramePatternFactory().get("take21");
		int af_base = 46000;
		int af_range = 1200;
		int af_adj_range = 600;
		int std_exposure_time =  18000;
		int fl1_exposure_time = 200000;
		int fl2_exposure_time =  50000;
		List<Integer> wellList = new ArrayList<>();
		for (int i=0 ; i<12; i++) {
			wellList.add(i);
		}
		String szTime = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date(System.currentTimeMillis()));
		String imageFolder = "D:\\My_Temp\\WellImages\\"+szTime+"\\";
		int jpgQuality = 30;
		boolean deleteRawImage = true;
		
		PlateScanSetting setting = new PlateScanSetting();
		setting.setPattern(pattern);
		setting.setBaseZ(af_base);
		setting.setRangeZ(af_range);
		setting.setAdjRangeZ(af_adj_range);
		setting.setExposureTime(std_exposure_time, fl1_exposure_time,fl2_exposure_time);
		setting.setWellList(wellList);
		setting.setImageFolder(imageFolder);
		setting.setJpgQuality(jpgQuality);
		setting.setDeleteRawImage(deleteRawImage);
		
		int repeatCount = 5;
		
		for (int i=0; i<repeatCount; i++) {
			
			logger.info("run count:{}", i);
			
			setting.setImageFolder(String.format("%s%03d", imageFolder,i));
			
			readerManager.scanPlate(setting)
			.blockingSubscribe();
			
			try {
				TimeUnit.MILLISECONDS.sleep(500);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		
	}
}
