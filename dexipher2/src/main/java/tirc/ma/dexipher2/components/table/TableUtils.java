package tirc.ma.dexipher2.components.table;

import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.StringTokenizer;
import java.util.Timer;
import java.util.TimerTask;

import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.event.EventHandler;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import tirc.ma.dexipher_config.DeXipherSettings;

public class TableUtils {

	private static NumberFormat numberFormatter = NumberFormat.getNumberInstance();

	
	/**
	 * Install the keyboard handler:
	 *   + CTRL + C = copy to clipboard
	 *   + CTRL + V = paste to clipboard
	 * @param table
	 */
	public static void installKeyEventHandler(TableView<?> table) {

		// install copy/paste keyboard handler
		table.setOnKeyPressed(new TableKeyEventHandler());

	}

	/**
	 * Copy/Paste keyboard event handler.
	 * The handler uses the keyEvent's source for the clipboard data. The source must be of type TableView.
	 */
	public static class TableKeyEventHandler implements EventHandler<KeyEvent> {

		KeyCodeCombination copyKeyCodeCompination = new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_ANY);
		KeyCodeCombination pasteKeyCodeCompination = new KeyCodeCombination(KeyCode.V, KeyCombination.CONTROL_ANY);

		public void handle(final KeyEvent keyEvent) {

			if (copyKeyCodeCompination.match(keyEvent)) {

				if( keyEvent.getSource() instanceof TableView) {
				
					// copy to clipboard
					copySelectionToClipboard( (TableView<?>) keyEvent.getSource());
	
					// event is handled, consume it
					keyEvent.consume();
					
				}

			} 
			else if (pasteKeyCodeCompination.match(keyEvent)) {

				if( keyEvent.getSource() instanceof TableView) {
				
					// copy to clipboard
					pasteFromClipboard( (TableView<?>) keyEvent.getSource());
	
					// event is handled, consume it
					keyEvent.consume();
					
				}

			} else {
				
				if( keyEvent.getSource() instanceof TableView) {
					TableView<Object> table = (TableView<Object>) keyEvent.getSource(); 
					TablePosition<Object, ?> pos = table.getFocusModel().getFocusedCell();
		            if (pos != null && (keyEvent.getCode().isLetterKey()||keyEvent.getCode().isDigitKey())) {
		            	table.edit(pos.getRow(), (TableColumn<Object, ?>) pos.getTableColumn());
		            }
				}				
				
			}

		}

	}

	/**
	 * Get table selection and copy it to the clipboard.
	 * @param table
	 */
	public static void copySelectionToClipboard(TableView<?> table) {

		StringBuilder clipboardString = new StringBuilder();

		ObservableList<TablePosition> positionList = table.getSelectionModel().getSelectedCells();

		int prevRow = -1;

		for (TablePosition position : positionList) {

			int row = position.getRow();
			int col = position.getColumn();

			// determine whether we advance in a row (tab) or a column
			// (newline).
			if (prevRow == row) {
				
				clipboardString.append('\t');
				
			} else if (prevRow != -1) {
				
				clipboardString.append('\n');
				
			}

			// create string from cell
			String text = "";
			
			Object observableValue = (Object) table.getColumns().get(col).getCellObservableValue( row);
			
			// null-check: provide empty string for nulls
			if (observableValue == null) {
				text = "";
			}
			else if( observableValue instanceof DoubleProperty) { // TODO: handle boolean etc
				
	    		text = numberFormatter.format( ((DoubleProperty) observableValue).get());
	    		
	    	}
	    	else if( observableValue instanceof IntegerProperty) { 

	    		text = numberFormatter.format( ((IntegerProperty) observableValue).get());
	    		
	    	}			    	
	    	else if( observableValue instanceof StringProperty) { 
	    		
	    		text = ((StringProperty) observableValue).get();
	    		
	    	}
	    	else {
	    		System.out.println("Unsupported observable value: " + observableValue);
	    	}

			// add new item to clipboard
			clipboardString.append(text);

			// remember previous
			prevRow = row;
		}

		// create clipboard content
		final ClipboardContent clipboardContent = new ClipboardContent();
		clipboardContent.putString(clipboardString.toString());

		// set clipboard content
		Clipboard.getSystemClipboard().setContent(clipboardContent);
	
		
	}

	public static void pasteFromClipboard( TableView<?> table) {
		
		// abort if there's not cell selected to start with
		if( table.getSelectionModel().getSelectedCells().size() == 0) {
			return;
		}
				
		// get the cell position to start with
		TablePosition pasteCellPosition = table.getSelectionModel().getSelectedCells().get(0);
		
		System.out.println("Pasting into cell " + pasteCellPosition);
		
		String pasteString = Clipboard.getSystemClipboard().getString();
		
		System.out.println(pasteString);

		int rowClipboard = -1;
				
		String[] rowStrings = pasteString.split("\n");
		
		for (int ri=0; ri<rowStrings.length; ri++) {

			rowClipboard++;
			
			String rowString = rowStrings[ri];
			
			String[] columnStrings  = rowString.split("\t");
			
		    int colClipboard = -1;
		    
		    for (int ci=0; ci<columnStrings.length; ci++) {
		    
		    	colClipboard++;

		    	// get next cell data from clipboard
		    	String clipboardCellContent = columnStrings[ci];
		    	clipboardCellContent = clipboardCellContent.trim();

		    	// calculate the position in the table cell
		    	int rowTable = pasteCellPosition.getRow() + rowClipboard;
		    	int colTable = pasteCellPosition.getColumn() + colClipboard;

		    	// skip if we reached the end of the table
		    	if( rowTable >= table.getItems().size()) {
		    		continue;
		    	}
		    	if( colTable >= table.getColumns().size()) {
		    		continue;
		    	}
		    	
		    	// get cell
		    	TableColumn tableColumn = table.getColumns().get(colTable);
		    	ObservableValue observableValue = tableColumn.getCellObservableValue(rowTable);
		    	
		    	System.out.println( "row:"+rowTable + ", col:" + colTable + " orig:" + observableValue + " new:"+clipboardCellContent);
		    	
		    	if( observableValue instanceof DoubleProperty) { 		    		
					try {						
						double value = numberFormatter.parse(clipboardCellContent).doubleValue();
						((DoubleProperty) observableValue).set(value);						
					} catch (ParseException e) {
						e.printStackTrace();
					}
		    		
		    	}else if( observableValue instanceof IntegerProperty) { 
		    		
					try {
						
						int value = NumberFormat.getInstance().parse(clipboardCellContent).intValue();
						((IntegerProperty) observableValue).set(value);
						
					} catch (ParseException e) {
						e.printStackTrace();
					}
		    		
		    	} else if( observableValue instanceof StringProperty) { 
		    		
		    		((StringProperty) observableValue).set(clipboardCellContent);
		    		
		    	} else if (observableValue instanceof ObjectProperty) {
		    		boolean parsedSuccess = false;
		    		ObjectProperty objProp = (ObjectProperty)observableValue;
		    		// try LocalDate
		    		LocalDate obj = parseLocalDate(clipboardCellContent);	
		    		if (obj != null) parsedSuccess = setObjectProperty(objProp, obj);
		    				    		
		    		if (!parsedSuccess) {
		    			System.out.println("failed to convert clipboard item:"+clipboardCellContent);
		    			objProp.set(null);
		    		}
		    		
		    	} else {		    		
		    		System.out.println("Unsupported observable value: " + observableValue);		    		
		    	}
		    }
		}
	}
	
	private static boolean setObjectProperty(ObjectProperty objProp, Object obj) {
		try {
			objProp.set(obj);			
			return true;
		} catch (Exception ex) {
			System.out.println("failed to set object property value:"+obj);
		}
		return false;
	}
	
	private static LocalDate parseLocalDate(String s) {
		try {
			LocalDate date = LocalDate.parse(s, DateTimeFormatter.ofPattern("MM/dd/yyyy"));
			if (null != date)	return date;
		} catch (Exception ex) {}		    		
		try {
			LocalDate date = LocalDate.parse(s, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
			if (null != date)	return date;
		} catch (Exception ex) {}		    		
		return null;
	}
	
	//#368 - 在表格中，有時表頭與內容沒有對齊的現象
	/**
	 * 修正JavaFx8表格，有時表頭與內容沒有對齊的現象
	 * @param tb
	 * @param delay
	 */
    public static void refreshTable(TableView tb, int delay) {   //fix table header misaligned somtimes
    	new Timer().schedule(new TimerTask() {

			@Override
			public void run() {
				Platform.runLater(() -> {
					
					tb.refresh();

					ScrollBar horizontalScrollBar = null;
		    		for (Node node : tb.lookupAll(".scroll-bar")) {
		    			if (node instanceof ScrollBar) {
		    				//System.out.println("horizontal bar->"+node);
		    				ScrollBar scrollBar = (ScrollBar)node;
		    				
		    				if (scrollBar.getOrientation() == Orientation.HORIZONTAL)
		    				{
		    					horizontalScrollBar = scrollBar;
		    					break;
		    				}
		    			}
		    		}
		    		
		    		if (null!=horizontalScrollBar && horizontalScrollBar.isVisible()) {
		    			//System.out.println("found horizontal bar");
		    			double value = horizontalScrollBar.getValue();
		    			horizontalScrollBar.setValue(value+1);
		    			horizontalScrollBar.setValue(value);
		    		}				
				});
			}    		
    	}, delay);
    	
    }
}
