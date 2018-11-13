package tirc.ma.dexipher2.tools;

import java.io.File;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class KitAppFinder {
	
	private static final Logger logger = LoggerFactory.getLogger(KitAppFinder.class);
	
    public static File findInstalledAppPath(String folder, String appName, int major1, int major2) {
    	try {
    		File appFolder = new File(folder, appName);
    		logger.debug("find app folder:{}, existed:{}", appFolder.getCanonicalPath(), appFolder.exists());
    		
    		if (!appFolder.exists() || !appFolder.isDirectory()) return null; 
    		
    		File[] majorMatchedFolders = appFolder.listFiles((dir, name)->{
    			String ver[] = name.split("\\.");
    			if (4!=ver.length) return false;    			
    			try {    			
    				int testMajor1 = Integer.valueOf(ver[0]);
    				int testMajor2 = Integer.valueOf(ver[1]); 
    				logger.debug("test major:{}.{}", testMajor1, testMajor2);
    				if ((testMajor1==major1) && (testMajor2==major2)) return true;
    			} catch (Exception ex) {}    			
    			return false;
    		});
    		
    		logger.debug("found folder count: {}", majorMatchedFolders.length);
    		
    		File latestVerFolder = null;
    		for (File verFolder: majorMatchedFolders) {    			
    			if (null==latestVerFolder) {
    				latestVerFolder = verFolder;
    			} else {
    				String latestVerName = latestVerFolder.getName();
        			String verName = verFolder.getName();
        			int result = compareMinorVersion(latestVerName, verName);
        			logger.debug("app ver compare:[{}],[{}],{}", latestVerName, verName, result);
        			if (result<0) latestVerFolder = verFolder;
    			}    			
    		}
    		
    		if (null!=latestVerFolder) {
    			logger.debug("found the latest app name:{} ver:{}", appName, latestVerFolder.getName());
    			return latestVerFolder;
    		}
    		    		
    	} catch (Exception ex) {
    		logger.error("failed to findInstalledAppPath", ex);
    	}
    	return null;
    }
    
    private static int compareMinorVersion(String verName1, String verName2) {
		String ver1[] = verName1.split("\\.");
		String ver2[] = verName2.split("\\.");
		try {    				
			int ver1_minor1 = Integer.valueOf(ver1[2]);
			int ver1_minor2 = Integer.valueOf(ver1[3]);
			
			int ver2_minor1 = Integer.valueOf(ver2[2]);
			int ver2_minor2 = Integer.valueOf(ver2[3]);

			if (ver1_minor1 >  ver2_minor1)  return 1;			
			if (ver1_minor1 >  ver2_minor1 && ver1_minor2 >  ver2_minor2) return 1;
			if (ver1_minor1 == ver2_minor1 && ver1_minor2 == ver2_minor2) return 0;

		} catch (Exception ex) {
			logger.error("compareMinorVersion error", ex);
		}
		
		return -1;
    	
    }

    public static void main(String[] args) {
    	//File f = findInstalledAppPath("D:\\My_Temp", "FoodTest", 1, 3);
    	//logger.debug("found:{}", f);
    	
    	String appName = "HCV_App";
    	
    	int pos = appName.toLowerCase().lastIndexOf("_app");
    	
    	System.out.println(appName.substring(0, pos));
    }

}
