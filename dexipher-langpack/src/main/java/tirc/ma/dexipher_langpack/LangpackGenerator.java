package tirc.ma.dexipher_langpack;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class LangpackGenerator {

	static List<String> langList = new ArrayList<>();
	static List<Properties> langProperties = new ArrayList<>();
	
	static String output_folder = "";
	static List<String> langOptions = new ArrayList<>();
	static String  SW_VER="v0.1";
	
	public static void main(String[] args) throws Exception {
		
		
		if (args.length<2) {
			System.out.println("LangpackGenerator " + SW_VER);
			System.out.println("Syntax: LangpackGenerator [input file] [output folder] <lang1 lang2 ...langN>");
    		System.out.println("<lang1 lang2 ...langN> is optional");
    		return;
		}
		
		String input_file = args[0];
		output_folder = args[1];	
		
		for (int i=2; i<args.length; i++) {
			langOptions.add(args[i]);
		}
		
		InputStream is = new FileInputStream(input_file);
		
		XSSFWorkbook excelFile = new XSSFWorkbook(is);  		
		XSSFSheet sheet = excelFile.getSheetAt(0);		
						
		for (int row_idx=0; row_idx<=sheet.getLastRowNum(); row_idx++) {
			XSSFRow row = sheet.getRow(row_idx);			
			if(null==row) continue;			
			//System.out.println("row:"+row_idx);						
			String key = "";			
			for (int col_idx=0; col_idx<row.getLastCellNum(); col_idx++) {
				if (0==row_idx) {
					if (0==col_idx) continue;
					XSSFCell cell = row.getCell(col_idx);
					if (null==cell) throw new Exception(String.format("no language assigned in (0,%d)", col_idx));
					createLangProperties(cell.getStringCellValue());
				} else {
					//System.out.println("col:"+col_idx);
					XSSFCell cell = row.getCell(col_idx);
					if (0==col_idx) {
						if (null==cell) break;
						key = cell.getStringCellValue();
					} else {
						if (null==cell) continue;
						String value = cell.getStringCellValue();
						//System.out.println(value);
						addLangItem(col_idx-1, key, value);
					}
				}
			}
		}
		
		is.close();
		
		for (int i=0; i<langList.size(); i++) {
			String lang = langList.get(i);
			if (langOptions.isEmpty() || langOptions.contains(lang)) {
				Properties langpack = langProperties.get(i);
				File f = new File(output_folder, String.format("lang_%s.properties", lang));				
				System.out.println(String.format("LanguagePack: %s, (%d items)", lang, langpack.size()));
				FileOutputStream fos = new FileOutputStream(f);
				langpack.store(fos, String.format("Language Pack (%s)",lang));
			}
		}
		
	}
	
	public static void createLangProperties(String lang) {
		//System.out.println("Create Language Properties: " + lang);
		langList.add(lang);
		langProperties.add(new Properties());
	}
	
	public static void addLangItem(int idx, String key, String value) {
		//System.out.println(String.format("Add Language Item: %d, %s, %s", idx, key, value));
		langProperties.get(idx).setProperty(key, value);		
	}
	
}
