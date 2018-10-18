package tirc.ma.reader;

import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleException;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBSetCameraDone;
import tirc.ma.modules.reader.bmb.intf.RBSetCameraReq;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedDone;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorLedDone;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorLedReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoFromHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingDoneResp;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorMoveDoneResp;
import tirc.ma.modules.reader.bmb.intf.RBSetFlourShutterDone;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorShutterReq;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusDone;
import tirc.ma.modules.reader.bmb.intf.RBGetStatusReq;
import tirc.ma.modules.reader.camera.ReaderCameraResponse;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;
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
import tirc.ma.modules.reader.camera.intf.RCRecogCheckFluorImageDone;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckFluorImageReq;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckStdImageDone;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckStdImageReq;
import tirc.ma.modules.reader.camera.intf.RCRecogEnterDone;
import tirc.ma.modules.reader.camera.intf.RCRecogEnterReq;
import tirc.ma.modules.reader.camera.intf.RCRecogExitDone;
import tirc.ma.modules.reader.camera.intf.RCRecogExitReq;
import tirc.ma.modules.reader.camera.intf.RCRecogGetResultDone;
import tirc.ma.modules.reader.camera.intf.RCRecogGetResultReq;

@RunWith(SpringRunner.class)
@SpringBootTest
public class AutoFocuProcTests {

	private static final Logger logger = LoggerFactory.getLogger(AutoFocuProcTests.class);

	int curX = 0;
	int curY = 0;
	int curZ = 0;
	
	int initX = 34714;
	int	initY = 20544;
	int initZ = 46000;
	int start_step =  1200;
	int end_step   = -1200;
	int min_setp   =  10;
	
	String BL_ExposureTime = "20000";
	String BL_Gain         = "0";
	
	String FL1_ExposureTime = "50000";
	String FL1_Gain         = "0";

	String FL2_ExposureTime = "200000";
	String FL2_Gain         = "0";
	
	
	@Autowired 
	private ModuleManager mm;
	
	@Before
	public void prepare() throws ModuleException {
		mm.init();
		
		logger.debug("Motor Homing");	
		// Homing Command to Initial the Location Record
		RBMotorHomingReq req = new RBMotorHomingReq(true);
		ModuleResponse resp = mm.execute(req).blockingLast();
		assertTrue(resp instanceof RBMotorHomingDoneResp);		
		RBMotorHomingDoneResp HomingResp = (RBMotorHomingDoneResp)resp;
		assertTrue(HomingResp.getMotorHomingDone());
		
		// camera on
		logger.debug("Camera On");
		RBSetCameraReq camEnableReq = new RBSetCameraReq(1);
		resp = mm.execute(camEnableReq).blockingLast();
		assertTrue(resp instanceof RBSetCameraDone);		
		
		// wait camera online
		logger.debug("Check camera online");
		RCCameraGetStatusReq camStatusReq = new RCCameraGetStatusReq();
		Observable.interval(1, TimeUnit.SECONDS)
			.flatMap(i -> mm.execute(camStatusReq))
			.cast(RCCameraGetStatusDone.class)
			.filter(status -> ((Boolean)status.getStatus(RCCameraGetStatusDone.Type.CAMERA_ONLINE) ))
			.take(1)
			.blockingLast();
	
		// shutter close
		setFluorShutter(0);
		
		// flash_led on
		logger.debug("flash_led on");
		setBrightLED(1);
		// preview on
		logger.debug("camera preview on");
		preview_switch(true);
	}
	
