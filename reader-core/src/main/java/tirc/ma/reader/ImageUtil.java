package tirc.ma.reader;

import java.io.File;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfInt;
import org.opencv.imgcodecs.Imgcodecs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 影像轉換工具
 */
public class ImageUtil {
	
	private static Logger logger = LoggerFactory.getLogger(ImageUtil.class) ;
	
	/**
	 * 12bit tiff 轉 8bit jpg
	 * @param path tiff檔案路徑
	 * @param delRawImage  是否刪除原始tiff
	 * @param quality jpg壓縮品質
	 * @return
	 */
	public static String tiff2Jpg(String path, boolean delRawImage, int quality) {
		
    	try {    		
    		Mat mat = Imgcodecs.imread(path, Imgcodecs.CV_LOAD_IMAGE_UNCHANGED);
    		mat.convertTo(mat, CvType.CV_16UC1, (double)1/16);
    		mat.convertTo(mat,  CvType.CV_8UC1);    		
    		String newPath = path.substring(0, path.lastIndexOf('.'))+".jpg";

    		if (quality>=0 && quality<=100) {
    			MatOfInt rate = new MatOfInt(Imgcodecs.IMWRITE_JPEG_QUALITY, quality);
    			Imgcodecs.imwrite(newPath, mat, rate);
    		} else {
    			Imgcodecs.imwrite(newPath, mat);
    		}
    		
    		if (delRawImage) {
    			File f = new File(path);
    			f.delete();
    		}
    		
        	return newPath;    		    		
    	} catch (Exception e) {
    		logger.error("tiff2jpg error, "+e.getMessage(), e);
    	}
		return null;
	}
}
