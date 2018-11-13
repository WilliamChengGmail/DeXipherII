package tirc.ma.dexipher2.tools;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import org.apache.poi.ss.usermodel.CellCopyPolicy;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ExcelProduce {
	
	private static final Logger logger = LoggerFactory.getLogger(ExcelProduce.class);
	private InputStream ExcelFileToRead;
	
	public ExcelProduce() {
		
	}
	
	// fix #319,#320 - 存取jar中excel template path error
	//private XSSFWorkbook openFile(String path) {
	private XSSFWorkbook openFile(InputStream is) {
		try {
			//ExcelFileToRead = new FileInputStream(path);
			ExcelFileToRead = is;
			return new XSSFWorkbook(ExcelFileToRead);  
		} catch (IOException e) {
			e.printStackTrace();
			return null;
		}  
	}
	
	private void closeInputStream() {
		try {
			ExcelFileToRead.close();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

	//
	public void writeFile(String path, XSSFWorkbook wb) {
		
		FileOutputStream fileOut;
		
		try {
			
			//
			fileOut = new FileOutputStream(path);
			
			// write this workbook to an Outputstream.  
		    wb.write(fileOut);  
		    fileOut.flush();  
		    fileOut.close();
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}  
	}
	
	//public XSSFWorkbook copyFile(String copy_path) {
	public XSSFWorkbook copyFile(InputStream  is) {
		//XSSFWorkbook copyFile = openFile(copy_path);
		XSSFWorkbook copyFile = openFile(is);
		XSSFWorkbook newFile = new XSSFWorkbook();
		
		System.out.println("Number of Sheet :" + copyFile.getNumberOfSheets());
		
		for(int idx=0;idx<copyFile.getNumberOfSheets();idx++) {
			XSSFSheet sheet = copyFile.getSheetAt(idx);
			XSSFSheet new_sheet = newFile.createSheet(sheet.getSheetName());
			
			System.out.println("Number of row :" + sheet.getLastRowNum());
			
			for(int row_idx=0;row_idx<=sheet.getLastRowNum();row_idx++) {
				XSSFRow row = sheet.getRow(row_idx);
				if(row!=null) {
					XSSFRow new_row = new_sheet.createRow(row_idx);
					
					System.out.println("Number of cell :" + row.getPhysicalNumberOfCells());
					
					//
					new_row.setHeight(row.getHeight());
					
					for(int col_idx=0;col_idx<row.getPhysicalNumberOfCells();col_idx++) {
						XSSFCell cell = row.getCell(col_idx);
						XSSFCell new_cell = new_row.createCell(col_idx);
						
						if(cell.getCellTypeEnum()==CellType.STRING) {
							System.out.println(col_idx + ": " + cell.getStringCellValue());
						}
						else if(cell.getCellTypeEnum()==CellType.NUMERIC) {
							System.out.println(col_idx + ": " + cell.getNumericCellValue());
						}
						
						//
						CellCopyPolicy policy = new CellCopyPolicy();
						policy.setCopyCellFormula(true);
						policy.setCopyCellStyle(false);
						policy.setCopyCellValue(true);
						policy.setCopyHyperlink(true);
						policy.setCopyMergedRegions(true);
						policy.setCopyRowHeight(true);
						policy.setMergeHyperlink(true);
						policy.setCondenseRows(true);
						
						// different workbook can't use the same style, need to new a one and clone.
						CellStyle ct = cell.getCellStyle();
						CellStyle newStyle = newFile.createCellStyle();
						newStyle.cloneStyleFrom(ct);
						
						// set column width
						int column_width = sheet.getColumnWidth(col_idx);
						new_sheet.setColumnWidth(col_idx, column_width);

						//
						new_cell.copyCellFrom(cell, policy);
						new_cell.setCellStyle(newStyle);
						
					}
				}
			}
		}
		
		//
		closeInputStream();
		
		return newFile;
	}
	
	public void setCellValueasStyle(XSSFRow row, int col_idx, String value,CellStyle ct) {
		XSSFCell cell = row.createCell(col_idx);
		cell.setCellValue(value);
		cell.setCellStyle(ct);
	}
	
	public void setCellValueasStyle(XSSFRow row, int col_idx, int value,CellStyle ct) {
		XSSFCell cell = row.createCell(col_idx);
		cell.setCellValue(value);
		cell.setCellStyle(ct);
	}
	
	public void setCellValueasStyle(XSSFRow row, int col_idx, float value,CellStyle ct) {
		XSSFCell cell = row.createCell(col_idx);
		cell.setCellValue(value);
		cell.setCellStyle(ct);
	}
	
	public void setCellValueasStyle(XSSFRow row, int col_idx, double value,CellStyle ct) {
		XSSFCell cell = row.createCell(col_idx);
		cell.setCellValue(value);
		cell.setCellStyle(ct);
	}

	//
	/*
	public void test_copyFile() {
		
		//
		//String copy_file = new String("C:\\Users\\alie_work\\Desktop\\Raw_Report_Sample.xlsx");
		URL url = getClass().getClassLoader().getResource("Raw_Report_Sample.xlsx");
		//URL url = getClass().getClassLoader().getResource("Summary_Report_Sample.xlsx");
		String new_file = new String("C:\\Users\\alie_work\\Desktop\\test.xlsx");

		//
		XSSFWorkbook new_item = copyFile(url.getFile());
		writeFile(new_file,new_item);
	}
	
	public static void main(String[] args) {
		System.out.println("Excel Create");
		
		ExcelProduce obj = new ExcelProduce();
		obj.test_copyFile();
		
		System.out.println("Complete");
	}
	*/
}