	@After
	public void clear() throws ModuleException {

		// shutter close
		setFluorShutter(0);

		// flash_led on
		logger.debug("flash_led on");
    	setCameraFeature(RCCameraSetFeatureReq.PixelFormat.Mono8, BL_ExposureTime, BL_Gain);
		setBrightLED(1);

		
		// flash_led off
		//logger.debug("flash_led off");
		//flashled_switch(false);
		// preview off
		//logger.debug("camera preview off");
		//preview_switch(false);
		
		// camera off
		//logger.debug("Camera Off");
		//RBCameraSetPowerReq camEnableReq = new RBCameraSetPowerReq(false);
		//ModuleResponse resp = mm.execute(camEnableReq).blockingLast();
		//assertTrue(resp instanceof RBCameraSetPowerDone);	
		
		
		
		mm.deinit();
	}
	
	
	private void preview_switch(boolean onoff) throws ModuleException {
		RCCameraSetPreviewReq req = new RCCameraSetPreviewReq();
		req.setEnable(onoff);
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCCameraSetPreviewDone );	
	}
	
	
	private void setBrightLED(int expected) throws ModuleException {
		
		RBSetBrightLedReq req = new RBSetBrightLedReq(expected);
		ModuleResponse resp = mm.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetBrightLedDone);	
		
		// check led status
		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = mm.execute(statusReq).blockingLast();
		int result = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.BRIGHT_LED_STATE);
		assertTrue(expected==result);		
	}
	
	private void fluorled_switch(int expected) throws ModuleException {
		
		RBSetFluorLedReq req = new RBSetFluorLedReq(expected, 90);
		ModuleResponse resp = mm.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetFluorLedDone);	
		
		// check led status
		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = mm.execute(statusReq).blockingLast();
		int result = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.FLUOR_LED_STATE);
		assertTrue(expected==result);		
	}
	
	private void setFluorShutter (int expected) throws ModuleException {
		
		RBSetFluorShutterReq req = new RBSetFluorShutterReq(expected);
		ModuleResponse resp = mm.execute(req).blockingLast();
		assertTrue(resp instanceof RBSetFlourShutterDone);	
		
		// check shutter status
		RBGetStatusReq statusReq = new RBGetStatusReq();
		resp = mm.execute(statusReq).blockingLast();
		int result = ((RBGetStatusDone)resp).getStatus(RBGetStatusDone.RBStatusType.FLUOR_SHUTTER_STATE);
		assertTrue(expected==result);		
		
	}
	
	private int af_init(int imgBits, int base, int start, int end, int minMove) throws ModuleException {
		RCAutoFocusEnterReq req = new RCAutoFocusEnterReq();
		
		req.setImgBits(imgBits); //???
		req.setBasePos(base);
		req.setRelativeStartPos(start);
		req.setRelativeEndPos(end);
		req.setMinMoveStep(minMove);
		
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCAutoFocusEnterDone );
		return ((RCAutoFocusEnterDone)resp).getPos();
	} 

	private void af_exit() throws ModuleException {
		RCAutoFocusExitReq req = new RCAutoFocusExitReq();
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCAutoFocusExitDone );
	}	
	
	private ReaderCameraResponse af_check(int pos) throws ModuleException {
		RCAutoFocusCheckReq req = new RCAutoFocusCheckReq();
		req.setPos(pos);
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue((resp instanceof RCAutoFocusCheckNext) || (resp instanceof RCAutoFocusCheckDone));
		return (ReaderCameraResponse)resp;
	}
	
	private void setCameraFeature(RCCameraSetFeatureReq.PixelFormat format, String exposureTimeAbs, String gain) throws ModuleException {
		RCCameraSetFeatureReq req = new RCCameraSetFeatureReq();
		req.setPixelFormat(format);
		req.setFeature(RCCameraSetFeatureReq.Feature.ExposureTimeAbs, exposureTimeAbs);
		req.setFeature(RCCameraSetFeatureReq.Feature.Gain, gain);
		
		ModuleResponse resp = mm.execute(req).blockingLast();
		
		Assert.assertTrue(resp instanceof RCCameraSetFeatureDone );
	}
	
	private void recog_init() throws ModuleException {
		RCRecogEnterReq req = new RCRecogEnterReq();
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCRecogEnterDone );
	}
	private void recog_exit() throws ModuleException {
		RCRecogExitReq req = new RCRecogExitReq();
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCRecogExitDone);
	}
	private RCRecogCheckStdImageDone recog_take_white_image() throws ModuleException {
		RCRecogCheckStdImageReq req = new RCRecogCheckStdImageReq();
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCRecogCheckStdImageDone);
		return (RCRecogCheckStdImageDone) resp;
	}

	private void recog_take_fluor_image(int idx) throws ModuleException {
		RCRecogCheckFluorImageReq req = new RCRecogCheckFluorImageReq();
		req.setIndex(idx);
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCRecogCheckFluorImageDone);
	}
	
	private RCRecogGetResultDone recog_get_result() throws ModuleException {
		RCRecogGetResultReq req = new RCRecogGetResultReq();
		ModuleResponse resp = mm.execute(req).blockingLast();
		Assert.assertTrue(resp instanceof RCRecogGetResultDone);
		return (RCRecogGetResultDone)resp;
	}
	
	private void gotoLocationformHome(int x, int y, int z) throws ModuleException {
			
		curX = x;
		curY = y;
		curZ = z;
			
		// Move to Location
		RBMotorGotoFromHomeReq req_Move = new RBMotorGotoFromHomeReq(curX,curY,curZ);
		ModuleResponse resp_Move = mm.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
			
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
	}
	private void gotoLocationformHome(int z) throws ModuleException {
		
		curZ = z;
			
		// Move to Location
		RBMotorGotoFromHomeReq req_Move = new RBMotorGotoFromHomeReq(curX,curY,curZ);
		ModuleResponse resp_Move = mm.execute(req_Move).blockingFirst();
		assertTrue(resp_Move instanceof RBMotorMoveDoneResp);	
			
		RBMotorMoveDoneResp MoveResp = (RBMotorMoveDoneResp)resp_Move;
		assertTrue(MoveResp.getMotorMoveDone());
	}
	
	@Test
    public void executeAutoFocusTest() throws ModuleException {
		
		gotoLocationformHome(initX, initY, initZ);
		
    	setCameraFeature(RCCameraSetFeatureReq.PixelFormat.Mono8, BL_ExposureTime, BL_Gain);
    	
    	int pos = af_init(8, initZ, start_step, end_step, min_setp);
        	
    	while (true) {
   	
    		logger.debug("====> next pos: {}", pos);
    		gotoLocationformHome(pos);

    		ReaderCameraResponse resp = af_check(pos);
    		if (resp instanceof RCAutoFocusCheckNext) {
    			pos = ((RCAutoFocusCheckNext)resp).getPos();
    		} else {
    			RCAutoFocusCheckDone done = (RCAutoFocusCheckDone)resp;
    			logger.debug("@@@@@@status:{}", done.getStatus());
    			logger.debug("@@@@@@best pos:{}", done.getPos());
    			gotoLocationformHome(done.getPos());
    			if (done.getStatus()>0) pos = done.getPos();
    			else pos = -1;
    			break;
    		}
    	}
    	
    	af_exit();
    	
    	assertTrue ("autofocus failed....", pos > 0) ;

    	recog_init();
    	
    	logger.debug("recog white image");
    	RCRecogCheckStdImageDone stdImg = recog_take_white_image();
    	long numOfBead = stdImg.getNumOfBead(BeadVersionEnum.V6);
    	logger.debug("found {} beads in the white image", numOfBead);
    	
    	if (numOfBead>0) {
    		
	    	// flash_led off
			logger.debug("flash_led off");
			setBrightLED(0);
	
			// shutter on
			logger.debug("shutter on");
			setFluorShutter(1);
	
	    	logger.debug("take fluor picture 1");
			// set camera feature
	    	setCameraFeature(RCCameraSetFeatureReq.PixelFormat.Mono8, FL1_ExposureTime, FL1_Gain);
	    	recog_take_fluor_image(0);

	    	logger.debug("take fluor picture 2");
			// set camera feature
	    	setCameraFeature(RCCameraSetFeatureReq.PixelFormat.Mono8, FL2_ExposureTime, FL2_Gain);
	    	recog_take_fluor_image(1);
	    	
	    	logger.debug("===== recog result =====");
	    	RCRecogGetResultDone result = recog_get_result();
	    	List<BeadInfo> beadList = result.getInfoList();
	    	beadList.forEach(System.out::println);
    	}
    	
    	recog_exit();
    	
    	
    }


}
