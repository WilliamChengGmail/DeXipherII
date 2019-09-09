package tirc.ui.controls;

import java.nio.file.Paths;
import java.util.regex.Pattern;

import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.TextField;

public class InputHelper {
	
	public interface CustomChecker<T> {
		public boolean validate(T value);
	}
	
	public enum InputMode{
		POSITIVE_FLOATING_NUMBER("^$|^[0-9]*\\.?[0-9]*$"),
		POSITIVE_INTEGER_GT_ZERO("^$|^[1-9]\\d*$"),		
		POSITIVE_INTEGER_GE_ZERO("^$|^[0-9]\\d*$"),
		FILE_PATH(".*");
				
		private String regex;
		private InputMode(String regex) {
			this.regex = regex;
		}
		public String getRegEx() {return regex;}
	}
	
	private static PseudoClass errorCss = PseudoClass.getPseudoClass("invalid-value");
	public static void addInputCheckStyle(Node node) {
		node.getStyleClass().add("input-check");		
	}
	public static void showInputCheckErrorStyle(Node node, boolean error) {
		node.pseudoClassStateChanged(errorCss, error);
	}
	
	public static Disposable setConstraint(TextField node, InputMode mode, int maxLength) {		
		String regex = ".*";
		if (null!=mode) {
			regex = mode.getRegEx();
		}
		
		StringProperty backup = new SimpleStringProperty("");
		Pattern pattern = Pattern.compile(regex);
		node.setUserData(mode);
		Disposable disp = JavaFxObservable.changesOf(node.textProperty())
		.filter(changes->{
			String newValue = changes.getNewVal();
			String backupValue = backup.get();
			if (newValue.equals(backupValue)) {
				backup.set("");
				return false;
			}			
			return true;
		})
		.subscribe(changes->{
			String oldValue = changes.getOldVal();
			backup.set(oldValue); // keep compliant string
			String newValue = changes.getNewVal();
			if ( newValue.length()>maxLength || !pattern.matcher(newValue).matches() ) {
				node.setText(oldValue);
			}
		});		
		return disp;
	}
		
	public static boolean validate(TextField node, int minLength) {		
    	InputMode mode = (InputMode)node.getUserData();
    	return validate(node, mode, minLength, null);
	}
	
	public static boolean validate(TextField node, int minLength, CustomChecker checker) {		
    	InputMode mode = (InputMode)node.getUserData();
    	return validate(node, mode, minLength, checker);
	}
	
	public static boolean validate(TextField node, InputMode mode, int minLength, CustomChecker checker) {
		
		boolean ret = true;
		
		String text = node.getText();
		
    	if (text.length()<minLength) {
	    	ret = false;
		}
    	
		if (ret && null != mode) {
			switch (mode) {
			case POSITIVE_INTEGER_GT_ZERO:
				try {
					int value = Integer.valueOf(text);
					if (value <= 0) {
						ret = false;
					} else {
						if (null != checker) {
							ret = checker.validate(value);
						}
					}
				} catch (Exception ex) {
					System.out.println(ex.getMessage());
					ret = false;
				}
				break;
			case POSITIVE_FLOATING_NUMBER:
				try {
					Double value = Double.valueOf(text);
					if (value <= 0) {
						ret = false;
					}else {
						if (null != checker) {
							ret = checker.validate(value);
						}
					}
				} catch (Exception ex) {
					System.out.println(ex.getMessage());
					ret = false;
				}
				break;
			case FILE_PATH:
				try {
					Paths.get(text);
					if (null != checker) {
						ret = checker.validate(text);
					}
				} catch (Exception ex) {
					System.out.println(ex.getMessage());
					ret = false;
				}
				break;
			default:
				System.out.println("validation("+mode+") not implemented");
				break;
			}
		}
		
		if (ret) {
			showInputCheckErrorStyle(node, false);
		} else {
			showInputCheckErrorStyle(node, true);
		}
		return ret;
	}
	
	public static <T> T get(TextField node, Class<T> type) {
		if (Integer.class==type) {
			return (T) Integer.valueOf(node.getText());
		} 
		else if (String.class==type) {
			return (T) node.getText();
		}
		else if (Double.class==type) {
			return (T)Double.valueOf(node.getText());
		}
		
		return null;
	}
		
}
