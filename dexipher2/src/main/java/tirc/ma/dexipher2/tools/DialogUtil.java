package tirc.ma.dexipher2.tools;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.views.UICoordinator;

public class DialogUtil {
	
	public static void showGenericDialog(AlertType type, String title, String header, String content, boolean wait) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		if (wait) 
			alert.showAndWait();
		else 
			alert.show();
	}
	
	
	public static void showGenericDialog(AlertType type, String title, String header, String content) {
		Alert alert = new Alert(type);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		alert.showAndWait();
	}
	
	public static Optional<ButtonType> showConfirmDialog(String title, String header, String content) {
		Alert alert = new Alert(AlertType.CONFIRMATION);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		return alert.showAndWait();
	}

	public static void showErrorDialog(String title, String header, String content, Throwable ex) {
		showErrorDialog(title, header, content, ex, true);
	}
	public static void showErrorDialog(String title, String header, String content, Throwable ex, boolean wait) {
		Alert alert = new Alert(AlertType.ERROR);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		
		if (ex!=null) {
			// Create expandable Exception.
			StringWriter sw = new StringWriter();
			PrintWriter pw = new PrintWriter(sw);
			ex.printStackTrace(pw);
			String exceptionText = sw.toString();

			Label label = new Label("The exception stacktrace was:");

			TextArea textArea = new TextArea(exceptionText);
			textArea.setEditable(false);
			textArea.setWrapText(true);

			textArea.setMaxWidth(Double.MAX_VALUE);
			textArea.setMaxHeight(Double.MAX_VALUE);
			GridPane.setVgrow(textArea, Priority.ALWAYS);
			GridPane.setHgrow(textArea, Priority.ALWAYS);

			GridPane expContent = new GridPane();
			expContent.setMaxWidth(Double.MAX_VALUE);
			expContent.add(label, 0, 0);
			expContent.add(textArea, 0, 1);

			// Set expandable Exception into the dialog pane.
			alert.getDialogPane().setExpandableContent(expContent);
		}
		
		if (wait) 
			alert.showAndWait();
		else 
			alert.show();
	}	

    static public Optional<File> showSaveFileDialog(String title, String defaultName, String extName, String desc) {
    	
    	FileChooser fileChooser = new FileChooser();
    	//
    	fileChooser.setTitle(title);
    	fileChooser.setInitialDirectory(DeXipherPrefs.getRecentFolderFile());
    	fileChooser.setInitialFileName(defaultName);
    	fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(desc, extName));
    	
    	//
    	File file = fileChooser.showSaveDialog(UICoordinator.getInstance().getMainStage());
        if (file != null) {
        	DeXipherPrefs.setRecentFolder(file.getParent());
        }
        
        return Optional.ofNullable(file);

    } 
}
