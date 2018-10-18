package tirc.ma.reader;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
/**
 * 
 *	此物件用於讀取frame pattern的設定檔
 *
 */
@Component
public class FramePatternFactory {
	
	private float width;
	private float height;
	private float um_per_pixel;
	
	private List<FramePattern> patternList;
	
	public FramePatternFactory() {
	}
	/**
	 * 取得現有的frame pattern的列表
	 * @return
	 */
	public List<FramePattern> getPatternList() {
		return patternList;
	}

	public void setPatternList(List<FramePattern> patternList) {
		this.patternList = patternList;
	}
	/**
	 * 讀取frame pattern設定檔
	 * @param path
	 */
	public void loadConfig(String path) {
		
		ObjectMapper mapper = new ObjectMapper();
		try {
			// Convert JSON string from file to Object
			FramePatternFactory factory = mapper.readValue(new File(path), FramePatternFactory.class);
			this.patternList = factory.getPatternList();
		} catch (JsonGenerationException e) {
			e.printStackTrace();
		} catch (JsonMappingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}		

	}
	/**
	 * 讀取frame pattern設定檔
	 * @param is
	 */
	public void loadConfig(InputStream is) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			// Convert JSON string from file to Object
			FramePatternFactory factory = mapper.readValue(is, FramePatternFactory.class);
			this.patternList = factory.getPatternList();
		} catch (JsonGenerationException e) {
			e.printStackTrace();
		} catch (JsonMappingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}		
		
	}
	/**
	 * 讀取frame pattern設定檔
	 * @param url
	 */
	public void loadConfig(URL url) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			// Convert JSON string from file to Object
			FramePatternFactory factory = mapper.readValue(url, FramePatternFactory.class);
			this.patternList = factory.getPatternList();
		} catch (JsonGenerationException e) {
			e.printStackTrace();
		} catch (JsonMappingException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}		
		
	}	
	/**
	 * 設定frame資訊
	 * @param width 
	 * @param height
	 * @param um_per_pixel
	 */
	public void setFrameInfo(float width, float height, float um_per_pixel) {
		this.width = width;
		this.height = height;
		this.um_per_pixel = um_per_pixel;
	}
	
	/**
	 * 取得frame pattern的複製物件
	 * @param name 識別名稱
	 * @return
	 */
	public FramePattern get(String name) {
		for (int i=0; i<patternList.size(); i++) {
			FramePattern pattern = patternList.get(i);
			//System.out.println(pattern);
			if (0==pattern.getName().compareTo(name)) {
				try {
					FramePattern cloneObj = (FramePattern)pattern.clone();
					
					// update attributes, if not setting
					if (0==cloneObj.getWidth()) cloneObj.setWidth(this.width);
					if (0==cloneObj.getHeight()) cloneObj.setHeight(this.height);
					if (0==cloneObj.getUm_per_pixel()) cloneObj.setUm_per_pixel(this.um_per_pixel);
					
					return cloneObj;
				} catch (CloneNotSupportedException e) {
					e.printStackTrace();
				}
			}
		}
		return null;
	}
	/**
	 * 取得所有的識別名稱
	 * 
	 * @return
	 */
	public List<String> getNames() {
		List<String> names = new ArrayList<>();
		for (int i=0; i<patternList.size(); i++) {
			names.add(patternList.get(i).getName());
		}
		return names;
	}
	
	@Override
	public String toString() {
		
		StringBuilder sb = new StringBuilder();
		patternList.forEach(sb::append);
		
		return sb.toString();
	}
/*
	public static void main(String[] argv) {
		WellPicturePatternFactory factory = WellPicturePatternFactory.CreateInstance("well_picture_pattern.json");
		WellPicturePattern pattern = factory.get("take5");
		pattern.setCx(10000);
		pattern.setCy(10000);
		pattern.calculate();
		System.out.println(pattern.toString());
	}
*/
}
