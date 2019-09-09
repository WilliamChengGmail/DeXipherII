package tirc.ma.dexipher2.unit_test;

import java.io.File;
import java.net.URL;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;


import tirc.ma.dexipher2.tools.JsonUtil;
import tirc.ma.dexipher2.tools.KitEncDecoder;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEnc;

@RunWith(SpringRunner.class)
@SpringBootTest
public class KitEncDecoderTest {

	//=====================================================================
	//
	// BigTestEnc
	//
	//=====================================================================
	
	@Test 
	public void decodeBigTestEnc_001() throws Exception {
		URL url = this.getClass().getResource("/kitenc/BigTest_ENC_20190221_1_COMBIN_LotID2.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("LCP55_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(0,enc.getAppMinor2());
		Assert.assertEquals(2370,enc.getAppBranch());
		Assert.assertEquals("650", enc.getKitId());
		Assert.assertEquals("LCP55-02211901",enc.getKitName());
		Assert.assertEquals("2020-02-21",enc.getExpirationDate());
		Assert.assertEquals(1743, enc.getLotId1());
		Assert.assertEquals(72, enc.getLotId2());
		Assert.assertEquals("02211901", enc.getLotNumber());
		Assert.assertEquals(ERecognitionVersion.V7, enc.getVersion());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertEquals(2, targets.size());		
		Assert.assertEquals(41, targets.get(0).size());
		Assert.assertEquals(24, targets.get(1).size());		
	}
	
	@Test 
	public void decodeBigTestEnc_002() throws Exception {
		URL url = this.getClass().getResource("/kitenc/BigTest_ENC_20190221_1_ZIPPED_COMBIN_LotID2.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("LCP55_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(0,enc.getAppMinor2());
		Assert.assertEquals(2370,enc.getAppBranch());
		Assert.assertEquals("650", enc.getKitId());
		Assert.assertEquals("LCP55-02211901",enc.getKitName());
		Assert.assertEquals("2020-02-21",enc.getExpirationDate());
		Assert.assertEquals(1743, enc.getLotId1());
		Assert.assertEquals(72, enc.getLotId2());
		Assert.assertEquals("02211901", enc.getLotNumber());
		Assert.assertEquals(ERecognitionVersion.V7, enc.getVersion());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertEquals(2, targets.size());		
		Assert.assertEquals(41, targets.get(0).size());
		Assert.assertEquals(24, targets.get(1).size());		
	}
	
	@Test 
	public void decodeBigTestEnc_003() throws Exception {
		URL url = this.getClass().getResource("/kitenc/BigTest_ENC_20190221_1.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("LCP55_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(0,enc.getAppMinor2());
		Assert.assertEquals(2193,enc.getAppBranch());
		Assert.assertEquals("650", enc.getKitId());
		Assert.assertEquals("LCP55-02211901",enc.getKitName());
		Assert.assertEquals("2020-02-21",enc.getExpirationDate());
		Assert.assertEquals(1743, enc.getLotId1());
		Assert.assertEquals(72, enc.getLotId2());
		Assert.assertEquals("02211901", enc.getLotNumber());
		Assert.assertEquals(ERecognitionVersion.V7, enc.getVersion());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNull(targets);		
	}
	
	
	//=====================================================================
	//
	// ALK Kit ENC
	//
	//=====================================================================
	@Test 
	public void decodeAlkKitEnc_001() throws Exception {
		URL url = this.getClass().getResource("/kitenc/APP ALK Kit ENC File_1.0.0.222_v8.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("ALK Kit",enc.getKitName());
		Assert.assertEquals("17050201", enc.getLotNumber());
		Assert.assertEquals("ALK_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(1,enc.getAppMinor2());
		Assert.assertEquals(222,enc.getAppBranch());
		Assert.assertEquals("1020", enc.getKitId());
		Assert.assertEquals(1743, enc.getLotId1());
		Assert.assertEquals(72, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-04-16",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNull(targets);			
	}
	
	@Test 
	public void decodeAlkKitEnc_002() throws Exception {
		URL url = this.getClass().getResource("/kitenc/APP ALK Kit ENC File_1.0.0.222_v8_header2.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("ALK Kit",enc.getKitName());
		Assert.assertEquals("17050201", enc.getLotNumber());
		Assert.assertEquals("ALK_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(1,enc.getAppMinor2());
		Assert.assertEquals(222,enc.getAppBranch());
		Assert.assertEquals("1020", enc.getKitId());
		Assert.assertEquals(1743, enc.getLotId1());
		Assert.assertEquals(72, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-04-16",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNotNull(targets);	
		Assert.assertEquals(1, targets.size());		
		Assert.assertEquals(28, targets.get(0).size());
	}
	
	@Test 
	public void decodeAlkKitEnc_003() throws Exception {
		URL url = this.getClass().getResource("/kitenc/APP ALK Kit ENC File_1.0.0.222_ZQ3.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("ALK-07031901",enc.getKitName());
		Assert.assertEquals("07031901", enc.getLotNumber());
		Assert.assertEquals("ALK_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(1,enc.getAppMinor2());
		Assert.assertEquals(222,enc.getAppBranch());
		Assert.assertEquals("1020", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(118, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-07-03",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNull(targets);			
	}
	
	@Test 
	public void decodeAlkKitEnc_004() throws Exception {
		URL url = this.getClass().getResource("/kitenc/APP ALK Kit ENC File_1.0.0.222_ZQ3_header2.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("ALK-07031901",enc.getKitName());
		Assert.assertEquals("07031901", enc.getLotNumber());
		Assert.assertEquals("ALK_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(1,enc.getAppMinor2());
		Assert.assertEquals(222,enc.getAppBranch());
		Assert.assertEquals("1020", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(118, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-07-03",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNotNull(targets);	
		Assert.assertEquals(1, targets.size());		
		Assert.assertEquals(27, targets.get(0).size());
	}
	
	
	//=====================================================================
	//
	// APP_EGFR Kit ENC
	//
	//=====================================================================
	@Test 
	public void decodeEGFRKitEnc_001() throws Exception {
		URL url = this.getClass().getResource("/kitenc/APP_EGFR Kit ENC File_1.0.0.219_1.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("EGFR-19042401",enc.getKitName());
		Assert.assertEquals("19042401", enc.getLotNumber());
		Assert.assertEquals("EGFR_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(1,enc.getAppMinor2());
		Assert.assertEquals(219,enc.getAppBranch());
		Assert.assertEquals("191", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(1009, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-04-24",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNull(targets);			
	}
	
	@Test 
	public void decodeEGFRKitEnc_002() throws Exception {
		URL url = this.getClass().getResource("/kitenc/APP_EGFR Kit ENC File_1.0.0.219_1_header2.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("EGFR-19042401",enc.getKitName());
		Assert.assertEquals("19042401", enc.getLotNumber());
		Assert.assertEquals("EGFR_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(1,enc.getAppMinor2());
		Assert.assertEquals(219,enc.getAppBranch());
		Assert.assertEquals("191", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(1009, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-04-24",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNotNull(targets);	
		Assert.assertEquals(1, targets.size());		
		Assert.assertEquals(42, targets.get(0).size());		
	}
	@Test 
	public void decodeEGFRKitEnc_003() throws Exception {
		URL url = this.getClass().getResource("/kitenc/APP_EGFR Kit ENC File_1.0.0.219_1_ZQ_3.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("EGFR-07031903",enc.getKitName());
		Assert.assertEquals("07031903", enc.getLotNumber());
		Assert.assertEquals("EGFR_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(1,enc.getAppMinor2());
		Assert.assertEquals(219,enc.getAppBranch());
		Assert.assertEquals("191", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(118, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-07-03",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNull(targets);			
	}
	
	@Test 
	public void decodeEGFRKitEnc_004() throws Exception {
		URL url = this.getClass().getResource("/kitenc/APP_EGFR Kit ENC File_1.0.0.219_1_ZQ_3_header2.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("EGFR-07031903",enc.getKitName());
		Assert.assertEquals("07031903", enc.getLotNumber());
		Assert.assertEquals("EGFR_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(1,enc.getAppMinor2());
		Assert.assertEquals(219,enc.getAppBranch());
		Assert.assertEquals("191", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(118, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-07-03",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNotNull(targets);	
		Assert.assertEquals(1, targets.size());		
		Assert.assertEquals(42, targets.get(0).size());		
	}
	
	//=====================================================================
	//
	// ROS BigTest
	//
	//=====================================================================
	@Test 
	public void decodeROSBigTestEnc_001() throws Exception {
		URL url = this.getClass().getResource("/kitenc/ROS1_V6_BigTest_20190502_1.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("ROS-19050201",enc.getKitName());
		Assert.assertEquals("19050201", enc.getLotNumber());
		Assert.assertEquals("ROS1_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(0,enc.getAppMinor2());
		Assert.assertEquals(2117,enc.getAppBranch());
		Assert.assertEquals("626", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(1009, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-05-02",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNull(targets);			
	}
	
	@Test 
	public void decodeROSBigTestEnc_002() throws Exception {
		URL url = this.getClass().getResource("/kitenc/ROS1_V6_BigTest_20190502_1_ZIPPED2.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("ROS-07091901",enc.getKitName());
		Assert.assertEquals("07091901", enc.getLotNumber());
		Assert.assertEquals("ROS1_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(0,enc.getAppMinor2());
		Assert.assertEquals(2375,enc.getAppBranch());
		Assert.assertEquals("626", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(1009, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-07-09",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNull(targets);		
	}
	@Test 
	public void decodeROSBigTestEnc_003() throws Exception {
		URL url = this.getClass().getResource("/kitenc/ROS1_V6_BigTest_20190502_1_ZIPPED2_COMBIN.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("ROS-07091901",enc.getKitName());
		Assert.assertEquals("07091901", enc.getLotNumber());
		Assert.assertEquals("ROS1_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(0,enc.getAppMinor2());
		Assert.assertEquals(2375,enc.getAppBranch());
		Assert.assertEquals("626", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(1009, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-07-09",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNotNull(targets);	
		Assert.assertEquals(1, targets.size());		
		Assert.assertEquals(19, targets.get(0).size());				
	}
	
	@Test 
	public void decodeROSBigTestEnc_004() throws Exception {
		URL url = this.getClass().getResource("/kitenc/ROS1_V6_BigTest_20190502_1_ZIPPED2_un_COMBIN.enc");
		Assert.assertNotNull(url);
		File f = FileUtils.toFile(url);
		Assert.assertNotNull(f);
		KitEnc enc = KitEncDecoder.decode(f);
		Assert.assertEquals("ROS-07091901",enc.getKitName());
		Assert.assertEquals("07091901", enc.getLotNumber());
		Assert.assertEquals("ROS1_APP", enc.getAppName());
		Assert.assertEquals(1,enc.getAppMajor1());
		Assert.assertEquals(0,enc.getAppMinor1());
		Assert.assertEquals(0,enc.getAppMinor2());
		Assert.assertEquals(2375,enc.getAppBranch());
		Assert.assertEquals("626", enc.getKitId());
		Assert.assertEquals(860, enc.getLotId1());
		Assert.assertEquals(1009, enc.getLotId2());
		Assert.assertEquals(ERecognitionVersion.V6, enc.getVersion());
		Assert.assertEquals("2020-07-09",enc.getExpirationDate());
		
		List<List<String>> targets = JsonUtil.fromJsonString(enc.getLotIdV2(), List.class);
		Assert.assertNotNull(targets);	
		Assert.assertEquals(1, targets.size());		
		Assert.assertEquals(19, targets.get(0).size());		
	}
	
}
