package tric.ma.dexipher_qrcode;

import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;


import tirc.ma.dexipher_qrcode.Enc2QRCode;
import tirc.ma.dexipher_qrcode.QRCode2Enc;
import tirc.ma.dexipher_qrcode.QREncConst;
import tirc.ma.dexipher_qrcode.QREncUtil;

public class QRCodeTest {
	static String ENC_NAME = "MY_BIG_TEST";
	static int CHAR_SIZE = 1200;
	
	byte[] inputData;
	QRCode2Enc decoder;
	
	@Before
	public void loadTestDat() throws Exception{
		URL url = this.getClass().getResource("/ROS1_V6_BigTest_20190502_1_ZIPPED2_COMBIN.enc");
		String path = new File(url.toURI()).getPath();
	
		inputData = QREncUtil.loadFile(path);
		
		decoder = new QRCode2Enc() {

			@Override
			public void onConnected(boolean connected) {	
			}

			@Override
			public void dataParsed(int parseResult, List<Byte> data, int payloadIdx) {
				Assert.assertEquals(0, parseResult);
				
				if (this.isCompleted()) {
					byte[] decodeData = this.decodePayload();
					for (int i=0; i<decodeData.length; i++) {
						Assert.assertEquals(inputData[i], decodeData[i]);
					}					
				}								
			}
		};
	}
	
	/**
	 * Normal Test
	 * @throws Exception
	 */
	@Test
	public void encodeTest_001() throws Exception{
		
		
		decoder = new QRCode2Enc() {

			@Override
			public void onConnected(boolean connected) {	
			}

			@Override
			public void dataParsed(int parseResult, List<Byte> data, int payloadIdx) {
				Assert.assertEquals(0, parseResult);
				
				if (this.isCompleted()) {
					byte[] decodeData = this.decodePayload();
					for (int i=0; i<decodeData.length; i++) {
						Assert.assertEquals(inputData[i], decodeData[i]);
					}					
				}								
			}
		};
		
		List<byte[]> dataList = Enc2QRCode.encode(inputData,ENC_NAME, CHAR_SIZE);
		

		
		for (int i=0; i<dataList.size(); i++) {
			byte[] aQRCodeData = dataList.get(i);
			
			List<Byte> receivedBytes = new ArrayList<>();
			QREncUtil.copyBytes(aQRCodeData, 0, receivedBytes);
			
			decoder.onReceived(receivedBytes);
		}
	}
	
	
	/**
	 * Modify a char in encode data
	 * to check if the error can be detected.
	 * 
	 * @throws Exception
	 */
	@Test
	public void blockErrorTest_001() throws Exception{
				
		List<byte[]> dataList = Enc2QRCode.encode(inputData,ENC_NAME, CHAR_SIZE);		
		
		decoder = new QRCode2Enc() {

			@Override
			public void onConnected(boolean connected) {	
			}

			@Override
			public void dataParsed(int parseResult, List<Byte> data, int payloadIdx) {
				Assert.assertEquals(QREncConst.ERROR_CODE_CHECKSUM, parseResult);
			}
		};
		
		for (int i=0; i<dataList.size(); i++) {
			byte[] aQRCodeData = dataList.get(i);
			
			//write incorrect char
			aQRCodeData[QREncConst.PAYLOAD_SECTION_OFFSET+2] = 38;  
			
			List<Byte> receivedBytes = new ArrayList<>();
			QREncUtil.copyBytes(aQRCodeData, 0, receivedBytes);
			
			decoder.onReceived(receivedBytes);
		}
	}
	
	/**
	 * Modify data checksum each block
	 * to check if the error can be detected.
	 * 
	 * @throws Exception
	 */
	
	@Test
	public void dataChecksumErrorTest_001() throws Exception{
		
		Random ran = new Random();
				
		List<byte[]> dataList = Enc2QRCode.encode(inputData,ENC_NAME, CHAR_SIZE);		
		
		decoder = new QRCode2Enc() {

			@Override
			public void onConnected(boolean connected) {	
			}

			@Override
			public void dataParsed(int parseResult, List<Byte> data, int payloadIdx) {
				//Assert.assertEquals(QREncConst.ERROR_CODE_CHECKSUM, parseResult);
				
				if (payloadIdx==dataList.size()-1)  {
					Assert.assertEquals(QREncConst.ERROR_CODE_CHECKSUM, parseResult);
				} else {
					Assert.assertEquals(0, parseResult);
				}
				
				Assert.assertEquals(false, this.isCompleted());
				
			}
		};

		//write error data checksum
		byte[] datachecksum = new byte[QREncConst.DATA_CHECKSUM_FIELD_SIZE];
		for (int d=0; d<datachecksum.length; d++) {
			datachecksum[d] = (byte) (ran.nextInt(10) +'0');
		}
		
		for (int i=0; i<dataList.size(); i++) {
			byte[] aQRCodeData = dataList.get(i);
						
		    System.arraycopy(datachecksum, 0, aQRCodeData, QREncConst.CHECKSUM_SECTION_OFFSET, datachecksum.length); 
			
			List<Byte> receivedBytes = new ArrayList<>();
			QREncUtil.copyBytes(aQRCodeData, 0, receivedBytes);
			
			decoder.onReceived(receivedBytes);
		}
	}
	/**
	 * Modify data checksum in one of block
	 * to check if the error can be detected.
	 * 
	 * @throws Exception
	 */
	
	@Test
	public void dataChecksumErrorTest_002() throws Exception{
		Random ran = new Random();
		
		List<byte[]> dataList = Enc2QRCode.encode(inputData,ENC_NAME, CHAR_SIZE);		
		
		decoder = new QRCode2Enc() {

			@Override
			public void onConnected(boolean connected) {	
			}

			@Override
			public void dataParsed(int parseResult, List<Byte> data, int payloadIdx) {
				
			}
		};
		
		int errIdx = 1;
		byte[] datachecksum = new byte[QREncConst.DATA_CHECKSUM_FIELD_SIZE];
		for (int d=0; d<datachecksum.length; d++) {
			datachecksum[d] = (byte) (ran.nextInt(10) +'0');
		}
		
		for (int i=0; i<dataList.size(); i++) {
			byte[] aQRCodeData = dataList.get(i);
			
			if (errIdx==i) {
				
				System.arraycopy(datachecksum, 0, aQRCodeData, QREncConst.CHECKSUM_SECTION_OFFSET, datachecksum.length);
			}
			
			List<Byte> receivedBytes = new ArrayList<>();
			QREncUtil.copyBytes(aQRCodeData, 0, receivedBytes);
			
			decoder.onReceived(receivedBytes);
		}	
		
		Assert.assertEquals(dataList.size(), decoder.getTotalCount());
		Assert.assertEquals(dataList.size()-(errIdx+1), decoder.getCompletedNum());
	}
}
