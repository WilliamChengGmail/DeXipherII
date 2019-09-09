package tirc.ma.dexipher2.components;

import java.util.ArrayList;
import java.util.List;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

public class PhotoGridPane extends GridPane{

	private int rowNum = 0;
	private int colNum = 0;
	private List<ImageView> imgViewList = new ArrayList<>();
	private List<Label> labelList = new ArrayList<>();
	private List<Observable<MouseEvent>> obImgClickList = new ArrayList<>();
	
	private String labelCssPattern ="-fx-text-fill: #fff; "+ 
									"-fx-font-size: %dpt; "+
									"-fx-font-weight: bold;" +
									"-fx-background-color: rgba(0,0,0,0.6);";
	private VPos labelVPos = VPos.BOTTOM;
	
	public PhotoGridPane() {
		super();
	}
	public void init(int rowNum, int colNum) {
		this.rowNum = rowNum;
		this.colNum = colNum;
						
		int percent = 100/rowNum;
		for (int i=0; i<rowNum; i++) {
	    	RowConstraints constraint = new RowConstraints();
	    	constraint.setPercentHeight(percent);	
	        this.getRowConstraints().add(constraint); 
		}
		percent = 100/colNum;
		for (int i=0; i<colNum; i++) {
	    	ColumnConstraints constraint = new ColumnConstraints();
	    	constraint.setPercentWidth(percent);			
	        this.getColumnConstraints().add(constraint); 
		}
		
		for (int ri=0; ri<rowNum; ri++) {
			for (int ci=0; ci<colNum; ci++) { 
				
		    	Pane pane = new Pane();		    	
		    	add(pane, ci, ri);
		    			    			    	
		    	ImageView imgView = new ImageView();
		    	pane.getChildren().add(imgView);
		    	//imgView.setPreserveRatio(true);
		    			    	
		    	imgView.fitWidthProperty().bind(pane.widthProperty());
		    	imgView.fitHeightProperty().bind(pane.heightProperty());
		    	
		    	Label label = new Label("");
		    	pane.getChildren().add(label);

		    	label.setVisible(false);
		    	label.setStyle(String.format(labelCssPattern, 18));		    	
		    	label.alignmentProperty().set(Pos.CENTER);
		    	
		    	
		    	JavaFxObservable.valuesOf(label.widthProperty())
		    	.subscribe(v->{
		    		//System.out.println("CountLabel width changed...");
		    		resizeLabel(pane, label);
		    	});
		    	
		    	JavaFxObservable.valuesOf(label.heightProperty())
		    	.subscribe(v->{
		    		//System.out.println("CountLabel height changed...");
		    		resizeLabel(pane, label);
		    	});
		    	
		    	JavaFxObservable.valuesOf(pane.widthProperty())
		    	.subscribe(v->{
		    		//System.out.println("CellPane width changed...");
		    		resizeLabel(pane, label);
		    	});
		    	JavaFxObservable.valuesOf(pane.heightProperty())
		    	.subscribe(v->{
		    		//System.out.println("CellPane height changed...");
		    		resizeLabel(pane, label);
		    	});
		    		    
		    	/*
		    	pane.setStyle(
		    			//"-fx-padding: 10;" +
		                "-fx-border-style: solid inside;" +
		                "-fx-border-width: 2;" +
		                //"-fx-border-insets: 5;" +
		                "-fx-border-radius: 5;" +
		                "-fx-border-color: blue;");
		    	*/
		    	int idx = ri*colNum+ci;
		    	imgView.setUserData(new Integer(idx));
		    	label.setUserData(new Integer(idx));
		    	imgViewList.add(imgView);
		    	labelList.add(label);
		    	obImgClickList.add(JavaFxObservable.eventsOf(label, MouseEvent.MOUSE_CLICKED));
		    	obImgClickList.add(JavaFxObservable.eventsOf(imgView, MouseEvent.MOUSE_CLICKED));

			}
		}
	}
	
	public Observable<Integer> observeImageClick() {
		return Observable.merge(obImgClickList)
				.map(event->{
					Node node = (Node)event.getSource();
					int idx = (int)node.getUserData();
					return idx;
					/*
					System.out.println("============?"+idx);					
					ImageView imgView = (ImageView)event.getSource();
					for (int i=0; i<imgViewList.size(); i++) {
						if (imgView==imgViewList.get(i)) return i;
					}
					return -1;
					*/
				});
	}
	
	public void setImage(int idx, Image img) {
		imgViewList.get(idx).setImage(img);
	}
	public void setLable(int idx, String text) {
		labelList.get(idx).setText(text);
		labelList.get(idx).setVisible(true);
	}
	public void setLabelVisible(int idx, boolean b) {
		labelList.get(idx).setVisible(b);
	}
	public void setAllLabel(String text) {
		for (Label label: labelList) {
			label.setText(text);
		}
	}
	
	public void reset() {
		for (ImageView img: imgViewList) {
			img.setImage(null);
		}
		for (Label label: labelList) {
			label.setText("");
			label.setVisible(false);
		}
	}
	public void setValignment(VPos pos) {
		this.labelVPos = pos;
	}
	public void setLabelFont(int size) {
		labelList.forEach(label->{
			label.setStyle(String.format(labelCssPattern, size));			
		});
	}
	
	private void resizeLabel(Pane pane, Label label) {
		double w = pane.getWidth();
		double h = pane.getHeight();		    			
		double lw = label.getWidth();
		double lh = label.getHeight();
		double x = (w - lw)/2;
		double y = h-lh-10;				

		switch(labelVPos) {
		case CENTER:
			y = (h-lh)/2;
			break;
		case TOP:
			y = lh+10;
			break;
		}
		
		
		//System.out.println("resizeCountLable:("+w+","+h+") ("+lw+","+lh+") ("+x+","+y+")");
		label.relocate(x, y);
		
	}
	
	
}
