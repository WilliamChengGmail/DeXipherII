package tirc.ma.dexipher2.tools;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.opencv.core.MatOfInt;
import org.opencv.imgcodecs.Imgcodecs;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

public class ImageUtil {
	
    public static Image getImage(String path) {
		Image img = null;
    	try {
    		Mat mat = Imgcodecs.imread(path, Imgcodecs.CV_LOAD_IMAGE_UNCHANGED);
    		
    		// Create an empty image in matching format
    		//BufferedImage buffer = new BufferedImage((int)pattern.getWidth(), (int)pattern.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
    		//使用圖片的寬高設定，確保一致性
    		BufferedImage buffer = new BufferedImage((int)mat.width(), (int)mat.height(), BufferedImage.TYPE_BYTE_GRAY);
    		
    		//logger.info("mat width:{}, height:{}, {}, {}", mat.width(), mat.height(), mat.rows(), mat.cols());
    		//logger.info("pattern: {}, {}", pattern.getWidth(), pattern.getHeight());

    		// Get the BufferedImage's backing array and copy the pixels directly into it
    		byte[] data = ((DataBufferByte) buffer.getRaster().getDataBuffer()).getData();
    		mat.get(0, 0, data);
    		
    		img = SwingFXUtils.toFXImage(buffer, null);
    		
    	} catch (Exception e) {

    		e.printStackTrace();
    	}

    	return img;
	}
    
    public static Image getImageFromTiff(String path) {
		Image img = null;
		
    	try {
    		Mat mat = Imgcodecs.imread(path, Imgcodecs.CV_LOAD_IMAGE_UNCHANGED);
    		
    		mat.convertTo(mat, CvType.CV_16UC1, (double)1/16);
    		mat.convertTo(mat,  CvType.CV_8UC1);  
    		
    		// Create an empty image in matching format
    		//BufferedImage buffer = new BufferedImage((int)pattern.getWidth(), (int)pattern.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
    		//使用圖片的寬高設定，確保一致性
    		BufferedImage buffer = new BufferedImage((int)mat.width(), (int)mat.height(), BufferedImage.TYPE_BYTE_GRAY);
    		
    		//logger.info("mat width:{}, height:{}, {}, {}", mat.width(), mat.height(), mat.rows(), mat.cols());
    		//logger.info("pattern: {}, {}", pattern.getWidth(), pattern.getHeight());

    		// Get the BufferedImage's backing array and copy the pixels directly into it
    		byte[] data = ((DataBufferByte) buffer.getRaster().getDataBuffer()).getData();
    		mat.get(0, 0, data);
    		
    		img = SwingFXUtils.toFXImage(buffer, null);
    		
    	} catch (Exception e) {

    		e.printStackTrace();
    	}

    	return img;
	}
}
