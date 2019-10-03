package tirc.ma.dexipher2.tools;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bouncycastle.asn1.x509.Target;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.dexipher_model.KitEnc;
import tirc.tool.rdbasst.ObjectConverter;

public class KitEncDecoder {
	
	private static final Logger logger = LoggerFactory.getLogger(KitEncDecoder.class);
    
	private static int KIT_NAME_OFFSET = 0;
	private static int KIT_NAME_LENGTH = 200;	
	
	private static int LOT_NUM_OFFSET = 200;
	private static int LOT_NUM_LENGTH = 40;
	
	private static int APP_NAME_OFFSET = 240;
	private static int APP_NAME_LENGTH = 40;
	
	private static int MAJOR1_OFFSET = 280;
	private static int MINOR1_OFFSET = 284;
	private static int MINOR2_OFFSET = 288;
	private static int BRANCH_OFFSET = 292;
	
	private static int KIT_ID_OFFSET = 296;
	private static int LOT_ID_1_OFFSET = 300;
	private static int LOT_ID_2_OFFSET = 304;	
	
	private static int EXPIRED_YEAR_OFFSET = 308;
	private static int EXPIRED_MONTH_OFFSET = 312;
	private static int EXPIRED_DAY_OFFSET = 316;
	
	private static int TARGET_SECTION_OFFSET = 320;
	private static int TARGET_COUNT_OFFSET = 324;
	
	
	
	private static int TARGET_SECTION_MARK = 0xFFFFFFFF;
	
	public static KitEnc decode(File file) throws Exception {
		byte[] data = {};
		data = new byte[(int) file.length()];
		InputStream is = new FileInputStream(file);
		is.read(data);
		is.close();
		
		return decode(data);
	}
	public static KitEnc decode(byte[] data) throws Exception {

		// kit name
		String KitName = parseString(data, KIT_NAME_OFFSET, KIT_NAME_LENGTH);
		logger.info("imported kitenc info, KitName:{}", KitName);

		// lot number
		String szLotNumber = parseString(data, LOT_NUM_OFFSET, LOT_NUM_LENGTH);
		logger.info("imported kitenc info, LotNumber:{}", szLotNumber);

		// app name
		String appName = parseString(data, APP_NAME_OFFSET, APP_NAME_LENGTH);
		logger.info("imported kitenc info, AppName:{}", appName);

		// major version
		int major1 = parseInt32(data, MAJOR1_OFFSET);
		logger.info("imported kitenc info, Major1 version:{}", major1);

		// minor version
		int minor1 = parseInt32(data, MINOR1_OFFSET);		
		logger.info("imported kitenc info, Minor version:{}", minor1);

		// minor2 version
		int minor2 = parseInt32(data, MINOR2_OFFSET);		
		logger.info("imported kitenc info, Minor2 version:{}", minor2);

		// branch version
		int branch = parseInt32(data, BRANCH_OFFSET);		
		logger.info("imported kitenc info, Branch version:{}", branch);

		// KIT
		int kitId = parseInt32(data, KIT_ID_OFFSET);

		// LOT1
		int lotId1 = parseInt32(data, LOT_ID_1_OFFSET);
		
		// LOT2
		int lotId2 = parseInt32(data, LOT_ID_2_OFFSET);

		// #365 - support v7 kitEnc
		KitEncHeaderBead kitBead = new KitEncHeaderBead(kitId);
		logger.info("Kit Bead V7:{} Code:{}", kitBead.isV7(), kitBead.getCode());

		KitEncHeaderBead lot1Bead = new KitEncHeaderBead(lotId1);
		logger.info("Lot1 Bead V7:{} Code:{}", lot1Bead.isV7(), lot1Bead.getCode());

		KitEncHeaderBead lot2Bead = new KitEncHeaderBead(lotId2);
		logger.info("Lot2 Bead V7:{} Code:{}", lot2Bead.isV7(), lot2Bead.getCode());

		int expired_year = parseInt32(data, EXPIRED_YEAR_OFFSET); 
		logger.info("Expired Year:{}", expired_year);

		int expired_month = parseInt32(data, EXPIRED_MONTH_OFFSET);
		logger.info("Expired Month:{}", expired_month);

		int expired_day = parseInt32(data, EXPIRED_DAY_OFFSET);
		logger.info("Expired Day:{}", expired_day);

		// new ENC Item
		KitEnc ke = new KitEnc();
		ke.setKitName(KitName);
		ke.setLotNumber(szLotNumber);
		ke.setAppName(appName);
		ke.setAppMajor1(major1);
		ke.setAppMinor1(minor1);
		ke.setAppMinor2(minor2);
		ke.setAppBranch(branch);
		ke.setKitId(String.valueOf(kitBead.getCode())); // #365 - support v7 kitEnc
		ke.setLotId1(lot1Bead.getCode()); // #365 - support v7 kitEnc
		ke.setLotId2(lot2Bead.getCode()); // #365 - support v7 kitEnc
		ke.setCreatedTs(ObjectConverter.convert(LocalDateTime.now(), String.class));
		ke.setExpirationDate(ObjectConverter.convert(LocalDate.of(expired_year,expired_month,expired_day), String.class));
		// #365 - support v7 kitEnc
		ERecognitionVersion version = (kitBead.isV7() || lot1Bead.isV7() || lot2Bead.isV7()) ? ERecognitionVersion.V7
				: ERecognitionVersion.V6;
		ke.setVersion(version);

		// #524 - [CR20190417]  包含多組target 及 bead 組成欄位
		int targetSectionMark = parseInt32(data, TARGET_SECTION_OFFSET);
		
		if (TARGET_SECTION_MARK==targetSectionMark) {
			logger.info("target section found");
			
			int targetCount =  parseInt32(data, TARGET_COUNT_OFFSET);
			logger.info("target count:{}", targetCount);
			
			int offset = TARGET_COUNT_OFFSET + 4;
			
			List<List<String>> targets = new ArrayList();
			
			for (int i=0; i<targetCount; i++) {
				targets.add(new ArrayList<>());
				offset += parseTarget(data, offset, targets.get(i), i);
				logger.debug("target:{}, content:{}", i, targets.get(i));
			}			
			String result  = JsonUtil.toJsonString(targets);			
			ke.setLotIdV2(result);
		}
				
		return ke;

	}    
	
    private static int parseInt32(byte[] data, int from) {
    	 return ByteBuffer.wrap(data, from, 4).order(ByteOrder.LITTLE_ENDIAN).getInt();
    }
    
    private static String parseString(byte[] data, int from, int length) {
    	byte[] new_data = Arrays.copyOfRange(data, from, from + length);    
   		try {
   			//#561 - KitEnc匯入後，名稱有亂碼， 應檢查結尾符號，避免亂碼
   			for (int i=0; i<new_data.length; i+=2) {
   				if (0==new_data[i] && 0==new_data[i+1]) {
   					new_data = Arrays.copyOfRange(new_data, 0, i);
   					break;
   				}
   			}
			String result = new String(new_data, "utf-16le");
			return result.trim();
		} catch (UnsupportedEncodingException e) {
			return "";
		}
	}
    
    private static int parseTarget(byte[] data, int offset, List<String> result, int targetIdx) {
    	
    	int count = parseInt32(data, offset);
    	logger.info("target:{}, combination size:{}", targetIdx, count);
    	offset += 4;
    	for (int i=0; i<count; i++) {
    		result.add(String.valueOf(parseInt32(data, offset)));
    		offset += 4;
    	}
    	return (count+1)*4 ;    	    	
    }
    
}
