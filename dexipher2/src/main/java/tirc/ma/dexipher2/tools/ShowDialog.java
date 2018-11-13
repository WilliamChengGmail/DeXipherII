package tirc.ma.dexipher2.tools;

import java.util.Optional;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;

public class ShowDialog {

	static public void InfoDialog(String Title, String Header, String Context) {
		Alert alert = new Alert(AlertType.INFORMATION);
		alert.setTitle(Title);
		alert.setHeaderText(Header);
		alert.setContentText(Context);

		alert.showAndWait();
	}
	
	static public void WarningDislog(String Title, String Header, String Context) {
		Alert alert = new Alert(AlertType.WARNING);
		alert.setTitle(Title);
		alert.setHeaderText(Header);
		alert.setContentText(Context);

		alert.showAndWait();
	}
	
	static public void ErrorDialog(String Title, String Header, String Context) {
		Alert alert = new Alert(AlertType.ERROR);
		alert.setTitle(Title);
		alert.setHeaderText(Header);
		alert.setContentText(Context);

		alert.showAndWait();
	}
	
	static public Boolean ComfirmDialog(String Title, String Header, String Context) {
		Alert alert = new Alert(AlertType.CONFIRMATION);
		alert.setTitle(Title);
		alert.setHeaderText(Header);
		alert.setContentText(Context);

		Optional<ButtonType> result = alert.showAndWait();
		if (result.get() == ButtonType.OK){
		    return true;
		} else {
			return false;
		}
	}
}
