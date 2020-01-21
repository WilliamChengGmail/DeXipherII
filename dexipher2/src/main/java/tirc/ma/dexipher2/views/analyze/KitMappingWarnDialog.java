package tirc.ma.dexipher2.views.analyze;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.util.Pair;
import tirc.ma.dexipher2.I18N;

//#595 - Kit Confirm畫面, 若有well沒有對到ENC時,跳出一個dialog提示User,避免若是well落在顯示範圍外時, User會沒有注意到
public class KitMappingWarnDialog {

	private Dialog dialog = new Dialog<>();
	private TextArea unknownTextArea = new TextArea(); 
	private TextArea errorTextArea = new TextArea(); 
	
	public KitMappingWarnDialog() {
	}
	
	public void init(List<String> unknownWellNames, List<String> errorWellNames) {
		dialog.setTitle(I18N.get("dialog.title.kit_mapping_warning"));
		
		// Set the button types.
		ButtonType okButtonType = new ButtonType(I18N.get("common.ok"), ButtonData.OK_DONE);
				
		dialog.getDialogPane().getButtonTypes().addAll(okButtonType);
		
		
		unknownTextArea.setWrapText(true);
		unknownTextArea.setPrefSize(400, 120);
		unknownTextArea.setEditable(false);
		errorTextArea.setWrapText(true);
		errorTextArea.setPrefSize(400, 120);
		errorTextArea.setEditable(false);

		
		
		GridPane grid = new GridPane();
		grid.setHgap(10);
		grid.setVgap(10);
		grid.setPadding(new Insets(20, 20, 20, 20));

		grid.add(new Label(I18N.get("kit_warning.unknown_wells")), 0, 0);
		grid.add(unknownTextArea, 1, 0);
		grid.add(new Label(I18N.get("kit_warning.error_wells")), 0, 1);
		grid.add(errorTextArea, 1, 1);	

		
		
		unknownTextArea.setText(String.join(", ", unknownWellNames.toArray(new String[0])));		
		errorTextArea.setText(String.join(", ", errorWellNames.toArray(new String[0])));
		
		dialog.getDialogPane().setContent(grid);
		
	}
	
	public Optional<Pair<LocalDate, LocalDate>> show() {
		return dialog.showAndWait();
			
	}

}
