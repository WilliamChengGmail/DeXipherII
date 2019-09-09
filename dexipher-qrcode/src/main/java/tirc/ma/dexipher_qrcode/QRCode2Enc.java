package tirc.ma.dexipher_qrcode;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class QRCode2Enc implements IBarReaderListener {
	
	private static final Logger logger = LoggerFactory.getLogger(QRCode2Enc.class);	
	
	private String encName;
	private List<Byte>[] payloads; 
	private int dataChecksum = -1;

	private static Base64.Decoder decoder = Base64.getDecoder();
	
	
	public QRCode2Enc() {		
	}
	
	public void clear() {
		encName = null;
		payloads = null;
		dataChecksum = -1;
	}
	
	public String getEncName() {
		return encName;
	}
	
	public boolean isCompleted() {
		if (null==payloads) return false;
		for (int i=0; i<payloads.length; i++) {
			if (null==payloads[i]) return false;
		}
		return true;
	}
	public int getTotalCount() {
		if (null==payloads) return 0;
		return payloads.length;
	}
	public int getCompletedNum() {
		if (null==payloads) return 0;
		int num = 0;
		for (int i=0; i<payloads.length; i++) {
			if (null!=payloads[i]) num++;
		}
		return num;		
	}
	
	public List<Byte>[] getPayloads() {
		return payloads;
	}
	
	
	
	private boolean checkBlockChecksum(byte[] blockChecksumBytes, byte[] headerBytes, byte[] playloadBytes) throws Exception {

		String szBlockChecksum = new String(blockChecksumBytes, "US-ASCII");
		szBlockChecksum = szBlockChecksum.trim();
		logger.debug("block checksum: {}", szBlockChecksum);			
		int expectedBlockChecksum =  Integer.parseInt(szBlockChecksum);
				
		int blockChecksum = QREncUtil.getChecksum(headerBytes, playloadBytes, QREncConst.BLOCK_CHECKSUM_FIELD_SIZE);
		logger.debug("expected block checksum: {}, actual checksum:{}", expectedBlockChecksum, blockChecksum );
		
		if (expectedBlockChecksum!=blockChecksum) {
			return false;
		}
		
		return true;				
	}
	
	private boolean checkDataChecksum(byte[] dataChecksumBytes) throws Exception {
		String szDataChecksum = new String(dataChecksumBytes, "US-ASCII");
		szDataChecksum = szDataChecksum.trim();
		logger.debug("data checksum: {}", szDataChecksum);			
		int expectedDataChecksum =  Integer.parseInt(szDataChecksum);
		
		if (this.dataChecksum<0) {
			this.dataChecksum = expectedDataChecksum;
		}
		
		logger.debug("expected data checksum: {}, last checksum:{}", expectedDataChecksum, this.dataChecksum );
		
		if (expectedDataChecksum != this.dataChecksum) {
			return false;
		} else {		
			return true;
		}
	}
	
	private boolean verifyDataChecksum() {
		List<Byte> allData = new ArrayList<>();
		
		for (int i=0; i<payloads.length; i++) {
			allData.addAll(payloads[i]);
		}
		
		int checksum = QREncUtil.getChecksum(allData,  QREncConst.DATA_CHECKSUM_FIELD_SIZE);
		
		logger.debug("expected data checksum: {}, actual checksum:{}", this.dataChecksum, checksum );

		if (this.dataChecksum != checksum) {
			return false;
		} else {
			return true;
		}
		
	}
	
	private int parse(ParseParam param) {
		try {
			
			List<Byte> data = param.data;
			
			byte[] dataChecksumBytes =  QREncUtil.getBytes(data, QREncConst.CHECKSUM_SECTION_OFFSET+QREncConst.DATA_CHECKSUM_FIELD_OFFSET, QREncConst.DATA_CHECKSUM_FIELD_SIZE);			
			byte[] blockChecksumBytes = QREncUtil.getBytes(data, QREncConst.CHECKSUM_SECTION_OFFSET+QREncConst.BLOCK_CHECKSUM_FIELD_OFFSET, QREncConst.BLOCK_CHECKSUM_FIELD_SIZE);
			
			byte[] headerBytes   = QREncUtil.getBytes(data, QREncConst.HEADER_SECTION_OFFSET, QREncConst.HEADER_SECTION_SIZE);		
			byte[] playloadBytes = QREncUtil.getBytes(data, QREncConst.PAYLOAD_SECTION_OFFSET);		
			
			// block checksum 
			if (false == checkBlockChecksum(blockChecksumBytes, headerBytes, playloadBytes)) {
				return QREncConst.ERROR_CODE_CHECKSUM;
			}
			
			// data checksum
			if (false == checkDataChecksum(dataChecksumBytes)) {
				this.clear();  
				return QREncConst.ERROR_CODE_CHECKSUM;				
			}						
			
			byte[] nameBytes      = QREncUtil.getBytes(headerBytes, QREncConst.NAME_FIELD_OFFSET, QREncConst.NAME_FIELD_SIZE);
			byte[] totalNumBytes  = QREncUtil.getBytes(headerBytes, QREncConst.TOTAL_COUNT_FIELD_OFFSET , QREncConst.TOTAL_COUNT_FIELD_SIZE);		
			byte[] indexBytes     = QREncUtil.getBytes(headerBytes, QREncConst.INDEX_FIELD_OFFSET, QREncConst.INDEX_FIELD_SIZE);
		
			String szName = new String(nameBytes, "US-ASCII");
			String szTotalNum = new String(totalNumBytes, "US-ASCII");
			String szIndex = new String(indexBytes, "US-ASCII");			
			
			szName = szName.trim();
			szTotalNum = szTotalNum.trim();
			szIndex = szIndex.trim();
			
			logger.debug("name: {}", szName);
			logger.debug("total_num: {}:",szTotalNum);
			logger.debug("index: {}:", szIndex);			

			//total num
			int total_num = Integer.parseInt(szTotalNum);

			//empty or name not equal
			if (encName==null || !encName.equals(szName)) {  
				logger.debug("name is null or not equal, init data buffers");
				encName = szName;				
				payloads = new List[total_num];				
			}
			
			// total_count not equal
			if (payloads.length != total_num) {
				logger.debug("total size not equal, re-init data buffers");
				payloads = new List[total_num];
			}
						
			//index
			int idx = Integer.parseInt(szIndex);
			if (idx <0 || idx >= payloads.length) return QREncConst.ERROR_CODE_INDEX_OUT_OF_RANGE;
			
			//payload
			List<Byte> payload = new ArrayList<>();
			QREncUtil.copyBytes(playloadBytes,0, payload);
			logger.debug("data size: {}", payload.size());			
			payloads[idx] = payload;	
			
			param.payloadIdx = idx;
			
			if (this.isCompleted()) {
				if (false==verifyDataChecksum()) {
					this.clear();  
					return QREncConst.ERROR_CODE_CHECKSUM;	
				}
			}
			
		} catch (Exception ex) {
			logger.error("failed to parse data", ex);
			return QREncConst.ERROR_CODE_DATA_FORMAT;			
		}
		
		return 0;
	}
	
	public byte[] decodePayload() {
		
		if (!this.isCompleted()) return null;

		List<Byte> allData = new ArrayList<>();
		for (int i=0; i<payloads.length; i++) {
			allData.addAll(payloads[i]);
		}
		byte[] bytes = new byte[allData.size()];
		for (int i=0; i<bytes.length; i++) {
			bytes[i] = allData.get(i);
		}
		byte[] decodeBytes= decoder.decode(bytes);
		
		return decodeBytes;
	}
	
	
	@Override
	public void onReceived(List<Byte> data) {	
		
		ParseParam param = new ParseParam();
		param.data = data;
		param.payloadIdx = -1;
		
		int ret = parse(param);		
		logger.debug("parse status: {}", ret);
		
		this.dataParsed(ret, data, param.payloadIdx);
	}

	public abstract void dataParsed(int parseResult, List<Byte> data, int payloadIdx);
	
	
	class ParseParam {
		public List<Byte> data; 
		public int payloadIdx = -1;
	}
	
}
