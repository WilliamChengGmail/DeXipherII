package tirc.ma.dexipher2.components;

import javafx.scene.Node;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;

public class UIModule {

	public static DropShadow SubPageBackground_ShadowEffectSetting() {
		DropShadow PageDropShadow = new DropShadow();
    	PageDropShadow.setColor(Color.GREY);
    	PageDropShadow.setOffsetX(5.0);
    	PageDropShadow.setOffsetY(6.0);
    	PageDropShadow.setRadius(33.0);
    	return PageDropShadow;
	}
	
	public static String SubPageBackground_StyleSetting() {
		return new String("-fx-border-radius: 0");
	}
	
	public static String SubPageExitButton_StyleSetting() {
		return new String("-fx-background-image: url(\"images/close.png\");\r\n" + 
    			"	-fx-background-size:  stretch;\r\n" + 
    			"	-fx-base: red;\r\n" + 
    			"	-fx-background-radius: 0;\r\n" + 
    			"	-fx-border-color: red; ");
	}
	
	public static String SimpleButton_StyleSetting() {
		return new String("-fx-font:  12pt \"Arial\";" +
	    		"-fx-base: rgb(0, 130, 203);" +
	    		"-fx-background-radius: 0;	" +
	    		"-fx-border-color: rgb(0, 130, 203); " +
	    		//"-fx-focus-color:  transparent;" +
	    		"-fx-background-color: -fx-faint-focus-color, -fx-focus-color, -fx-body-color; " +
	    		//"-fx-border-radius: 3;" +
				"-fx-text-fill: rgb(255, 255, 255);");
	}
	
	public static DropShadow SimpleButton_ShadowEffectSetting() {
    	
        DropShadow ButtonDropShadow = new DropShadow();

    	ButtonDropShadow.setColor(Color.GREY);
    	ButtonDropShadow.setOffsetX(2.0);
    	ButtonDropShadow.setOffsetY(2.0);
    	ButtonDropShadow.setRadius(10.0);
    	
    	return ButtonDropShadow;
    }
	
	public static void SimpleButton_UISetting(Node btn) {
		DropShadow btn_shadow = SimpleButton_ShadowEffectSetting();
		
		btn.setStyle(SimpleButton_StyleSetting());
		btn.setEffect(btn_shadow);
		btn.setOnMousePressed(e-> {
			btn_shadow.setOffsetX(0.0);
			btn_shadow.setOffsetY(0.0);
    	});
		btn.setOnMouseReleased(e-> {
			btn_shadow.setOffsetX(2.0);
			btn_shadow.setOffsetY(2.0);
    	});
	} 
	
	public static void ListButton_UISetting(Node btn) {
		btn.setStyle(SimpleButton_StyleSetting());
	} 
	
	public static void RunToggleButton_UISetting(ToggleButton btn) {
		DropShadow btn_shadow = UIModule.SimpleButton_ShadowEffectSetting();
		
		String ToggleButtonStyle = new String("-fx-font:  12pt \"Arial\";" +
	    		"-fx-base: rgb(255, 255, 255);" +
	    		"-fx-background-radius: 0;	" +
	    		"-fx-border-color: rgb(255, 255, 255); " +
	    		"-fx-focus-color:  transparent;" +
	    		"-fx-faint-focus-color: transparent" +
	    		"-fx-background-color: -fx-faint-focus-color, -fx-focus-color, -fx-body-color; " +
				"-fx-text-fill: rgb(0, 130, 203);");
		
		String SelectedToggleButtonStyle = new String("-fx-font:  12pt \"Arial\";" +
	    		"-fx-base: #6FCDB2;" +
	    		"-fx-background-radius: 0;	" +
	    		"-fx-border-color: #6FCDB2; " +
	    		"-fx-focus-color:  transparent;" +
	    		"-fx-faint-focus-color: transparent" +
	    		"-fx-background-color: -fx-faint-focus-color, -fx-focus-color, -fx-body-color; " +
				"-fx-text-fill: rgb(0, 130, 203);");
		
		btn.setStyle(ToggleButtonStyle);
		btn.setEffect(btn_shadow);
		btn.setOnAction(e-> {
    		if(btn.isSelected()) {
    			btn_shadow.setOffsetX(0.0);
    			btn_shadow.setOffsetY(0.0);
    			btn_shadow.setRadius(0.0);
        		btn.setStyle(SelectedToggleButtonStyle);
    		}
    		else {
    			btn_shadow.setOffsetX(2.0);
    			btn_shadow.setOffsetY(2.0);
    			btn_shadow.setRadius(10.0);
        		btn.setStyle(ToggleButtonStyle);
    		}
    	});
	}
	
	public static String SampleToggleButton_unselectStyleSetting() {
		return new String("-fx-font:  12pt \"Arial\";" +
	    		"-fx-base: rgb(255, 255, 255);" +
	    		"-fx-background-radius: 0;	" +
	    		"-fx-border-color: rgb(255, 255, 255); " +
	    		"-fx-focus-color:  transparent;" +
	    		"-fx-faint-focus-color: transparent" +
	    		"-fx-background-color: -fx-faint-focus-color, -fx-focus-color, -fx-body-color; " +
				"-fx-text-fill: #F49C15;");
	}
	
	public static String SampleToggleButton_selectedStyleSetting() {
		return new String("-fx-font:  12pt \"Arial\";" +
	    		"-fx-base: #F49C15;" +
	    		"-fx-background-radius: 0;	" +
	    		"-fx-border-color: #F49C15; " +
	    		"-fx-focus-color:  transparent;" +
	    		"-fx-faint-focus-color: transparent" +
	    		"-fx-background-color: -fx-faint-focus-color, -fx-focus-color, -fx-body-color; " +
				"-fx-text-fill: white;");
	}
	
	public static void SampleToggleButton_UISetting(ToggleButton btn) {
		btn.setStyle(SampleToggleButton_unselectStyleSetting());
		btn.setOnAction(e-> {
    		if(btn.isSelected()) {
        		btn.setStyle(SampleToggleButton_selectedStyleSetting());
    		}
    		else {
        		btn.setStyle(SampleToggleButton_unselectStyleSetting());
    		}
    	});
	}
}
