package tirc.ma.dexipher2.components.table;

import java.util.Objects;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.StringConverter;

//#581 - Assay編輯畫面，Cancel Type不允許使用者輸入
public class ComboxCell2<S, T> extends TableCell<S, T> {

    private final ComboBox<T> comboBox = new ComboBox<T>();

    // Converter for converting the text in the text field to the user type, and vice-versa:
    private final StringConverter<T> converter;
  	    
    public ComboxCell2(TableView<?> table, StringConverter<T> converter, ObservableList<T> items) {
 
        this.converter = converter ;

        comboBox.setItems(items);
                
    	setGraphic(comboBox);
            	
       comboBox.setOnAction(evt -> {
    	   String s1 = Objects.toString(comboBox.getValue(),"");
    	   String s2 =  Objects.toString(this.getItem(),"");
    	   if (s1.equals(s2)) return;
           commitEdit(this.converter.fromString(String.valueOf(comboBox.getValue())));
           comboBox.requestFocus();          
        });
        
    	
        comboBox.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
        	if (isNowFocused) {
        		getTableView().getSelectionModel().select(this.getTableRow().getIndex(), this.getTableColumn());
        	} else {
                commitEdit(this.converter.fromString(String.valueOf(comboBox.getValue())));
            }
        });

        comboBox.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
        	if (event.getCode() == KeyCode.ESCAPE) {
            	comboBox.setValue(this.converter.fromString(String.valueOf(getItem())));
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
        
        JavaFxObservable.valuesOf(table.editableProperty())
        .doOnNext(editable->{
        	comboBox.setDisable(!editable);
        	if (comboBox.isDisabled()) {
        		setText(String.valueOf(comboBox.getValue()));
        		setContentDisplay(ContentDisplay.TEXT_ONLY);
        	} else {
        		setText(null);
        		setContentDisplay(ContentDisplay.GRAPHIC_ONLY);        		
        	}        	
        }).subscribe();

    }
    
	/**
     * Convenience converter that does nothing (converts Strings to themselves and vice-versa...).
     */
    public static final StringConverter<String> IDENTITY_CONVERTER = new StringConverter<String>() {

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
     * Convenience method for creating an EditCell for a LocalDate value.
     * @return
     */
    public static <S> ComboxCell2<S, String> createStringComboxCell(TableView<?> table,  ObservableList<String> items) {
        return new ComboxCell2<S, String>(table, IDENTITY_CONVERTER, items);
    }
    
    
    // set the text of the text field and display the graphic
    @Override
    public void startEdit() {

        super.startEdit();
        comboBox.setValue(this.converter.fromString(String.valueOf(getItem())));
        comboBox.requestFocus(); 
    }

    // revert to text display
    @Override
    public void cancelEdit() {
        super.cancelEdit();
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
			this.comboBox.setValue(null);
		} else {
			//this.comboBox.setValue(item);
			this.comboBox.getSelectionModel().select(item);
		}		
//		setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
		
    	if (comboBox.isDisabled()) {
    		setText(Objects.toString(comboBox.getValue(),""));
    		setContentDisplay(ContentDisplay.TEXT_ONLY);
    	} else {
    		setText(null);
    		setContentDisplay(ContentDisplay.GRAPHIC_ONLY);        		
    	} 
	}

}
