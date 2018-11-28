package tirc.ma.dexipher2.tools;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class ExcelProduce {
	
	private static final Logger logger = LoggerFactory.getLogger(ExcelProduce.class);
	
	public ExcelProduce() {
		
	}
	
	// fix #319,#320 - 存取jar中excel template path error
	//private XSSFWorkbook openFile(String path) {
	private XSSFWorkbook openFile(InputStream is) {
		XSSFWorkbook wb = null;
		try {
			wb = new XSSFWorkbook(is);  
			is.close();
		} catch (IOException e) {
			logger.error("failed to open file", e);
		}  
		return wb;
	}

	//
	public void writeFile(String path, Workbook wb) {
		FileOutputStream fileOut;		
		try {
			
			fileOut = new FileOutputStream(path);
		    wb.write(fileOut); 
		    fileOut.close();
		    
		    if (wb instanceof SXSSFWorkbook) {
		    	((SXSSFWorkbook)wb).dispose();
		    }
		    
		} catch (Exception e) {
			logger.error("failed to write file", e);
		} 
	}
	
	public XSSFWorkbook load(InputStream  is) {
		
		XSSFWorkbook wb = openFile(is);
		
		wb.setActiveSheet(0);
		
		for(int idx=0;idx<wb.getNumberOfSheets();idx++) {
			XSSFSheet sheet = wb.getSheetAt(idx);
			sheet.setActiveCell("A1");
		}
		
		return wb;
	}

	public void setCellValueasStyle(Row row, int col_idx, String value,CellStyle ct) {
		Cell cell = row.createCell(col_idx);
		cell.setCellValue(value);
		cell.setCellStyle(ct);
	}
	
	public void setCellValueasStyle(Row row, int col_idx, int value,CellStyle ct) {
		Cell cell = row.createCell(col_idx);
		cell.setCellValue(value);
		cell.setCellStyle(ct);
	}
	
	public void setCellValueasStyle(Row row, int col_idx, float value,CellStyle ct) {
		Cell cell = row.createCell(col_idx);
		cell.setCellValue(value);
		cell.setCellStyle(ct);
	}
	
	public void setCellValueasStyle(Row row, int col_idx, double value,CellStyle ct) {
		Cell cell = row.createCell(col_idx);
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
	
    /**
     * @param srcSheet the sheet to copy.
     * @param destSheet the sheet to create.
     * @param srcRow the row to copy.
     * @param destRow the row to create.
     * @param styleMap -
     */
	public static void copyRow(XSSFSheet srcSheet, XSSFSheet destSheet, int srcRowIdx, int destRowIdx, 
			Map<Integer, XSSFCellStyle> styleMap) {

		destSheet.createRow(destRowIdx);

		XSSFRow srcRow = srcSheet.getRow(srcRowIdx);
		XSSFRow destRow = destSheet.getRow(destRowIdx);
		
		Set<CellRangeAddressWrapper> mergedRegions = new TreeSet<CellRangeAddressWrapper>();
		destRow.setHeight(srcRow.getHeight());

		
		for (int j = srcRow.getFirstCellNum(); j <= srcRow.getLastCellNum(); j++) {
			if (j < 0) {
			} else {
				XSSFCell oldCell = srcRow.getCell(j); 
				XSSFCell newCell = destRow.getCell(j); 
				if (oldCell != null) {
					if (newCell == null) {
						newCell = destRow.createCell(j);
					}
					
					copyCell(oldCell, newCell, styleMap);

					CellRangeAddress mergedRegion = getMergedRegion(srcSheet, srcRow.getRowNum(),
							(short) oldCell.getColumnIndex());

					if (mergedRegion != null) {

						CellRangeAddress newMergedRegion = new CellRangeAddress(mergedRegion.getFirstRow(),
								mergedRegion.getLastRow(), mergedRegion.getFirstColumn(), mergedRegion.getLastColumn());

						CellRangeAddressWrapper wrapper = new CellRangeAddressWrapper(newMergedRegion);
						if (isNewMergedRegion(wrapper, mergedRegions)) {
							mergedRegions.add(wrapper);
							destSheet.addMergedRegion(wrapper.range);
						}
					}
				}
			}
		}
	}

    /**
     * @param oldCell
     * @param newCell
     * @param styleMap
     */
    public static void copyCell(XSSFCell oldCell, XSSFCell newCell, Map<Integer, XSSFCellStyle> styleMap) {
        if (styleMap != null) {
            if (oldCell.getSheet().getWorkbook() == newCell.getSheet().getWorkbook()) {
                newCell.setCellStyle(oldCell.getCellStyle());
            } else {
                int stHashCode = oldCell.getCellStyle().hashCode();
                XSSFCellStyle newCellStyle = styleMap.get(stHashCode);
                if (newCellStyle == null) {
                    newCellStyle = newCell.getSheet().getWorkbook().createCellStyle();
                    newCellStyle.cloneStyleFrom(oldCell.getCellStyle());
                    styleMap.put(stHashCode, newCellStyle);
                }
                newCell.setCellStyle(newCellStyle);
            }
        }
        switch (oldCell.getCellType()) {
            case XSSFCell.CELL_TYPE_STRING:
                newCell.setCellValue(oldCell.getStringCellValue());
                break;
            case XSSFCell.CELL_TYPE_NUMERIC:
                newCell.setCellValue(oldCell.getNumericCellValue());
                break;
            case XSSFCell.CELL_TYPE_BLANK:
                newCell.setCellType(XSSFCell.CELL_TYPE_BLANK);
                break;
            case XSSFCell.CELL_TYPE_BOOLEAN:
                newCell.setCellValue(oldCell.getBooleanCellValue());
                break;
            case XSSFCell.CELL_TYPE_ERROR:
                newCell.setCellErrorValue(oldCell.getErrorCellValue());
                break;
            case XSSFCell.CELL_TYPE_FORMULA:
                newCell.setCellFormula(oldCell.getCellFormula());
                break;
            default:
                break;
        }

    }
    
    /**
     *
     * @param sheet the sheet containing the data.
     * @param rowNum the num of the row to copy.
     * @param cellNum the num of the cell to copy.
     * @return the CellRangeAddress created.
     */
    public static CellRangeAddress getMergedRegion(XSSFSheet sheet, int rowNum, short cellNum) {
        for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
            CellRangeAddress merged = sheet.getMergedRegion(i);
            if (merged.isInRange(rowNum, cellNum)) {
                return merged;
            }
        }
        return null;
    }

    /**
     * Check that the merged region has been created in the destination sheet.
     *
     * @param newMergedRegion the merged region to copy or not in the
     * destination sheet.
     * @param mergedRegions the list containing all the merged region.
     * @return true if the merged region is already in the list or not.
     */
    private static boolean isNewMergedRegion(CellRangeAddressWrapper newMergedRegion, Set<CellRangeAddressWrapper> mergedRegions) {
        return !mergedRegions.contains(newMergedRegion);
    }

    public static class CellRangeAddressWrapper implements Comparable<CellRangeAddressWrapper> {

        public CellRangeAddress range;

        /**
         * @param theRange the CellRangeAddress object to wrap.
         */
        public CellRangeAddressWrapper(CellRangeAddress theRange) {
            this.range = theRange;
        }

        /**
         * @param o the object to compare.
         * @return -1 the current instance is prior to the object in parameter, 0:
         * equal, 1: after...
         */
        public int compareTo(CellRangeAddressWrapper o) {

            if (range.getFirstColumn() < o.range.getFirstColumn()
                    && range.getFirstRow() < o.range.getFirstRow()) {
                return -1;
            } else if (range.getFirstColumn() == o.range.getFirstColumn()
                    && range.getFirstRow() == o.range.getFirstRow()) {
                return 0;
            } else {
                return 1;
            }

        }

    }
}
