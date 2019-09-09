package tirc.ma.dexipher_qrcode;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;

import com.beust.jcommander.JCommander;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Enc2QRCode {
	
	private static final Logger logger = LoggerFactory.getLogger(Enc2QRCode.class);	
	
    private static Base64.Encoder encoder = Base64.getEncoder();
	        
    public Enc2QRCode() {
    }
    
	private static byte[] getHeader(String name, int totalNum, int idx) throws Exception {
	    
		//allocate header
	    byte[] headerBuf = new byte[QREncConst.HEADER_SECTION_SIZE];
	    Arrays.fill(headerBuf, (byte)0);
	    
	    //name	    
	    byte[] nameBuf = name.getBytes("US-ASCII"); 
	    if (nameBuf.length>QREncConst.NAME_FIELD_SIZE) throw new Exception("name field out of range");	   
	    System.arraycopy(nameBuf, 0, headerBuf, QREncConst.NAME_FIELD_OFFSET, nameBuf.length); 
	    //total_num
	    byte[] totalNumBuf = String.valueOf(totalNum).getBytes("US-ASCII");    
	    if (totalNumBuf.length>QREncConst.TOTAL_COUNT_FIELD_SIZE) throw new Exception("total_num field out of range");    
	    System.arraycopy(totalNumBuf, 0, headerBuf, QREncConst.TOTAL_COUNT_FIELD_OFFSET, totalNumBuf.length); 
	    //index
	    byte[] indexBuf = String.valueOf(idx).getBytes("US-ASCII");    
	    if (indexBuf.length>QREncConst.INDEX_FIELD_SIZE) throw new Exception("index field out of range");    
	    System.arraycopy(indexBuf, 0, headerBuf, QREncConst.INDEX_FIELD_OFFSET, indexBuf.length); 

	    return headerBuf;	    
   }
	
	private static byte[] getChecksum(byte[] header, byte[] payload) throws Exception {

		final int size = QREncConst.BLOCK_CHECKSUM_FIELD_SIZE;
		
		byte[] checksumBuf = new byte[size];
	    Arrays.fill(checksumBuf, (byte)0);
		
		int checksum = QREncUtil.getChecksum(header, payload, size);		
		logger.trace("checksum:{}", checksum);
		
		byte[] buf = String.valueOf(checksum).getBytes("US-ASCII");    
	    if (buf.length>size) throw new Exception("checksum field out of range");    
	    System.arraycopy(buf, 0, checksumBuf, 0, buf.length);	//fix bug, it should be based on buf's length	
	    
	    return checksumBuf;
	}
	
	private static byte[] getDataChecksum(byte[] data) throws Exception {
		
		final int size = QREncConst.DATA_CHECKSUM_FIELD_SIZE;
		
		byte[] checksumBuf = new byte[size];
	    Arrays.fill(checksumBuf, (byte)0);
		
		int checksum = QREncUtil.getChecksum(data, size);		
		logger.trace("checksum:{}", checksum);
		
		byte[] buf = String.valueOf(checksum).getBytes("US-ASCII");    
	    if (buf.length>size) throw new Exception("checksum field out of range");   
	    
	    System.arraycopy(buf, 0, checksumBuf, 0, buf.length); //fix bug, it should be based on buf's length		
	    
	    return checksumBuf;
		
	}
  

  
  private static int calaculateTotalImageCount(byte[] data, int splitSize) {
	  int num = data.length / splitSize;       
	  if (0!=data.length%splitSize) num++;
	  return num;
  }
  
  public static List<byte[]> encode(byte[] origData, String encName, int charSize) throws Exception {
	  
	    byte[] base64Data = encoder.encode(origData);
	    
	    logger.trace("orig data size: {}", origData.length);
	    logger.trace("base64 enc size: {}", base64Data.length);
	    
	    byte[] dataChecksum = getDataChecksum(base64Data);
	    
	    int payload_split_size = charSize-QREncConst.CHECKSUM_SECTION_SIZE-QREncConst.HEADER_SECTION_SIZE;
	    logger.trace("default split size: {}", payload_split_size);
	     
	    int total_num = calaculateTotalImageCount(base64Data,payload_split_size);
	    
	    logger.trace("total image count: {}", total_num);
	    
	    List<byte[]> result = new ArrayList<>(total_num);
	    
	    int payload_offset = 0;
	    for (int i=0; i<total_num; i++) {
	    	
	    	if ( (payload_offset+payload_split_size) >= base64Data.length) {
	    		payload_split_size = base64Data.length - payload_offset;
	    	}

	    	//payload 
	    	byte[] payload = new byte[payload_split_size];
	    	System.arraycopy(base64Data, payload_offset, payload, 0, payload_split_size);    	
	    	//header
	        byte[] header = getHeader(encName, total_num, i);        
	    	//block checksum
	    	byte[] checksum = getChecksum(header, payload);	    	        
	                 
	        byte[] contentBuf = new byte[QREncConst.CHECKSUM_SECTION_SIZE+QREncConst.HEADER_SECTION_SIZE+payload_split_size];

	        //data checksum
	        System.arraycopy(dataChecksum,0, contentBuf, QREncConst.CHECKSUM_SECTION_OFFSET+QREncConst.DATA_CHECKSUM_FIELD_OFFSET, dataChecksum.length);	        
	        //block checksum
	        System.arraycopy(checksum,0, contentBuf, QREncConst.CHECKSUM_SECTION_OFFSET+QREncConst.BLOCK_CHECKSUM_FIELD_OFFSET, checksum.length);
	        //header        
	        System.arraycopy(header, 0, contentBuf, QREncConst.HEADER_SECTION_OFFSET, header.length);
	        //payload
	        System.arraycopy(base64Data, payload_offset, contentBuf, QREncConst.PAYLOAD_SECTION_OFFSET, payload_split_size);
	        
	        result.add(contentBuf);
	        
	    	payload_offset+=payload_split_size;    	
	    }
	    
	    return result;
  }
  
  public static void main(String[] args) throws Exception {
	 Enc2QRCodeConfig config = new Enc2QRCodeConfig();
    
    JCommander jCommander = new JCommander(config);
    jCommander.parse(args);
    jCommander.setProgramName(Enc2QRCode.class.getSimpleName());
    if (config.help) {
      jCommander.usage();
      return;
    }
   
    byte[] origData = QREncUtil.loadFile(config.encFilePath);
    List<byte[]> dataList = encode(origData, config.encName, config.charSize);

    for (int i=0; i<dataList.size(); i++) {
    	byte[] contentBuf = dataList.get(i);
    	
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        /*
        if (config.errorCorrectionLevel != null) {
          hints.put(EncodeHintType.ERROR_CORRECTION, config.errorCorrectionLevel);
        }
        */

        //gen qrcode
        String content = new String(contentBuf, "US-ASCII");        
        Path outputPath = Paths.get(config.outputFolder, String.format("%s_%02d.%s", config.encName,i,config.imageFormat.toLowerCase()));        
        BitMatrix matrix = new MultiFormatWriter().encode(
        	content, 
        	BarcodeFormat.QR_CODE, 
        	config.width,
            config.height, 
            hints);        
        MatrixToImageWriter.writeToPath(matrix, config.imageFormat, outputPath);
                 
        logger.debug("img:{} size:{}", outputPath.toString(), contentBuf.length);        
    }
  }
  

}
