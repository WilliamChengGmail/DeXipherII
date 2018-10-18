package tirc.ma.plexbio.p1000.camera;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import io.reactivex.Observable;
import tirc.lib.comm.codec.ATCmdCodec;
import tirc.lib.comm.datalink.ByPassDataLink;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.RequestExecuteMethodNotAssigned;
import tirc.ma.modules.reader.camera.ReaderCameraResponse;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckNext;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusEnterDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusEnterReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusExitDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusExitReq;
import tirc.ma.modules.reader.camera.intf.RCCameraGetStatusDone;
import tirc.ma.modules.reader.camera.intf.RCCameraGetStatusReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureDone;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetPreviewDone;
import tirc.ma.modules.reader.camera.intf.RCCameraSetPreviewReq;

@RunWith(SpringRunner.class)
@SpringBootTest
public class P1000CameraModuleEntryTest {
	
	private static final Logger logger = LoggerFactory.getLogger(P1000CameraModuleEntryTest.class);
	
	//ZMQCommDispatcher cameraDisp;
	//Camera camera;
	
	@Resource
	P1000CameraModuleEntry cameraModule;

	@Before
	public void prepare() throws InterruptedException{
		cameraModule.init();
		
		// wait camera online
		logger.debug("Check camera online");
		RCCameraGetStatusReq camStatusReq = new RCCameraGetStatusReq();
		Observable.interval(1, TimeUnit.SECONDS)
			.flatMap(i -> cameraModule.execute(camStatusReq))
			.cast(RCCameraGetStatusDone.class)
			.filter(status -> ((Boolean)status.getStatus(RCCameraGetStatusDone.Type.CAMERA_ONLINE) ))
			.take(1)
			.blockingLast();
			
		
		System.out.println("== exit init == ");
	}
	
    private String pause(String msg) {
    	System.out.println(msg);
        Scanner scanner = new Scanner(System.in);
        String s = scanner.nextLine();
        return s;
    }
	
    
	private int af_init(int imgBits, int base, int start, int end, int minMove) throws RequestExecuteMethodNotAssigned {
		RCAutoFocusEnterReq req = new RCAutoFocusEnterReq();
		
		req.setImgBits(imgBits); //???
		req.setBasePos(base);
		req.setRelativeStartPos(start);
		req.setRelativeEndPos(end);
		req.setMinMoveStep(minMove);
		
		ModuleResponse resp = cameraModule.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCAutoFocusEnterDone );
		return ((RCAutoFocusEnterDone)resp).getPos();
	} 

	private void af_exit() throws RequestExecuteMethodNotAssigned {
		RCAutoFocusExitReq req = new RCAutoFocusExitReq();
		ModuleResponse resp = cameraModule.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCAutoFocusExitDone );
	}	
	
	private ReaderCameraResponse af_check(int pos) throws RequestExecuteMethodNotAssigned {
		RCAutoFocusCheckReq req = new RCAutoFocusCheckReq();
		req.setPos(pos);
		ModuleResponse resp = cameraModule.execute(req).blockingLast();
		Assert.assertTrue((resp instanceof RCAutoFocusCheckNext) || (resp instanceof RCAutoFocusCheckDone));
		return (ReaderCameraResponse)resp;
	}
	
	private void setCameraFeature(RCCameraSetFeatureReq.PixelFormat format, String exposureTimeAbs, String gain) throws RequestExecuteMethodNotAssigned {
		RCCameraSetFeatureReq req = new RCCameraSetFeatureReq();
		req.setPixelFormat(format);
		req.setFeature(RCCameraSetFeatureReq.Feature.ExposureTimeAbs, exposureTimeAbs);
		req.setFeature(RCCameraSetFeatureReq.Feature.Gain, gain);
		
		ModuleResponse resp = cameraModule.execute(req).blockingLast();
		
		Assert.assertTrue(resp instanceof RCCameraSetFeatureDone );
	}
	
	@Test
    public void autofocusTest() throws RequestExecuteMethodNotAssigned {
		
    	setCameraFeature(RCCameraSetFeatureReq.PixelFormat.Mono8, "8000", "0");
		
    	int pos = af_init(8, 47000, 1200, -1200, 400);  //45000,15000,47000
        	
    	while (true) {
   	
    		logger.debug("next pos: {}", pos);
   			String ans = pause("press 'Enter' to continue");
			if (0==ans.compareToIgnoreCase("quit")) break;

    		ReaderCameraResponse resp = af_check(pos);
    		if (resp instanceof RCAutoFocusCheckNext) {
    			pos = ((RCAutoFocusCheckNext)resp).getPos();
    		} else {
    			RCAutoFocusCheckDone done = (RCAutoFocusCheckDone)resp;
    			logger.debug("status:{}", done.getStatus());
    			logger.debug("best pos:", done.getPos());
    			break;
    		}
    	}
    	
    	af_exit();
    }
	@Test
	public void preview_on_test() throws RequestExecuteMethodNotAssigned {
		RCCameraSetPreviewReq req = new RCCameraSetPreviewReq();
		req.setEnable(true);
		ModuleResponse resp = cameraModule.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCCameraSetPreviewDone );	
	}
	
	@Test	
	public void preview_off_test() throws RequestExecuteMethodNotAssigned {
		RCCameraSetPreviewReq req = new RCCameraSetPreviewReq();
		req.setEnable(false);
		ModuleResponse resp = cameraModule.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCCameraSetPreviewDone );	
	}
	
	@After
	public void clear(){
		cameraModule.destroy();
	}

}
