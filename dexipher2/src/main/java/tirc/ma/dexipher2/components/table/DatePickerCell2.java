package tirc.ma.dexipher2.components.table;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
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

//#582 - Assay編輯畫面，加入日期提示 MM/DD/YYYY
public class DatePickerCell2<S, T> extends TableCell<S, T> {

	private DatePicker datepicker = new DatePicker();
	
	    
    public DatePickerCell2(TableView<?> table/*, StringConverter<T> converter*/, DateTimeFormatter formatter) {
 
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
    	
    	setGraphic(datepicker);
        
        datepicker.setOnAction(evt -> {
        	if (this.getItem()==datepicker.getValue()) return ;
        	commitEdit((T) datepicker.getValue());
            getTableView().getSelectionModel().selectBelowCell();
            getTableView().requestFocus();
        });
        
        datepicker.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
        	if (isNowFocused) {
        		getTableView().getSelectionModel().select(this.getTableRow().getIndex(), this.getTableColumn());
        	} else {
            	commitEdit((T)datepicker.getValue());
            }
        });

        datepicker.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
        	if (event.getCode() == KeyCode.ESCAPE) {
                cancelEdit();
                event.consume();
                getTableView().requestFocus();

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
        
        //#582 - Assay編輯畫面，加入日期提示 MM/DD/YYYY
        datepicker.setPromptText("MM/DD/YYYY");
        JavaFxObservable.valuesOf(table.editableProperty())
        .doOnNext(editable->{
        	datepicker.setDisable(!editable);
        	if (datepicker.isDisabled()) {
        		setText(String.valueOf(datepicker.getValue()));
        		setContentDisplay(ContentDisplay.TEXT_ONLY);
        	} else {
        		setText(null);
        		setContentDisplay(ContentDisplay.GRAPHIC_ONLY);        		
        	}        	        	
        }).subscribe();

    }
    
    /**
     * Convenience method for creating an EditCell for a LocalDate value.
     * @return
     */
    public static <S> DatePickerCell2<S, LocalDate> createLocalDatePickerCell(TableView<?> table,  DateTimeFormatter formatter) {
        
    	return new DatePickerCell2<S, LocalDate>(table, formatter);
    }
    
    
    // set the text of the text field and display the graphic
    @Override
    public void startEdit() {

        super.startEdit();

        datepicker.setValue((LocalDate) this.getItem());
        
        datepicker.requestFocus();   
    }

    // revert to text display
    @Override
    public void cancelEdit() {
        super.cancelEdit();        
       // setContentDisplay(ContentDisplay.TEXT_ONLY);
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
    		super.commitEdit(item);  
    	}
        
    }

	@Override
	protected void updateItem(T item, boolean empty) {
		super.updateItem(item, empty);
		
		if (empty) {
			setText(null);
			setContentDisplay(ContentDisplay.TEXT_ONLY);
			return;
		}
		
		if (item == null) {
			this.datepicker.setValue(null);
		} else {
			this.datepicker.setValue((LocalDate) item);
		}		
		//setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
    	if (datepicker.isDisabled()) {
    		setText(Objects.toString(datepicker.getValue(),""));
    		setContentDisplay(ContentDisplay.TEXT_ONLY);
    	} else {
    		setText(null);
    		setContentDisplay(ContentDisplay.GRAPHIC_ONLY);        		
    	} 
	}

}
