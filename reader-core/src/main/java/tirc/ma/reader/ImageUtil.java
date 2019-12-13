package tirc.ma.reader;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.nio.file.Files;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfInt;
import org.opencv.imgcodecs.Imgcodecs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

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
	
	public static Image read12bitRaw(String path, int w, int h) {
		Image img = null;
		try {
			File file = new File(path);
			byte[] raw_data = Files.readAllBytes(file.toPath());
			Mat mat = new Mat(w, h, CvType.CV_16UC1);
			mat.put(0, 0, raw_data);
			mat.convertTo(mat, CvType.CV_16UC1, (double)1/16);
    		mat.convertTo(mat,  CvType.CV_8UC1);   
    		
    		//mat to fx image
    		img = convertMatToFXImage_Gary(mat);
		} catch (Exception e) {
			logger.error("read raw error, " + e.getMessage(), e);
		}
		return img;
	}
	
	public static Image convertMatToFXImage_Gary(Mat mat) {
		BufferedImage buffered_image = new BufferedImage((int)mat.width(), (int)mat.height(), BufferedImage.TYPE_BYTE_GRAY);
		byte[] buffered_image_data = ((DataBufferByte) buffered_image.getRaster().getDataBuffer()).getData();
		mat.get(0, 0, buffered_image_data);
		Image img = SwingFXUtils.toFXImage(buffered_image, null);
		return img;
	}
}
