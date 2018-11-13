package tirc.ma.dexipher2.components.plate;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class PlateUIWellFront implements PlateUIWellBase{
	private String text;
	private ImageView frontView;
	private Rectangle selectedRect = new Rectangle();
	private int borderWidth = 2;
	private StackPane textPane;
	private ImageView superFrontView = null;

	public PlateUIWellFront(String text, Image img){
		this.text = text;
		this.frontView = new ImageView(img);
		this.selectedRect.setFill(new Color(0,0,0,0));
		selectedRect.setX(borderWidth/2.0);
		selectedRect.setY(borderWidth/2.0);
	}
	
	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public ImageView getImageView() {
		return frontView;
	}
	
	public void changeFrontImage(Image img){
		frontView.setImage(img);
	}
	
	public Rectangle getCover(){
		return selectedRect;
	}
	
	public void showSelectionHighLight() {
		Platform.runLater(new Runnable(){
			public void run() {
				selectedRect.setStroke(Color.RED);
				if(selectedRect.getParent()!= null){
					Pane pane = (Pane)selectedRect.getParent();
					selectedRect.widthProperty().bind(pane.widthProperty().subtract(borderWidth*1.5));
					selectedRect.heightProperty().bind(pane.heightProperty().subtract(borderWidth*1.5));
				}
			}
		});
	}
	
	public void hideSelectionHighLight() {
		Platform.runLater(new Runnable(){
			public void run() {
				selectedRect.setStroke(new Color(0,0,0,0));
			}
		});
	}

	@Override
	public void setTextPane(StackPane stackPane) {
		this.textPane = stackPane;
	}

	@Override
	public StackPane getTextPane() {
		return this.textPane;
	}
	
	public void setSuperFront(Image image){
		this.superFrontView = new ImageView(image);
	}
	
	public ImageView getSuperFront(){
		return this.superFrontView;
	}
}
