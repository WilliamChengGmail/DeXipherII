package tirc.ma.plexbio.p1000.camera;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;

import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import tirc.lib.comm.codec.ATCmdCodec;
import tirc.lib.comm.datalink.ByPassDataLink;
import tirc.ma.plexbio.p1000.camera.cmd.BlockMode;
import tirc.tool.test_tool.TestMethodCollector;
import tirc.tool.test_tool.TestReportInfo;
import tirc.tool.test_tool.TestType;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestReportInfo( target=tirc.ma.plexbio.p1000.camera.Camera.class, type=TestType.Unit )
public class FS001_Camera extends TestMethodCollector {
	
	static ZMQCommDispatcher cameraDisp = null;
	static Camera camera = null;
	
	@BeforeClass
	public static void prepareCamera() {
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
		
		while(!camera.isCameraOnline()) {
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
	}
	
	@Test
	public void TC001_SetSinglaFeatureValueTest() {
		int ret = camera.setSingleFeatureValue("ExposureTimeAbs", "500000", BlockMode.Block);
		assertEquals(ret, Camera.SUCCESS);
	}
	
	@Test
	public void TC002_SetFeatureValueTest() {
		int ret = camera.prepareToSetFeatureValue(BlockMode.Block);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.setFeatureValue("ExposureTimeAbs", "500000", BlockMode.Block);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.afterSetFeatureValueDone(BlockMode.Block);
		assertEquals(ret, Camera.SUCCESS);
	}
	
	@Test
	public void TC003_ShootTest() {
		int ret = camera.shoot();
		assertEquals(ret, Camera.SUCCESS);
	}
	
	@Test
	public void TC004_AutoFocusTest() {
		int ret = camera.initAutoFocus(
				Camera.RESOLUTION_WIDTH, 
				Camera.RESOLUTION_HEIGHT, 
				8, 
				5000, 
				4500, 
				5500, 10);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.doAutoFocus(5000);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.exitAutoFocus();
		assertEquals(ret, Camera.SUCCESS);
	}
	
	@Test 
	public void TC005_BetterIdTest() {
		int ret = camera.initBetterId(
				Camera.RESOLUTION_WIDTH, 
				Camera.RESOLUTION_HEIGHT);
		assertEquals(ret, Camera.SUCCESS);
		ClassLoader classLoader = getClass().getClassLoader();
		File whiteFile = new File(classLoader.getResource("18.jpg").getFile());
		File flu1File = new File(classLoader.getResource("18_1_FL.jpg").getFile());
		File flu2File = new File(classLoader.getResource("18_2_FL.jpg").getFile());
		System.out.println(whiteFile.getAbsolutePath());
		ret = camera.setBetterIdMode(6);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.doWhiteRecog(0, 1, 1, 27, 0.95f,	8, 
				whiteFile.getAbsolutePath());
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.doFluRecog(0, 8, flu1File.getAbsolutePath());
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.doFluRecog(1, 8, flu2File.getAbsolutePath());
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.queryBetterIdResult();
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.exitBetterId();
		assertEquals(ret, Camera.SUCCESS);
	}
	
	@Test 
	public void TC006_WellCenterDetTest() {
		int ret =camera.initWellCenterDet(
				Camera.RESOLUTION_WIDTH, 
				Camera.RESOLUTION_HEIGHT, 
				8, 6000, 1.058820f, 0.312500f);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.setInitialCenterPos(0, 0);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.setSequenceInput(0, 0, 0, false);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.setSequenceInput(1, 0, 0, false);
		assertEquals(ret, Camera.SUCCESS);
		ret = camera.outputWellCenterOffset();
		assertTrue(ret == Camera.SUCCESS || ret == -20304);
		System.out.println(camera.getiCenterMotorOffsetX() + "," + camera.getiCenterMotorOffsetY());
		ret = camera.exitWellCenterDet();
		assertEquals(ret, Camera.SUCCESS);
	}
}
