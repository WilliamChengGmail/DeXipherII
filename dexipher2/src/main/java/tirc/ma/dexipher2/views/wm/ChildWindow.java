package tirc.ma.dexipher2.views.wm;

import java.util.HashMap;
import java.util.Map;

import com.jfoenix.controls.JFXButton;

import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.SVGIcons;

public class ChildWindow extends StackPane {
	
	public enum MarginRule {
		TOP,
		TOP_PERCENT,
		RIGHT,
		RIGHT_PERCENT,
		BOTTOM,
		BOTTOM_PERCENT,
		LEFT,
		LEFT_PERCENT,
		WIDTH_HEIGHT_RATIO,
		MAX_WIDTH,
		MAX_HEIGHT
	};
	
	private Pane shadowPane = new Pane();
	private BorderPane mainPane = new BorderPane();
	private AnchorPane titlePane = new AnchorPane();
	private AnchorPane contentPane = new AnchorPane();
	private GridPane titleGrid = new GridPane();
	
	private Label titleLabel = new Label(""); 
	private JFXButton closeButton = new JFXButton("");
	
	private Workspace workspace;
	private IChildWindowContent content;
	
	private Map<MarginRule, Double> marginRules = new HashMap<>();
	
	private IEventListener listener = null;
	
	public ChildWindow(Workspace workspace) {
		super();
		
		this.workspace = workspace;
				
		getChildren().add(shadowPane);
				
		//===============================================
		// main 
		//===============================================
		getChildren().add(mainPane);	

		//===============================================
		// title 
		//===============================================
		titlePane.getChildren().add(titleGrid);
		mainPane.setTop(titlePane);

		titlePane.setPrefHeight(36);
		AnchorPane.setTopAnchor(titleGrid, 5.0);
		AnchorPane.setBottomAnchor(titleGrid, 5.0);
		AnchorPane.setLeftAnchor(titleGrid, 5.0);
		AnchorPane.setRightAnchor(titleGrid, 5.0);
		
		//titleGrid.setGridLinesVisible(true); //test
		
		ColumnConstraints col1 = new ColumnConstraints();
		ColumnConstraints col2 = new ColumnConstraints();
		col1.setPercentWidth(-1);
		col1.setHgrow(Priority.ALWAYS);
		col2.setHgrow(Priority.NEVER);
		titleGrid.getColumnConstraints().addAll(col1, col2);
		// title label
		titleGrid.add(titleLabel, 0, 0);
		// close button
		GridPane.setHalignment(closeButton, HPos.RIGHT);
		titleGrid.add(closeButton, 1, 0);
		
		//===============================================
		// content 
		//===============================================
		mainPane.setCenter(contentPane);
		
		// set css style
		getStyleClass().add("child-window");
		shadowPane.getStyleClass().add("shadow-pane");
		mainPane.getStyleClass().add("main-pane");
		titlePane.getStyleClass().add("title-pane");
		contentPane.getStyleClass().add("content-pane");
		closeButton.setGraphic(SVGIcons.getInstance().get(SVGIcons.Type.Close));
		closeButton.getStyleClass().add("close-button");
		
		
		// register close button
		JavaFxObservable.actionEventsOf(closeButton)
		.subscribe(ae->{
			this.workspace.removeChildWindow(this);
		});
		
		JavaFxObservable.valuesOf(this.widthProperty()) 
		.subscribe(v->resizeMainPane());

		JavaFxObservable.valuesOf(this.heightProperty()) 
		.subscribe(v->resizeMainPane());
		
	}
	
	private void resizeMainPane() {
		
		double w = this.getWidth();
		double h = this.getHeight();
		
		if (w<=0 || h<=0) return;
		
		
		double top = 0;
		double right = 0;
		double bottom = 0;
		double left = 0;
				
		
		Double value = marginRules.get(MarginRule.TOP_PERCENT);
		if (null!=value) {
			top = h * value;
		} else {
			value = marginRules.get(MarginRule.TOP);
			if (null!=value) top = value;
		}

		value = marginRules.get(MarginRule.BOTTOM_PERCENT);
		if (null!=value) {
			bottom = h * value;
		} else {
			value = marginRules.get(MarginRule.BOTTOM);
			if (null!=value) bottom = value;
		}

		
		value = marginRules.get(MarginRule.RIGHT_PERCENT);
		if (null!=value) {
			right = w * value;
		} else {
			value = marginRules.get(MarginRule.RIGHT);
			if (null!=value) right = value;
		}
		
		value = marginRules.get(MarginRule.LEFT_PERCENT);
		if (null!=value) {
			left = w * value;
		} else {
			value = marginRules.get(MarginRule.LEFT);
			if (null!=value) left = value;
		}

		StackPane.setMargin(mainPane, new Insets(top, right, bottom, left));

		double new_w = w-(right+left);
		double new_h = h-(top+bottom);
		
			
		Double max_w = marginRules.get(MarginRule.MAX_WIDTH);
		if (null != max_w && new_w>max_w) {
			new_w = max_w;
			mainPane.setMaxWidth(max_w);
		}
		
		Double max_h = marginRules.get(MarginRule.MAX_HEIGHT);
		if (null != max_h && new_h>max_h) {
			new_h = max_h;
			mainPane.setMaxHeight(max_h);		
		}
		
		Double ratio = marginRules.get(MarginRule.WIDTH_HEIGHT_RATIO);
		if (null != ratio) {
			if (new_w > new_h*ratio) {
				new_w = new_h * ratio;
			} else {
				new_h = new_w / ratio;
			}
			mainPane.setMaxSize(new_w, new_h);
		} 
				

		
			
	}
	
	public Workspace getWorkspace() {
		return this.workspace;
	}
	public Label getTitleLabel() {
		return this.titleLabel;
	}
	
	public Button getCloseButton() {
		return this.closeButton;
	}
	
	public void setMaxSize(double width, double height) {
		this.mainPane.setMaxSize(width, height);
	}
	
	public void setMarginRule(MarginRule rule, double value) {
		this.marginRules.put(rule, value);
	}
	
	public IChildWindowContent getContent() {
		return content;
	}
	public void setContent(IChildWindowContent content) {
		this.content = content;		
		
		Node node = content.getContentNode();
		
		AnchorPane.setTopAnchor(node, 5.0);
		AnchorPane.setBottomAnchor(node, 5.0);
		AnchorPane.setLeftAnchor(node, 5.0);
		AnchorPane.setRightAnchor(node, 5.0);

		contentPane.getChildren().add(node);
		
	}
	
	public void setEventListener(IEventListener listener) {
		this.listener = listener;
	}
	
	public  void sendEvent(Enum<?> event, Object msg) {
		if (null != listener) listener.onNotify(event, msg);
	}
	
	
}
