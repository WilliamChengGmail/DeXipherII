package tirc.ma.dexipher2.tools;

import java.io.File;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;

import javafx.application.Platform;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import tirc.ma.dexipher2.DeXipherPrefs;
import tirc.ma.dexipher2.I18N;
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

	public static Optional<ButtonType> showGenericDialog(AlertType type, String title, String header, String content, ButtonType[] buttons) {
		return showGenericDialog(type,  title,  header,  content,  buttons, null);
	}

	private static void setDefaultButton(Dialog dlg, ButtonType[] buttons, ButtonType defaultButton) {
		if (defaultButton != null) {
			for (int i=0; i<buttons.length; i++) {
				Button button = (Button) dlg.getDialogPane().lookupButton( buttons[i] );
				if (buttons[i] == defaultButton) {					
					button.setDefaultButton( true );
				} else {
					button.setDefaultButton( false );
				}
			}
		}
	}
	
	public static Optional<ButtonType> showGenericDialog(AlertType type, String title, String header, String content, ButtonType[] buttons, ButtonType defaultButton) {
		Alert alert = new Alert(type, "", buttons);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		
		setDefaultButton(alert, buttons, defaultButton);
		
		return alert.showAndWait();
	}
	
	public static Optional<ButtonType> showCustomDialog(AlertType type, String title, String header, String content, Node node, ButtonType[] buttons, ButtonType defaultButton) {
		
		Dialog<ButtonType> dialog = new Dialog<>();
		
		dialog.setTitle(title);
		dialog.setHeaderText(header);
		
		VBox vbox = new VBox();
		dialog.getDialogPane().setContent(vbox);		
		dialog.getDialogPane().getButtonTypes().addAll(buttons);
		vbox.setSpacing(10.0);
		
		dialog.getDialogPane().getButtonTypes().stream()
        .map(dialog.getDialogPane()::lookupButton)
        .forEach(btn-> ButtonBar.setButtonUniformSize(btn, false));

		setDefaultButton(dialog, buttons, defaultButton);
		
		if (null != content) vbox.getChildren().add(new Label(content));
		
		if (null != node) vbox.getChildren().add(node);		
		
		return dialog.showAndWait();
	}
	
	public static Optional<ButtonType> showConfirmDialog(String title, String header, String content) {
		Alert alert = new Alert(AlertType.CONFIRMATION);
		alert.setTitle(title);
		alert.setHeaderText(header);
		alert.setContentText(content);
		return alert.showAndWait();
	}
	
	public static Optional<ButtonType> showErrorDialog(String title, String header, String content, Throwable ex, ButtonType[] buttons) {
		Alert alert = new Alert(AlertType.ERROR,"", buttons);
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

			 //#602 - 視窗多國語系修改
			Label label = new Label(I18N.get("errordialog.stacktrace"));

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
				
			 //#602 - 視窗多國語系修改
			Platform.runLater(() ->
			{
				Hyperlink detailsButton = ( Hyperlink ) alert.getDialogPane().lookup( ".details-button" );
				
				if (null != detailsButton) {
					detailsButton.textProperty().bind(I18N.createStringBinding("errordialog.show_details"));
					detailsButton.textProperty().unbind();
				}

				alert.getDialogPane().expandedProperty().addListener(( ObservableValue<? extends Boolean> observable, Boolean oldValue, Boolean newValue ) ->
				{
					if (null != detailsButton) {
						if (newValue) {
							detailsButton.setText(I18N.get("errordialog.hide_details"));							
						} else {
							detailsButton.setText(I18N.get("errordialog.show_details"));							
						}
					}
				});				
			});
			
			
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
    
    public static Optional<File> openFileChooser(String title,String extName,String desc) {
    	    	
    	FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle(title);
    	fileChooser.setInitialDirectory(DeXipherPrefs.getRecentFolderFile());
    	fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(desc, extName));
    	
        File file = fileChooser.showOpenDialog(UICoordinator.getInstance().getMainStage());
        if (file != null) {
        	DeXipherPrefs.setRecentFolder(file.getParent());
        }        

        return Optional.ofNullable(file);
    }
}
