package tirc.ma.dexipher2;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import org.slf4j.Logger;

import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import tirc.ma.dexipher2.ErrorDef.ErrorType;
import tirc.ma.dexipher2.tools.DialogUtil;

public class DeXipherUtil {
		
	public static String STATUS_BAR_LOGO_IMAGE_PATH = "images/statusbar/logo.png";
	
	public static Image getImage(String path) {
		Image image = new Image(DeXipherUtil.class.getClassLoader().getResource(path).toString());
		return image;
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
	public static Optional<ButtonType> logAndShowErrorDialog(Logger logger, String info, Throwable ex, ButtonType[] buttons) {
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
			return DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), ex, buttons);
		} else {
			logger.error(szmsg, ex);
			return DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), null, buttons);
		}
	}	
	
	//#391: 不合法的檔案字元，導致client端圖片路經錯誤
	public static String normalizeFilename(String filename) {
		return filename.replaceAll("[\\\\/:*?\"<>|]", "_");
	}
	
	//#528 - Go to Calibrate頁面左邊資訊欄，"Kit Name"項目去掉，"Lot ID"項目改為"SN","CAL-00172”, 顯示"00172"
	public static String getCalibEncSn(String lotNumber) {
		final String prefix = "CAL-";
		
		if (null==lotNumber || lotNumber.isEmpty()) return "";
		
		if (!lotNumber.startsWith(prefix)) return lotNumber;
		
		String sn = lotNumber.substring(prefix.length());
		
		int pos = sn.lastIndexOf("-");
		
		if (pos >= 0) {
			sn = sn.substring(0, pos);
		}
		
		return sn;
	}

}
