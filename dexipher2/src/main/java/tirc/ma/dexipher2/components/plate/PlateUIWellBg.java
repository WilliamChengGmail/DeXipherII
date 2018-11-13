package tirc.ma.dexipher2.components.plate;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class PlateUIWellBg implements PlateUIWellBase {
	private String text;
	private ImageView bgImgView;
	private double backgroundOpacity = 0;
	private Color backgroundBorderColor = null;
	private boolean enableInsert = true;
	private Rectangle backgroundCover = new Rectangle();
	private int borderWidth = 3;
	private StackPane textPane;

	public PlateUIWellBg(String text, Image bgImg){
		this(text, bgImg, true, 0);
	}
	
	public PlateUIWellBg(String text, Image bgImg, boolean enableInsert, int backgroundOpacity){
		this.text = text;
		this.bgImgView = new ImageView(bgImg);
		backgroundCover.setStrokeWidth(borderWidth);
		backgroundCover.setX(borderWidth/2.0);
		backgroundCover.setY(borderWidth/2.0);
		
		this.setEnableInsert(enableInsert);
		this.setBackgroundOpacity(backgroundOpacity);
	}
	
	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public ImageView getImageView() {
		return bgImgView;
	}

	public void setBgImgView(ImageView bgImgView) {
		this.bgImgView = bgImgView;
	}

	public double getBackgroundOpacity() {
		return backgroundOpacity;
	}

	public void setBackgroundOpacity(double opacity) {
		this.backgroundOpacity = opacity;
		
		Platform.runLater(new Runnable(){
			public void run() {
				backgroundCover.setFill(new Color(0.7, 0.7, 0.7, opacity));
			}
		});
	}
	
	public Color getBackgroundBorderColor() {
		return backgroundBorderColor;
	}

	public void setBackgroundBorderColor(Color backgroundBorderColor) {
		this.backgroundBorderColor = backgroundBorderColor;
		Platform.runLater(new Runnable(){
			public void run() {
				backgroundCover.setStroke(backgroundBorderColor);
				if(backgroundCover.getParent()!= null){
					Pane pane = (Pane)backgroundCover.getParent();
					backgroundCover.widthProperty().bind(pane.widthProperty().subtract(getBorderWidth()*1.2));
					backgroundCover.heightProperty().bind(pane.heightProperty().subtract(getBorderWidth()*1.2));
				}
			}
		});
	}

	public boolean isEnableInsert() {
		return enableInsert;
	}

	public void setEnableInsert(boolean enableInsert) {
		this.enableInsert = enableInsert;
	}

	public Rectangle getCover() {
		return backgroundCover;
	}

	public int getBorderWidth() {
		return borderWidth;
	}

	public void setBorderWidth(int borderWidth) {
		this.borderWidth = borderWidth;
	}
	
	@Override
	public void setTextPane(StackPane stackPane) {
		this.textPane = stackPane;
	}

	@Override
	public StackPane getTextPane() {
		return this.textPane;
	}
}
