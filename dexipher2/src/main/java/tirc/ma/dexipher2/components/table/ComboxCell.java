package tirc.ma.dexipher2.components.table;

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

public class ComboxCell<S, T> extends TableCell<S, T> {

    private final ComboBox<T> comboBox = new ComboBox<T>();
    
    // Converter for converting the text in the text field to the user type, and vice-versa:
    private final StringConverter<T> converter;
    
	public ComboxCell(StringConverter<T> converter, ObservableList<T> items) {
        this.converter = converter ;

        comboBox.setItems(items);

        itemProperty().addListener((obx, oldItem, newItem) -> {
            if (newItem == null) {
                setText(null);
            } else {
                setText(converter.toString(newItem));
            }
        });
        setGraphic(comboBox);
        setContentDisplay(ContentDisplay.TEXT_ONLY);
        
        comboBox.setEditable(true);
        JavaFxObservable.valuesOf(comboBox.getEditor().textProperty())
    	.subscribe(v->{
    		comboBox.setValue(this.converter.fromString(String.valueOf(v)));
    	});
        /*
        comboBox.setOnAction(evt -> {
            commitEdit(this.converter.fromString(String.valueOf(comboBox.getValue())));
            getTableView().getSelectionModel().selectBelowCell();
        });
        */
        comboBox.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (! isNowFocused) {
                commitEdit(this.converter.fromString(String.valueOf(comboBox.getValue())));
            }
        });
        
        comboBox.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
        	if (event.getCode() == KeyCode.ENTER) {
            	commitEdit(this.converter.fromString(String.valueOf(comboBox.getValue())));
        	} else if (event.getCode() == KeyCode.ESCAPE) {
            	comboBox.setValue(this.converter.fromString(String.valueOf(getItem())));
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
     * Convenience method for creating an ComboxCell for a String value.
     * @return
     */
    public static <S> ComboxCell<S, String> createStringComboxCell(ObservableList<String> items) {
        return new ComboxCell<S, String>(IDENTITY_CONVERTER, items);
    }
    
 // set the text of the text field and display the graphic
    @Override
    public void startEdit() {
        super.startEdit();
        comboBox.setValue(this.converter.fromString(String.valueOf(getItem())));
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        comboBox.requestFocus();   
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

        if(!comboBox.getItems().contains(comboBox.getValue())) {
        	String input = String.valueOf(comboBox.getValue());
        	if (null!=input && !input.isEmpty()) {
        		comboBox.getItems().add(comboBox.getValue());
        	}
        }

        super.commitEdit(item);
        
        setContentDisplay(ContentDisplay.TEXT_ONLY);
    }
}
