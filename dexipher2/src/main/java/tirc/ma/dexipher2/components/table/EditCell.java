package tirc.ma.dexipher2.components.table;

import javafx.css.PseudoClass;
import javafx.event.Event;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableColumn.CellEditEvent;
import javafx.scene.control.TablePosition;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.StringConverter;
import javafx.util.converter.DoubleStringConverter;


public class EditCell<S, T> extends TableCell<S, T> {
	
	private final PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value"); 
	
    // Text field for editing
    // TODO: allow this to be a plugable control.
    private final TextField textField = new TextField();
    
    // Converter for converting the text in the text field to the user type, and vice-versa:
    private final StringConverter<T> converter ;
    
    public EditCell(StringConverter<T> converter) {
        this.converter = converter ;

        textField.getStyleClass().add("input-check");
        
        itemProperty().addListener((obx, oldItem, newItem) -> {
            if (newItem == null) {
                setText(null);
            } else {
                setText(converter.toString(newItem));
            }
        });
        setGraphic(textField);
        setContentDisplay(ContentDisplay.TEXT_ONLY);
        
        //#360 -  dilution for RUO/MD quantitative
        textField.textProperty().addListener((observable, oldValue, newValue)->{
        	try {
        		this.converter.fromString(newValue);
        		textField.pseudoClassStateChanged(errorCss, false);
        	} catch (Exception ex) {
        		//System.out.println("ex is:"+ex.getMessage());
        		textField.pseudoClassStateChanged(errorCss, true);
        	}
        });
        
        textField.setOnAction(evt -> {
        	try {
        		commitEdit(this.converter.fromString(textField.getText()));
        	} catch (Exception ex) {
        		cancelEdit();    //#360 -  dilution for RUO/MD quantitative
        	}
            getTableView().getSelectionModel().selectBelowCell();
        });
        textField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (! isNowFocused) {
            	try {
            		commitEdit(this.converter.fromString(textField.getText()));
            	} catch (Exception ex) {
            		cancelEdit();    //#360 -  dilution for RUO/MD quantitative
            	}
            }
        });
        textField.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                textField.setText(converter.toString(getItem()));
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
     * Convenience method for creating an EditCell for a String value.
     * @return
     */
    public static <S> EditCell<S, String> createStringEditCell() {
        return new EditCell<S, String>(IDENTITY_CONVERTER);
    }
    
    //#360 -  dilution for RUO/MD quantitative
    public static <S> EditCell<S, Double> createDoubleEditCell(double lowerbound, double upperbound) {
    	DoubleConstraintStringConverter conv = new DoubleConstraintStringConverter(lowerbound, upperbound);
        return new EditCell<S, Double>(conv);
    }
    

    // set the text of the text field and display the graphic
    @Override
    public void startEdit() {
        super.startEdit();
        textField.setText(converter.toString(getItem()));
        setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        textField.requestFocus();   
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

        super.commitEdit(item);
        
        setContentDisplay(ContentDisplay.TEXT_ONLY);
    }

    //#360 -  dilution for RUO/MD quantitative
    public static class DoubleConstraintStringConverter extends DoubleStringConverter{
    	private double lowerbound;
    	private double upperbound;
    	
    	public DoubleConstraintStringConverter(double lowerbound, double upperbound) {
    		this.lowerbound = lowerbound;
    		this.upperbound = upperbound;
    	}
		@Override
		public Double fromString(String value) {
			double d = super.fromString(value);
			if (d<lowerbound || d>upperbound) throw new IllegalArgumentException("invalid value");
			return Double.valueOf(d);
		}


    }
    
    
}
