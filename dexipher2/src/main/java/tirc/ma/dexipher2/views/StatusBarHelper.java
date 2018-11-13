package tirc.ma.dexipher2.views;

import org.controlsfx.control.StatusBar;

import javafx.scene.Node;

public class StatusBarHelper {

	public enum MessageLevel {
		Low(0),
		Med(1),
		High(2);
		
		int value;
		MessageLevel(int value) {
			this.value = value;
		}
		public int getValue() {
			return value;
		}
	}
	
	private static StatusBar statusBar;
	private static MessageLevel level = MessageLevel.Low;
	
	public static StatusBar getStatusBar() {
		return statusBar;
	}
	public static void setStatusBar(StatusBar statusBar) {
		StatusBarHelper.statusBar = statusBar;
	}
	public static void setMessageLevel(MessageLevel level) {
		StatusBarHelper.level = level;
	}
	
	public static void updateMessage(MessageLevel level, String msg) {
		updateMessage(level,msg, null);
	}
	public static void updateMessage(MessageLevel level, String msg, Node icon) {
		if (level.getValue() >= StatusBarHelper.level.getValue()) {
			statusBar.setText(msg);
			statusBar.getLeftItems().clear();
			if (icon!=null)statusBar.getLeftItems().add(icon);
		}
	}

}
