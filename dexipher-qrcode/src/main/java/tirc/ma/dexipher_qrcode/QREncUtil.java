package tirc.ma.dexipher_qrcode;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;

public class QREncUtil {

	//private static final Logger logger = LoggerFactory.getLogger(QREncUtil.class);

	public static byte[] getBytes(List<Byte> data, int from, int len) {
		byte[] buf = new byte[len];
		copyBytes(data, from, buf, len);
		return buf;
	}
	
	public static byte[] getBytes(byte[] data, int from, int len) {
		byte[] buf = new byte[len];
		copyBytes(data, from, buf, len);
		return buf;
	}
	
	public static byte[] getBytes(List<Byte> data, int from) {
		int size = data.size()-from;
		byte[] buf = new byte[size];
		copyBytes(data, from, buf, size);
		return buf;
	}

	
	public static void copyBytes(byte[] src, int from, byte[] dest) {
		for (int i = from; i < src.length; i++) {
			dest[i] = src[i];
		}
	}

	public static void copyBytes(byte[] src, int from, List<Byte> dest) {
		for (int i = from; i < src.length; i++) {
			dest.add(src[i]);
		}
	}

	public static void copyBytes(List<Byte> src, int from, List<Byte> dest) {
		for (int i = from; i < src.size(); i++) {
			dest.add(src.get(i));
		}
	}

	public static void copyBytes(byte[] src, int from, byte[] dest, int len) {

		if (len > dest.length)
			len = dest.length;
		if (from + len > src.length)
			len = src.length - from;

		for (int i = 0; i < len; i++) {
			dest[i] = src[from + i];
		}

	}
	public static void copyBytes(List<Byte> src, int from, byte[] dest, int len) {

		if (len > dest.length)
			len = dest.length;
		if (from + len > src.size())
			len = src.size() - from;

		for (int i = 0; i < len; i++) {
			dest[i] = src.get(from + i);
		}

	}

	public static int getChecksum(byte[] data1, byte[] data2, int length) {
	   	int checksum = 0;
    	for (int pi=0; pi<data1.length; pi++) {
    		checksum+=data1[pi];
    	}
    	for (int pi=0; pi<data2.length; pi++) {
    		checksum+=data2[pi];
    	}

    	checksum %= getRange(length);
    	
    	return checksum;
		
	}
	
	public static int getChecksum(byte[] data, int length) {
	   	int checksum = 0;
    	for (int pi=0; pi<data.length; pi++) {
    		checksum+=data[pi];
    	}
    	checksum %= getRange(length);
    	
    	return checksum;
	}
	
	public static int getChecksum(List<Byte> data, int length) {
	   	int checksum = 0;
    	for (int pi=0; pi<data.size(); pi++) {
    		checksum+=data.get(pi);
    	}
    	checksum %= getRange(length);
    	
    	return checksum;
	}
	
	private static int getRange(int length) {
		return (int)Math.pow(10, length);
	}
	
	public static String dump(byte[] data) {
		StringBuilder sb = new StringBuilder(128);
		for (int i = 0; i < data.length; i++) {
			if (0 == i % 10)
				sb.append("\n");
			sb.append(String.format("%02X ", data[i]));
		}
		return sb.toString();

	}

	public static String dump(List<Byte> data) {
		StringBuilder sb = new StringBuilder(128);
		for (int i = 0; i < data.size(); i++) {
			if (0 == i % 10)
				sb.append("\n");
			sb.append(String.format("%02X ", data.get(i)));
		}
		return sb.toString();

	}
	
    public static byte[] loadFile(String path) throws IOException {
	  File f = new File(path);
	  byte[] fileContent = Files.readAllBytes(f.toPath());
	  return fileContent;
    }

}
