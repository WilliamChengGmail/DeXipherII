package tirc.ma.dexipher2;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.TimeZone;

import org.slf4j.Logger;

import javafx.scene.image.Image;
import tirc.ma.dexipher2.ErrorDef.ErrorType;
import tirc.ma.dexipher2.tools.DialogUtil;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.ELogType;

public class DeXipherUtil {
	
	public static String STATUS_BAR_LOGO_IMAGE_PATH = "images/statusbar/logo.png";
	
	public static Image getImage(String path) {
		Image image = new Image(DeXipherUtil.class.getClassLoader().getResource(path).toString());
		return image;
	}
	
	public static String Date2String(String format, long time) {
		String szTime = new SimpleDateFormat(format).format(new Date(time));
		return szTime;
	}

	public static String Date2String(long time) {
		String szTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(time));
		return szTime;
	}
	
	public static long StringDate2Long(String szDate) {
		long milliseconds = 0;
		SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
		    Date d = f.parse(szDate);
		    milliseconds = d.getTime();
		} catch (ParseException e) {
		    e.printStackTrace();
		}
		return milliseconds;
	}

	public static LocalDateTime long2LocalDateTime(long ms) {
		return  LocalDateTime.ofInstant(Instant.ofEpochMilli(ms), TimeZone.getDefault().toZoneId()); 
	}
	
	public static File getRootFolder(String path) {
		Path p = Paths.get(path);
		File f = new File(p.getRoot().toString());
		return f;				
	}
	
	public static boolean isStorageCapacityWarning(File root, int warningValue) {
		long size_gb = root.getFreeSpace() / 1024 / 1024 / 1024;
		
		System.out.println("free space:"+ size_gb);
		
		if (size_gb < warningValue) return true;
		
		return false;
	}
	
	public static void logAndShowErrorDialog(Logger logger, String info, Throwable ex) {
		logAndShowErrorDialog(logger, info, ex, true);
	}
	public static void logAndShowErrorDialog(Logger logger, String info, Throwable ex, boolean wait) {
		ErrorMessage msg = ErrorDefTable.getMessage(ex);
		
		String szmsg = "";
		if (null!=info && !info.isEmpty()) {
			szmsg = String.format("%s,%s", info, msg.getDefaultMessage());
		} else {
			szmsg = msg.getDefaultMessage();
		}
		
		String title = I18N.get("dialog.title.error");
		if (ErrorType.Unknown==msg.getDef().getType()) {			
			logger.error(szmsg, ex);
			DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), ex, wait);
		} else {
			logger.error(szmsg, ex);
			DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), null, wait);
		}
	}
	//#391: 不合法的檔案字元，導致client端圖片路經錯誤
	public static String normalizeFilename(String filename) {
		return filename.replaceAll("[\\\\/:*?\"<>|]", "_");
	}
}
