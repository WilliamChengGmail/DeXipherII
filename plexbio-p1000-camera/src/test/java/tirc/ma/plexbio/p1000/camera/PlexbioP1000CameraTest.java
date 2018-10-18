package tirc.ma.plexbio.p1000.camera;

import java.util.List;

import javax.annotation.Resource;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import tirc.lib.comm.codec.ATCmdCodec;
import tirc.lib.comm.datalink.ByPassDataLink;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.RequestExecuteMethodNotAssigned;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckNext;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusCheckReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusEnterDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusEnterReq;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusExitDone;
import tirc.ma.modules.reader.camera.intf.RCAutoFocusExitReq;
import tirc.ma.plexbio.p1000.camera.Camera.FocusRegionLimitInfo;
import tirc.ma.plexbio.p1000.camera.cmd.BlockMode;

@RunWith(SpringRunner.class)
@SpringBootTest
public class PlexbioP1000CameraTest {

	ZMQCommDispatcher cameraDisp;
	Camera camera;
		
	@Before
	public void prepare(){
		System.out.println("== enter init == ");
		boolean b_show_keep_alive = true;
		cameraDisp = new ZMQCommDispatcher(new ATCmdCodec("tirc.ma.plexbio.p1000.camera.cmd"), new ByPassDataLink()) ;
		cameraDisp.setPubUrl("tcp://*:" + 5555);//5555
		cameraDisp.setPullUrl("tcp://*:" + 5554);//5554
		cameraDisp.open();
		camera = new Camera();
		camera.setCommDispatcher(cameraDisp);
		camera.init("d:/experiment/",
				true,
				System.getProperty("user.dir") + "\\camera\\", 
				System.getProperty("user.dir") + "\\camera\\runConsole.bat",
				"PMS1_Camera_no_window");
		System.out.println("== exit init == ");
	}
	
	//@Test
	public void executeTest1() {
		try {
			System.out.println("== into executeTest1 == ");
			while(!camera.isCameraOnline()){
				Thread.sleep(1000);
			}
			//Thread.sleep(5000);
			camera.startPreview();
			Thread.sleep(5000);
			camera.stopPreview();
			System.out.println("== exit executeTest1 == ");
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	
	//@Test
	public void executeTest2() {
		try {
			System.out.println("== into executeTest2 == ");
			while(!camera.isCameraOnline()){
				Thread.sleep(1000);
			}
			Thread.sleep(1000);
			FocusRegionLimitInfo focusRegionLimitInfo = camera.getFoucsRegionLimitInfo();
			int ret =camera.initAutoFocus(focusRegionLimitInfo.img_width_max, focusRegionLimitInfo.img_height_max, 8, 37809, -1200, 1200, 1);
			Thread.sleep(1000);
			ret = camera.reqNextMotorZPos();
			int nextMotorZPos = camera.getNextMotorZPos();
			System.out.println("nextMotorZPos: " + nextMotorZPos);
			ret = camera.doAutoFocus(nextMotorZPos);
			System.out.println("autoFocusResult: " + camera.getiAFProcStatus());
			if(camera.getiAFProcStatus() == 1){
				camera.getiFocusMotorZPos();
				camera.getiFocusStatus();
			}
			ret = camera.exitAutoFocus();
			System.out.println("== exit executeTest2 == ");
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	
	@Test
	public void executeTest3() {
		try {
			System.out.println("== into executeTest3 == ");
			while(!camera.isCameraOnline()){
				Thread.sleep(1000);
			}
			Thread.sleep(1000);
			FocusRegionLimitInfo focusRegionLimitInfo = camera.getFoucsRegionLimitInfo();
			int ret =camera.initBetterId(focusRegionLimitInfo.img_width_max, focusRegionLimitInfo.img_height_max);
			if(ret != Camera.SUCCESS){
				System.out.println("Time out!");
				return;
			}
			Thread.sleep(1000);
			ret = camera.doWhiteRecog(0, 1, 1, 27, 0.95f, 8, "");
			if(ret != Camera.SUCCESS){
				System.out.println("Time out!");
				return;
			}
			long lNumOfBead = camera.getV6lNumOfBeads();
			System.out.println("lNumOfBead: " + lNumOfBead);
			if(lNumOfBead != 0){
				ret = camera.doFluRecog(0, 8, "");
				if(ret != Camera.SUCCESS){
					System.out.println("Time out!");
					return;
				}
				camera.queryBetterIdResult();
				List<BeadInfo> infoList = camera.getBeadInfoList();
			}
			ret = camera.exitBetterId();
			System.out.println("== exit executeTest3 == ");
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	
	//@Test
	public void executeTest4() {
		try {
			System.out.println("== into executeTest4 == ");
			while(!camera.isCameraOnline()){
				Thread.sleep(1000);
			}
			Thread.sleep(1000);
			FocusRegionLimitInfo focusRegionLimitInfo = camera.getFoucsRegionLimitInfo();
			int ret =camera.initWellCenterDet(focusRegionLimitInfo.img_width_max, focusRegionLimitInfo.img_height_max, 8, 6000, 1.058820f, 0.312500f);
			Thread.sleep(1000);
			ret = camera.setInitialCenterPos(0, 0);
			ret = camera.setSequenceInput(0, 0, 0, false);
			ret = camera.setSequenceInput(1, 0, 0, false);
			ret = camera.outputWellCenterOffset();
			System.out.println(camera.getiCenterMotorOffsetX() + "," + camera.getiCenterMotorOffsetY());
			camera.exitWellCenterDet();
			System.out.println("== exit executeTest4 == ");
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	
	//@Test
	public void testReceiveData() {
		try {
			System.out.println("== into executeTest2 == ");
			while(!camera.isCameraOnline()){
				Thread.sleep(1000);
			}
			Thread.sleep(60000);
			System.out.println("== exit executeTest2 == ");
		} catch (InterruptedException e) {
			e.printStackTrace();
		}
	}
	
	public void testSetFeatureValue() {
		camera.prepareToSetFeatureValue(BlockMode.Block);
		if(camera.setFeatureValue("PixelFormat", camera.PixelFormat_Mono8, BlockMode.Block) != camera.SUCCESS)
			camera.afterSetFeatureValueDone(BlockMode.Block);
		if(camera.setFeatureValue("ExposureTimeAbs", "15000", BlockMode.Block) != camera.SUCCESS)
			camera.afterSetFeatureValueDone(BlockMode.Block);
		if(camera.setFeatureValue("Gain", "10", BlockMode.Block) != camera.SUCCESS)
			camera.afterSetFeatureValueDone(BlockMode.Block);
		camera.afterSetFeatureValueDone(BlockMode.Block);
	}
	
	@After
	public void clear(){
		System.out.println("== enter clear == ");
		camera.deinit();
		cameraDisp.close();
		System.out.println("== exit clear == ");
	}

}
