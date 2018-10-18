package tirc.ma.reader;

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

import com.sun.javafx.application.PlatformImpl;

import hu.akarnokd.rxjava2.debug.RxJavaAssemblyException;
import hu.akarnokd.rxjava2.debug.RxJavaAssemblyTracking;
import io.reactivex.Observable;
import io.reactivex.exceptions.CompositeException;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.scene.image.Image;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.reader.bmb.intf.RBMotorConst;
import tirc.ma.modules.reader.camera.intf.BeadInfo;

@RunWith(SpringRunner.class)
@SpringBootTest
public class ReaderManagerTests {

	private static final Logger logger = LoggerFactory.getLogger(ReaderManagerTests.class);

	@Autowired 
	private ModuleManager mm;
	
	@Autowired 
	private ReaderManager reader;
	
	@Before
	public void prepare() throws Exception{
		PlatformImpl.startup(()->{});  //create a javafx thread
		mm.init();
		reader.init();
	}
	
	@After
	public void clear()  {

		reader.deinit();
		mm.deinit();
	}
	

	@Test
    public void statusChekingTest() throws Exception{
		reader.startStatusEnquiry(1000);		
		TimeUnit.SECONDS.sleep(5);
		reader.stopStatusEnquiry();	
		logger.debug("=============stop====================");
		TimeUnit.SECONDS.sleep(5);

		reader.startStatusEnquiry(1000);		
		TimeUnit.SECONDS.sleep(5);
		reader.stopStatusEnquiry();	
		logger.debug("=============stop====================");
		TimeUnit.SECONDS.sleep(5);		
	}
	
	@Test
    public void forceHoming() throws Exception{		
		reader.startStatusEnquiry(1000);		
		reader.setMotorAutoHoming(true);
		//reader.enableAutoMotorHomingFeature(false);
		TimeUnit.SECONDS.sleep(60);	
	}
	
	@Test
	public void gotoWellTest() {
		reader.startStatusEnquiry(1000);
		reader.setMotorAutoHoming(true);
		
		waitSystemReady();
		
		reader.gotoWell(20, RBMotorConst.BYPASS_VALUE)
			.onErrorResumeNext(e->{
				logger.error("exception:{}", e);
				return Observable.empty();
			})
			.blockingSubscribe();
		
		waitSystemReady();
		
		reader.stopStatusEnquiry();	
	}
	
	@Test
	public void gotoA1HomeTest() {
		reader.startStatusEnquiry(1000);
		reader.setMotorAutoHoming(true);
		
		waitSystemReady();
		
		reader.gotoA1Home()
			.onErrorResumeNext(e->{
				logger.error("exception:{}", e);
				return Observable.empty();
			})
			.blockingSubscribe();
		
		waitSystemReady();
		
		reader.stopStatusEnquiry();	
	}
	
	@Test
	public void scanPlateTest() {
		reader.startStatusEnquiry(1000);
		reader.setMotorAutoHoming(true);
		
		waitSystemReady();
		
		FramePattern pattern = reader.getFramePatternFactory().get("take5");
		
		Integer[] wells = {0,1,2};
		List<Integer> intList = Arrays.asList(wells);
		
		PlateScanSetting setting = new PlateScanSetting();
		setting.setPattern(pattern);
		setting.setBaseZ(46000);
		setting.setRangeZ(1200);
		setting.setAdjRangeZ(600);
		setting.setExposureTime(50, 200,50);
		setting.setWellList(intList);
				
		reader.scanPlate(setting)			
				.onErrorResumeNext(e->{
					e.printStackTrace();											
					return Observable.empty();								
				})
				.blockingSubscribe((progress->{	
					switch(progress.getType()){	
						case WELL_READY:					
							logger.debug("well("+progress.getWellIdx()+") scanning");
							break;
		
						case FRAME_RESULT:
							logger.debug("*** FRAME_RESULT ***");
							logger.debug("well idx:{}", progress.getWellIdx());
							FrameScanResult frameResult = progress.getFrameResult();
							logger.debug("frame idx:{}", frameResult.getIdx());
							logger.debug("frame path:{}", frameResult.getStdImgPath());
							break;
		
						case WELL_RESULT:
							logger.debug("*** WELL_RESULT ***");
							logger.debug("well idx:{}", progress.getWellIdx());
							WellScanResult wellResult = progress.getWellResult();
							logger.debug("frame size:{}", wellResult.getFrameList().size());							
							break;
					}
				}),					
				(e)->{
					logger.error("catch exception?? run again???");
					e.printStackTrace()	;
				},
				()->{
					logger.debug("here is button complete event!!!!!");
				});
		
		
		waitSystemReady();
		
		reader.stopStatusEnquiry();	
		
	}
	

	private void waitSystemReady() {
		
		//wait system initialized
		if (!reader.initializedProperty().get()) {
			JavaFxObservable.valuesOf(reader.initializedProperty())
				.filter(init->init)
				.take(1)
				.blockingSubscribe();
		}
		//wait motor ready
		if (reader.motorAutoHomingProperty().get()) {
			JavaFxObservable.valuesOf(reader.motorAutoHomingProperty())
				.filter(error->!error)
				.take(1)
				.blockingSubscribe();
		}
		
	}

}
