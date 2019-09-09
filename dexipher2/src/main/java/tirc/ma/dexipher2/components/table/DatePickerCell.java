package tirc.ma.dexipher2.components.table;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import javafx.event.Event;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.StringConverter;

public class DatePickerCell<S, T> extends TableCell<S, T> {

	private DatePicker datepicker = new DatePicker();
	
	// Converter for converting the text in the text field to the user type, and vice-versa:
    private StringConverter<T> converter;
    
	//#551 - 所有時區統一美式顯示:”月/日/年,時間
	private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	    
    public DatePickerCell(StringConverter<T> converter, DateTimeFormatter formatter) {
    	
    	if (null!=formatter) {
    		this.formatter = formatter;
    	}
    	
    	datepicker.setConverter(new StringConverter<LocalDate>() {
    		@Override 
    	     public String toString(LocalDate date) {
    	         if (date != null) {
    	             return formatter.format(date);
    	         } else {
    	             return "";
    	         }
    	     }

    	     @Override 
    	     public LocalDate fromString(String string) {
    	         if (string != null && !string.isEmpty()) {
    	             return LocalDate.parse(string, formatter);
    	         } else {
    	             return null;
    	         }
    	     }
    	});
    	
    	//
    	this.converter = converter;
    	/*
    	this.itemProperty().addListener((obx, oldItem, newItem) -> {
        	System.out.println("item property:"+ newItem);
            if (newItem == null) {
                setText(null);
            } else {
                setText(converter.toString(newItem));
            }
        });
        */
    	setGraphic(datepicker);
        setContentDisplay(ContentDisplay.TEXT_ONLY);
        
        datepicker.setOnAction(evt -> {
        	try {
        		commitEdit(this.converter.fromString(datepicker.getValue().format(formatter)));
        	}
        	catch(Exception e) {
        		commitEdit(this.converter.fromString(null));
        	}
            getTableView().getSelectionModel().selectBelowCell();
        });
        
        datepicker.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (! isNowFocused) {
            	try {
            		commitEdit(this.converter.fromString(datepicker.getValue().format(formatter)));
            	}
            	catch(Exception e) {
            		commitEdit(this.converter.fromString(null));
            	}
            }
        });

        datepicker.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
        	if (event.getCode() == KeyCode.ESCAPE) {
                cancelEdit();
                event.consume();
            } 
            /*else if (event.getCode() == KeyCode.RIGHT) {
                getTableView().getSelectionModel().selectRightCell();
                event.consume();
            } else if (event.getCode() == KeyCode.LEFT) {
                getTableView().getSelectionModel().selectLeftCell();
                event.consume();
            } else if (event.getCode() == KeyCode.UP) {
                getTableView().getSelectionModel().selectAboveCell();
                event.consume();
            } else if (event.getCode() == KeyCode.DOWN) {
                getTableView().getSelectionModel().selectBelowCell();
                event.consume();
            }
            */
        });
    }
    
    /**
     * Convenience converter that does nothing (converts Strings to themselves and vice-versa...).
     */
    public static final  StringConverter<String> IDENTITY_CONVERTER = new StringConverter<String>() {

        @Override
        public String toString(String object) {
            return object;
        }

        @Override
        public String fromString(String string) {
            return string;
        }
    };
    
    /**
     * Convenience method for creating an EditCell for a String value.
     * @return
     */
    public static <S> DatePickerCell<S, String> createDatePickerCell(DateTimeFormatter formatter) {

        return new DatePickerCell<S, String>(IDENTITY_CONVERTER, formatter);
    }
    

    
    /**
     * Convenience method for creating an EditCell for a LocalDate value.
     * @return
     */
    public static <S> DatePickerCell<S, LocalDate> createLocalDatePickerCell(StringConverter<LocalDate> converter,  DateTimeFormatter formatter) {
    	        
    	return new DatePickerCell<S, LocalDate>(converter, formatter);
    }
    
    
    // set the text of the text field and display the graphic
    @Override
    public void startEdit() {

        super.startEdit();
        
        String strDate = converter.toString(getItem());
        System.out.println("strDate:"+strDate);
        if(null!=strDate && !strDate.isEmpty()) {
        	datepicker.setValue(LocalDate.parse(strDate, formatter));
        } else {
        	datepicker.setValue(null);
        }
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        datepicker.requestFocus();   
    }

    // revert to text display
    @Override
    public void cancelEdit() {
        super.cancelEdit();
        setContentDisplay(ContentDisplay.TEXT_ONLY);
    }

    // commits the edit. Update property if possible and revert to text display
    @Override
    public void commitEdit(T item) {
        
        // This block is necessary to support commit on losing focus, because the baked-in mechanism
        // sets our editing state to false before we can intercept the loss of focus.
        // The default commitEdit(...) method simply bails if we are not editing...
    	if (item!=null) {
	        if (! isEditing() && ! item.equals(getItem())) {
	            TableView<S> table = getTableView();
	            if (table != null) {
	                TableColumn<S, T> column = getTableColumn();
	                CellEditEvent<S, T> event = new CellEditEvent<>(table, 
	                        new TablePosition<S,T>(table, getIndex(), column), 
	                        TableColumn.editCommitEvent(), item);
	                Event.fireEvent(column, event);
	            }
	        }
	        super.commitEdit(item);
        }
    	else {  
            TableView<S> table = getTableView();
            if (table != null) {
                TableColumn<S, T> column = getTableColumn();
                CellEditEvent<S, T> event = new CellEditEvent<>(table, 
                        new TablePosition<S,T>(table, getIndex(), column), 
                        TableColumn.editCommitEvent(), item);
                Event.fireEvent(column, event);
            }
    		super.commitEdit(null);  
    	}
        
        setContentDisplay(ContentDisplay.TEXT_ONLY);
    }


	@Override
	protected void updateItem(T item, boolean empty) {
		super.updateItem(item, empty);
		
		if (item == null || empty) {
			setText(null);
		} else {
			 setText(converter.toString(item));
		}
	}
}
