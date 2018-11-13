package tirc.ma.dexipher2.components.plate;

import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

public interface PlateUIWellBase {
	public String getText();
	public Rectangle getCover();
	public ImageView getImageView();
	public void setTextPane(StackPane stackPane);
	public StackPane getTextPane();
}
