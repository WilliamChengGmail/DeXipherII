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
public class ReaderManagerTest_TS002 extends TestMethodCollector{

	private static final Logger logger = LoggerFactory.getLogger(ReaderManagerTest_TS002.class);
	
	@Resource
	private ModuleManager moduleManager;
	@Resource
	private ReaderManager readerManager;
	
	
	@Before
	public void prepare() throws ModuleException, InterruptedException, IOException {

	}
	
	@After
	public void clear()  {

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
    public void TC001_init() throws IOException {
		moduleManager.init();
		readerManager.init();	
		
		// load opencv lib
		System.loadLibrary("./libs/"+Core.NATIVE_LIBRARY_NAME);

		// enable javafx thread
		PlatformImpl.startup(() -> {});

		runCameraApp();
		
		readerManager.startStatusEnquiry(1000);
		
		// check reader status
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
    }
    
    @Test
    public void TC999_deinit() throws IOException {
		
		readerManager.stopStatusEnquiry();
		
		try {
			TimeUnit.MILLISECONDS.sleep(1500);
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
		readerManager.deinit();
		moduleManager.deinit();	
    }
    
	@Test
	public void TC002_GotoA1() {
	
		readerManager.gotoA1Home().blockingSubscribe();
		
	}
	
	@Test
	public void TC003_AutoFocus() {
		readerManager.doAutoFocus(46000, 1200, 18000)
		.blockingSubscribe(progress->{
			switch(progress.getType()) {
			case FAILED:
				throw new RuntimeException("failed to focus");
			case SEARCHING:
				logger.info("focus searching:{}", progress.getPos());
				break;
			case SUCCESS:
				logger.info("focus success:{}", progress.getPos());
				break;
			default:
				break;
			
			}
		});
	}
	
	@Test
	public void TC004_GoHome() {
		readerManager.goHome().blockingSubscribe();
	}
}
