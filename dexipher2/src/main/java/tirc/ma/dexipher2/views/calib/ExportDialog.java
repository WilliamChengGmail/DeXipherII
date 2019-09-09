package tirc.ma.dexipher2.views.calib;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;
import javafx.util.StringConverter;
import tirc.ma.dexipher2.I18N;

public class ExportDialog {

	private Dialog<Pair<LocalDate, LocalDate>> dialog = new Dialog<>();
	private DatePicker fromDatePicker = new DatePicker();
	private DatePicker toDatePicker = new DatePicker();
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	
	private StringConverter<LocalDate> conv = new StringConverter<LocalDate>() {

	     @Override 
	     public String toString(LocalDate date) {
	         if (date != null) {
	             return dateFormatter.format(date);
	         } else {
	             return "";
	         }
	     }

	     @Override 
	     public LocalDate fromString(String string) {
	         if (string != null && !string.isEmpty()) {
	             return LocalDate.parse(string, dateFormatter);
	         } else {
	             return null;
	         }
	     }
	 };
	 
	public ExportDialog(DateTimeFormatter dateFormatter) {
		if (null != dateFormatter) {
			this.dateFormatter = dateFormatter;
		}
		fromDatePicker.setConverter(conv);
		toDatePicker.setConverter(conv);
	}
	
	public void init() {
		dialog.setTitle(I18N.get("calibration.export_history"));
		
		// Set the button types.
		ButtonType exportButtonType = new ButtonType(I18N.get("common.export"), ButtonData.OK_DONE);
		ButtonType cancelButtonType = new ButtonType(I18N.get("common.cancel"), ButtonData.CANCEL_CLOSE);
				
		dialog.getDialogPane().getButtonTypes().addAll(exportButtonType, cancelButtonType);

		Button button = (Button) dialog.getDialogPane().lookupButton( exportButtonType );
		button.setDefaultButton( false );
		button = (Button) dialog.getDialogPane().lookupButton( cancelButtonType );
		button.setDefaultButton( true );

		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(10);
		grid.setPadding(new Insets(20, 150, 10, 10));

		grid.add(new Label("From:"), 0, 0);
		grid.add(fromDatePicker, 1, 0);
		grid.add(new Label("To:"), 0, 1);
		grid.add(toDatePicker, 1, 1);	
		
		fromDatePicker.setValue(LocalDate.now().minusDays(180));		
		toDatePicker.setValue(LocalDate.now());
		
		dialog.getDialogPane().setContent(grid);
		
		dialog.setResultConverter(dialogButton -> {
		    if (dialogButton == exportButtonType) {
		        return new Pair<>(fromDatePicker.getValue(), toDatePicker.getValue());
		    }
		    return null;
		});
	}
	
	public Optional<Pair<LocalDate, LocalDate>> show() {
		return dialog.showAndWait();
			
	}
}
