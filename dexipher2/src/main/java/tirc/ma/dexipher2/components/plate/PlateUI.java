package tirc.ma.dexipher2.components.plate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class PlateUI implements PlateUIInterface {
	
	private Boolean b_leftDown = false;
	private int gridPaneInsect = 10;
	
	public final static int plateRows = 8; // plate上面有幾個row
	public final static int plateCols = 12; // plate上面有幾個col
	public final static int plateTotal = plateRows * plateCols;
	private int gridRows = plateRows + 1;
	private int gridCols = plateCols + 1;

	// for show selection rectangle UI
	private double leftdownX;
	private double leftdownY;
	private Rectangle selectionRect = new Rectangle();

	// for get selection plate pos
	private PlatePos selectionStartPos;
	
	// grid cell root
	private Pane[] gridRoot = new Pane[plateTotal];
	private GridPane grid = null;
	private AnchorPane root = null;
	
	//背景資訊
	private PlateUIWellBg[] wellBg = new PlateUIWellBg[plateTotal];
	
	//前景資訊
	private PlateUIWellFront[] wellFront = new PlateUIWellFront[plateTotal];
	private PlateUITypeListManager typeListManager = new PlateUITypeListManager();	
	
	/**
	 * 儲存目前的選擇
	 */
	private List<Integer> currSelection = new ArrayList<Integer>();
	private SelectionMode selectionMode = SelectionMode.Multi;
	
	private String[] verticalHeaderText;
	private Text[] verticalHeaderTextUI;
	
	private DoubleProperty fontSize = new SimpleDoubleProperty(30);
	private boolean b_autoResizeFont = true;//使用自動縮放字型機制 縮放畫面時速度較慢
	
	private InsertDirection insertDirction = InsertDirection.HorizontalFirst;
	private int currentInsertType = -1;
	private int currentSelectionRepeat = 1;
	
	private Map<Integer, PlateUITypeInfo> typeInfos = new HashMap<Integer, PlateUITypeInfo>();
	
	private List<AnimationItem> animationList = new ArrayList<AnimationItem>();
	private Group animationGroup;
	private Timeline animationTimeLine;
	private int currWellIdxOfAnimationPley = -1;
	
	private PlateUIEventListener listener = null;
	private PlateUIDebugExecutor debug_executor = null;
	
	private double fontsize_with_gridWH_ratio = 70;
	
	private double grid_width, grid_height;

	public PlateUI() {}	

	@Override
	public AnchorPane initUI() {
		initSelectionRect();

		grid = new GridPane();
		//grid.setStyle("-fx-background-color:white");
		grid.setAlignment(Pos.CENTER);
		grid.setHgap(0);
		grid.setVgap(0);
		grid.setPadding(new Insets(0, gridPaneInsect, gridPaneInsect, 0));
		//grid.setGridLinesVisible(true); // for debug only

		root = buildRootAndSetGrid(grid);

		setAllColumnTheSameWidth(grid, gridCols);
		setAllRowTheSameHeight(grid, gridRows);

		registerMousePressedEvent();
		registerMouseDraggedEvent();
		registerMouseReleasedEvent();		

		installGridBackgroundImgAndText(grid);
		
		if(b_autoResizeFont){
			//bind font size
			fontSize.bind(grid.widthProperty().add(grid.heightProperty()).divide(fontsize_with_gridWH_ratio));
			
			gridBindFontSize(grid);
			
			//Jim: 20180423, remember grid size
			grid.heightProperty().addListener((obs, oldVal, newVal) -> { 
				grid_height = (double) newVal;
			});
			grid.widthProperty().addListener((obs, oldVal, newVal) -> { 
				grid_width = (double) newVal;
			});
		}
		return root;
	}
	
	private void registerMousePressedEvent(){
		grid.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
			if(selectionMode == SelectionMode.NoSelection) return;
			
			if (e.isPrimaryButtonDown()) {
				b_leftDown = true;
				selectionStartPos = getRowCol(grid, e.getX(), e.getY());
				System.out.println(" <== Start Mouse Primary Event ==> StartPos:" + selectionStartPos);
				
				if(selectionMode == SelectionMode.Multi)
					startSelectionRect(root, e.getX(), e.getY());
				
//				if(debug_executor == null){
//					cancelSelection();					
//				}else {
//					if(selectionStartPos.col != 0)
//						cancelSelection();
//				}
			}
		});
	}
	
	private void registerMouseDraggedEvent(){
		if(selectionMode == SelectionMode.NoSelection) return;
		
		grid.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
			if (b_leftDown) {
				// System.out.println(e.getSceneX() + "," + e.getSceneY());
				if(selectionMode == SelectionMode.Multi)
					updateSelectionRect(root, e.getX(), e.getY());
			}
		});
	}
	
	private void registerMouseReleasedEvent(){
		if(selectionMode == SelectionMode.NoSelection) return;
		
		grid.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
			if (b_leftDown) {
				b_leftDown = false;
				PlatePos endPos = getRowCol(grid, e.getX(), e.getY());
				System.out.println(" Mouse Primary Up, EndPos:" + endPos);
				// only for debug
				if(debug_executor != null){
					debug_executor.onValidMouseReleasedEvent(endPos);
				}
				removeSelectionRect(root);
				if(selectionMode == SelectionMode.Multi){
					processMultiModePrimaryUp(grid, selectionStartPos, endPos);
				}else{ // Single mode
					if(endPos.equals(selectionStartPos)){
						processSingleModePrimaryUp(grid);
					}else{
						System.out.println("cancel");
					}
				}
				System.out.println(" *== End Mouse Primary Event ==> ");
			}
		});
	}
	
	private void processMultiModePrimaryUp(GridPane grid, PlatePos startPos, PlatePos endPos){
		List<PlatePos> selectionPos = caculateSelection(startPos, endPos);
		List<Integer> idxsInsideRectangle = new ArrayList<Integer>();
		boolean b_selectionMode = false;
		for(PlatePos pos:selectionPos){
			int idx = convertGridPosToIdx(pos);
			if(idx >= 0 && idx <= plateTotal){
				idxsInsideRectangle.add(idx);
				if(typeListManager.getInsertedItemByWellIdx(idx) != null)
					b_selectionMode = true;
			}
		}
		if(idxsInsideRectangle.size()>0){
			if(b_selectionMode){
				System.out.println("multi selection mode");
				for(Integer i:idxsInsideRectangle){
					toggleSelection(i);
				}
				triggerOnSelectionEvent();
			}else{
				if(currSelection.size() == 0){
					System.out.println("multi insert mode");
					List<Integer> listForListener = new ArrayList<Integer>();
					for(Integer i:idxsInsideRectangle){
						if(insert(i, currentInsertType))
							listForListener.add(i);
					}
					gridBindFontSize(grid);
					triggerOnInsertEvent(listForListener);
				}else{
					cancelSelection();
				}
			}
		}else{
			cancelSelection();
		}
	}
	
	private void processSingleModePrimaryUp(GridPane grid){
		int idx = convertGridPosToIdx(selectionStartPos);
		if(idx >= 0 && idx <= plateTotal){
			// 決定是否目前的well裡面有沒有insert過東西了
			if(typeListManager.getInsertedItemByWellIdx(idx) == null){ 
				if(currSelection.size() == 0){
					//沒選到東西的話就是insert模式
					System.out.println("single insert mode");
					if(insertAndBindSize(idx, currentInsertType)){
						triggerOnInsertEvent(idx);
					}
				}else{
					cancelSelection();
				}
			}else{
				//有選到東西的話變成選擇模式
				System.out.println("single selection mode");
				cancelSelection();
				toggleSelection(idx);
				triggerOnSelectionEvent();
			}
		}else{
			cancelSelection();
		}
	}
	
	public void addSelection(int idx){
		System.out.println("addSelection: " + idx);
		if(selectionMode == SelectionMode.Multi){
			toggleSelection(idx);
		}else if(selectionMode == SelectionMode.Single){
			cancelSelection();
			toggleSelection(idx);
		}
	}
	
	private boolean insert(int idx, int insertType){
		if(wellFront[idx] != null){
			System.out.println("The well has been inserted: " + idx);
			return false;
		}
		PlateUITypeInfo typeInfo = typeInfos.get(insertType);
		if(typeInfo == null){
			System.out.println("not support insertType: " + insertType);
			return false;
		}
		System.out.println("insert: " + idx);
		if(wellBg[idx].isEnableInsert()){
			//Node node = getNodeByRowColumnIndex(endPos, grid);
			Pane pane = gridRoot[idx];
			SelectedItem item = typeListManager.increase(currentInsertType, currentSelectionRepeat, idx, typeInfo.limit);
			if(item == null)
				return false;
			wellFront[idx] = new PlateUIWellFront(typeInfo.text + item.sequenceIdx, typeInfo.img);
			addPlateUIWellBaseToPane(pane, wellFront[idx]);
			return true;
		}else{
			System.out.println("This well(" + idx + ")'s isEnableInsert flag is false");
			return false;
		}
	}
	
	private void toggleSelection(int idx){
		if(typeListManager.getInsertedItemByWellIdx(idx) != null){
			if(currSelection.contains((Integer)idx)){
				wellFront[idx].hideSelectionHighLight();
				currSelection.remove((Integer)idx);
			}else{
				wellFront[idx].showSelectionHighLight();
				currSelection.add(idx);
			}
		}
	}
	
	public void cancelSelection(){
		if(currSelection.size()>0){
			for(Integer i:currSelection){
				wellFront[i].hideSelectionHighLight();
			}
			currSelection.clear();
			triggerOnCleanSelectionEvent();
		}
	}
	
	/**此bind，是在bind text後一定要再bind一次，不然縮放的時候會產生異常
	 * @param grid
	 */
	private void gridBindFontSize(GridPane grid){
		//下面這個bind，是在bind text後一定要再bind一次，不然縮放的時候會產生異常
		if(b_autoResizeFont){
			grid.styleProperty().unbind();
			grid.styleProperty().bind(Bindings.concat("-fx-font-family:Tahoma; -fx-font-size: ", fontSize.asString()));
		}
	}
	
	public int convertGridPosToIdx(PlatePos gridPos){
		if(gridPos.row < 1 || gridPos.row > plateRows) return -1;
		if(gridPos.col < 1 || gridPos.col > plateCols) return -1;
		return (gridPos.col-1) + (gridPos.row-1)*plateCols;
	}
	
	private void setAllColumnTheSameWidth(GridPane grid, int total) {
		for (int i = 0; i < total; i++) {
			ColumnConstraints colConstraint = new ColumnConstraints();
			colConstraint.setPercentWidth(100);
			grid.getColumnConstraints().add(colConstraint);
		}
	}

	private void setAllRowTheSameHeight(GridPane grid, int total) {
		for (int i = 0; i < total; i++) {
			RowConstraints rowConstraint = new RowConstraints();
			rowConstraint.setPercentHeight(100);
			grid.getRowConstraints().add(rowConstraint);
		}
	}

	private AnchorPane buildRootAndSetGrid(GridPane grid) {
		AnchorPane root = new AnchorPane();
		// root.setMaxWidth(Double.MAX_VALUE);
		// root.setMaxHeight(Double.MAX_VALUE);
		// root.setPrefHeight(Double.MAX_VALUE);
		// root.setPrefWidth(Double.MAX_VALUE);
		root.setBackground(new Background(new BackgroundFill(new Color(0.9,0.9,0.9,1), CornerRadii.EMPTY, Insets.EMPTY)));
		root.getChildren().addAll(grid);
		AnchorPane.setBottomAnchor(grid, 0.0);
		AnchorPane.setRightAnchor(grid, 0.0);
		AnchorPane.setLeftAnchor(grid, 0.0);
		AnchorPane.setTopAnchor(grid, 0.0);
		return root;
	}

	private Node getNodeByRowColumnIndex(PlatePos pos, GridPane gridPane) {
		int row = pos.row; 
		int column = pos.col;
		Node result = null;
		ObservableList<Node> childrens = gridPane.getChildren();

		for (Node node : childrens) {
			if (GridPane.getRowIndex(node) != null && GridPane.getColumnIndex(node) != null) {
				if (row == GridPane.getRowIndex(node) && column == GridPane.getColumnIndex(node)) {
					result = node;
					break;
				}
			}
		}

		return result;
	}

	private PlatePos getRowCol(GridPane grid, double x, double y) {
		double rowPixel = (grid.getHeight() - gridPaneInsect * 2) / gridRows;
		double colPixel = (grid.getWidth() - gridPaneInsect * 2) / gridCols;
		int colIdx = (int) ((x - gridPaneInsect) / colPixel);
		int rowIdx = (int) ((y - gridPaneInsect) / rowPixel);
		return new PlatePos(rowIdx, colIdx);
	}

	private void initSelectionRect() {
		selectionRect.setFill(new Color(0, 0, 1, 0.2));
		selectionRect.setStroke(Color.BLUE);
	}

	private void startSelectionRect(AnchorPane root, double x, double y) {
		leftdownX = x;
		leftdownY = y;
		selectionRect.setX(leftdownX);
		selectionRect.setY(leftdownY);
		selectionRect.setWidth(1);
		selectionRect.setHeight(1);
		root.getChildren().add(selectionRect);
	}

	private void updateSelectionRect(AnchorPane root, double x, double y) {
		//double width = Math.abs(x - leftdownX);
		//double height = Math.abs(y - leftdownY);
		
		// Jim: 20180423 prevent rect bigger then grid
		
		//selectionRect.setWidth(width);
		//selectionRect.setHeight(height);
		if (x < leftdownX){
			if(x < 0)
				x = 0;
			selectionRect.setX(x);
			double width = Math.abs(x - leftdownX);
			selectionRect.setWidth(width);
		}else{
			if( x >= grid_width)
				x = grid_width-1;
			selectionRect.setX(leftdownX);
			double width = Math.abs(x - leftdownX);
			selectionRect.setWidth(width);
		}
		if (y < leftdownY){
			if( y < 0)
				y = 0;
			selectionRect.setY(y);
			double height = Math.abs(y - leftdownY);
			selectionRect.setHeight(height);
		}else{
			if( y >= grid_height)
				y = grid_height-1;
			selectionRect.setY(leftdownY);
			double height = Math.abs(y - leftdownY);
			selectionRect.setHeight(height);
		}
	}

	private void removeSelectionRect(AnchorPane root) {
		root.getChildren().remove(selectionRect);
	}

	private List<PlatePos> caculateSelection(PlatePos startPos, PlatePos endPos) {
		List<PlatePos> selectionPos = new ArrayList<PlatePos>();
		int minRow = Math.min(startPos.row, endPos.row);
		int maxRow = Math.max(startPos.row, endPos.row);
		int minCol = Math.min(startPos.col, endPos.col);
		int maxCol = Math.max(startPos.col, endPos.col);
		
		if(insertDirction == InsertDirection.HorizontalFirst){
			for (int row = minRow; row <= maxRow; row++) {
				for (int col = minCol; col <= maxCol; col++) {
					selectionPos.add(new PlatePos(row, col));
				}
			}
		}else{
			for (int col = minCol; col <= maxCol; col++) {
				for (int row = minRow; row <= maxRow; row++) {
					selectionPos.add(new PlatePos(row, col));
				}
			}
		}
		return selectionPos;
	}

	private void installGridBackgroundImgAndText(GridPane grid) {
		
		//install top row word
		installHorizontalHeader(grid);
		
		//install left column word
		installVerticalHeader(grid);
		
		int idx = 0;
		for (int row = 1; row <= plateRows; row++) {
			for (int col = 1; col <= plateCols; col++) {
				Pane pane = new Pane();
				grid.add(pane, col, row);
				
				addGridBorderCSSClass(pane, row, col);
				
				addPlateUIWellBaseToPane(pane, wellBg[idx]);
				gridRoot[idx] = pane;
				idx++;
			}
		}
	}
	
	private void installHorizontalHeader(GridPane grid){
		for(int col = 1;col<=plateCols;col++){
			VBox vbox = new VBox();
			grid.add(vbox, col, 0);
			
			Text title = new Text(Integer.toString(col));
			//title.setStroke(Color.BLUE);
			title.setFill(Color.BLUE);
			if(b_autoResizeFont){
				//title.setFont(Font.font("Tahoma"));
				title.styleProperty().bind(Bindings.concat("-fx-font-family:Tahoma; -fx-font-size: ", fontSize.asString()));
			}else
				title.setFont(Font.font("Tahoma", FontWeight.NORMAL, fontSize.get()));
			vbox.getChildren().add(title);
			vbox.setAlignment(Pos.CENTER);
		}
	}
	
	private void initVerticalHeaderContent(){
		verticalHeaderText = new String[plateRows];
		verticalHeaderText[0] = "A";
		int charValue = verticalHeaderText[0].charAt(0);
		for(int i = 1;i<plateRows;i++){
			verticalHeaderText[i] = String.valueOf((char)(charValue + i));
		}
		verticalHeaderTextUI = new Text[plateRows];
	}
	
	private void installVerticalHeader(GridPane grid){
		initVerticalHeaderContent();
		for(int row = 1;row<=plateRows;row++){
			VBox vbox = new VBox();
			grid.add(vbox, 0, row);
			
			Text title = new Text(verticalHeaderText[row-1]);
			//title.setStroke(Color.ORANGE);
			title.setFill(Color.ORANGE);
			if(b_autoResizeFont){
				//title.setFont(Font.font("Tahoma"));
				title.styleProperty().bind(Bindings.concat("-fx-font-family:Tahoma; -fx-font-size: ", fontSize.asString()));
			}else
				title.setFont(Font.font("Tahoma", FontWeight.NORMAL, fontSize.get()));
			vbox.getChildren().add(title);
			verticalHeaderTextUI[row-1] = title;
			vbox.setAlignment(Pos.CENTER);
		}
	}
	
	private void addGridBorderCSSClass(Pane pane, int row, int col){
		pane.getStyleClass().add("plate-grid-cell");
		if (col == 1)
            pane.getStyleClass().add("first-column");
        if (row == 1)
            pane.getStyleClass().add("first-row");
	}
	
	private void addPlateUIWellBaseToPane(Pane pane, PlateUIWellBase base){
		addImageToPane(pane, base.getImageView());
		addStackPaneAndText(pane, base);
	}
	
	private void removePlateUIWellBaseFromPane(Pane pane, PlateUIWellBase base){
		removeImageFromPane(pane, base.getImageView());
		if(base instanceof PlateUIWellFront){
			PlateUIWellFront wf = (PlateUIWellFront)base;
			if(wf.getSuperFront() != null)
				removeImageFromPane(pane, wf.getSuperFront());
		}
		removeStackPaneAndText(pane, base);
	}
	
	private void addImageToPane(Pane pane, ImageView imageView){
		imageView.fitWidthProperty().bind(pane.widthProperty().subtract(4)); 
		imageView.fitHeightProperty().bind(pane.heightProperty().subtract(4));
		imageView.translateXProperty()
			.bind(pane.widthProperty().subtract(imageView.fitWidthProperty())
					.divide(2));
		imageView.translateYProperty()
			.bind(pane.heightProperty().subtract(imageView.fitHeightProperty())
					.divide(2));
		pane.getChildren().add(imageView);
	}
	
	private void removeImageFromPane(Pane pane, ImageView imageView){
		pane.getChildren().remove(imageView);
	}
	
	private void addStackPaneAndText(Pane pane, PlateUIWellBase wellInfo){
		StackPane stackPane = new StackPane();
		stackPane.prefWidthProperty().bind(pane.widthProperty());
		stackPane.prefHeightProperty().bind(pane.heightProperty());
		
		//add text
		Text title = new Text(wellInfo.getText());
		//title.setStroke(Color.BLACK);
		title.setFill(Color.BLACK);
		if(b_autoResizeFont){
			//title.setFont(Font.font("Tahoma"));
			title.styleProperty().bind(Bindings.concat("-fx-font-family:Tahoma; -fx-font-size: ", fontSize.asString()));
		}else
			title.setFont(Font.font("Tahoma", FontWeight.NORMAL, fontSize.get()));
		
		StackPane.setAlignment(title, Pos.CENTER);
		stackPane.getChildren().add(title);
		
		pane.getChildren().add(stackPane);
		wellInfo.setTextPane(stackPane);
		
		//add bg cover
		wellInfo.getCover().widthProperty().bind(pane.widthProperty());
		wellInfo.getCover().heightProperty().bind(pane.heightProperty());
		pane.getChildren().add(wellInfo.getCover());
	}
	
	private void removeStackPaneAndText(Pane pane, PlateUIWellBase wellInfo){
		pane.getChildren().remove(wellInfo.getTextPane());
		pane.getChildren().remove(wellInfo.getCover());
	}
	
	private void removeAllOnTop( Pane cellPane ){
		ObservableList<Node> childrens = cellPane.getChildren();
		for (int i = 0;i<childrens.size();i++) {
			Node cellNode = childrens.get(i);
			System.out.println(cellNode + "," +childrens.size());
			childrens.remove(cellNode);
			i--;
		}
	}
	
	// interface
	/** 設定是否自動隨視窗大小縮放字型，僅在init前設定有效
	 * @param autoResizeFont true or false
	 */
	public void setAutoResizeFont(boolean autoResizeFont){
		this.b_autoResizeFont = autoResizeFont;
	}
	
	/**設定字型大小，僅在init前設定有效
	 * @param size
	 */
	public void setFontSize(double size){
		this.fontSize = new SimpleDoubleProperty(size);
	}
	
	@Override
	public void setEventListener(PlateUIEventListener listener){
		this.listener = listener;
	}
	
	public void setDebugExecutor(PlateUIDebugExecutor executor){
		this.debug_executor = executor;
		if(executor != null){
			for(int i = 0; i<verticalHeaderTextUI.length; i++){
				verticalHeaderTextUI[i].setText(executor.getFunctionName(i));
			}
		}
	}
	
	@Override
	public void setBackgroundIcon(int idx, Image img, String text, boolean enableInsert) {
		if (img == null)
			System.out.println("Error! setDefaultIcon is null!");
		if(gridRoot[idx] == null){
			wellBg[idx] = new PlateUIWellBg(text, img, enableInsert, 0);
		}else{
			Pane pane = gridRoot[idx];
			PlateUIWellBg oldWellBg = wellBg[idx];
			wellBg[idx] = new PlateUIWellBg(text, img, enableInsert, 0);
			removePlateUIWellBaseFromPane(pane, oldWellBg);
			addPlateUIWellBaseToPane(pane, wellBg[idx]);
			gridBindFontSize(grid);
		}
	}

	@Override
	public void setBackgroundOpacity(int idx, double percent) {
		wellBg[idx].setBackgroundOpacity(percent);
	}

	@Override
	public void setBackgroundBorderColor(int idx, Color color) {
		wellBg[idx].setBackgroundBorderColor(color);
	}

	@Override
	public void setTypeInfo(int type, PlateUITypeInfo typeInfo) {
		typeInfos.put(type, typeInfo);
	}
	
	@Override
	public void setTypeLimit(int type, int limit) {
		PlateUITypeInfo typeInfo = typeInfos.get(type);
		if(typeInfo != null){
			typeInfo.limit = limit;
		}
	}
	
	@Override
	public void cancelTypeLimit(int type){
		PlateUITypeInfo typeInfo = typeInfos.get(type);
		if(typeInfo != null){
			typeInfo.limit = PlateUITypeListManager.TYPE_NO_LIMIT;
		}
	}

	@Override
	public void setupAnimation(int durationMillis, Image img) {
		animationList.add(new AnimationItem(durationMillis, img));
	}

	@Override
	public void buildAnimation() {
		animationGroup = new Group(animationList.get(0).imgView);
		animationGroup.setTranslateX(0);
		animationGroup.setTranslateY(0);
		animationTimeLine = new Timeline();
		animationTimeLine.setCycleCount(Animation.INDEFINITE);
        for(AnimationItem item:animationList){
        	animationTimeLine.getKeyFrames().add(
        		new KeyFrame(Duration.millis(item.durationMillis), 
    				new EventHandler<ActionEvent>(){
			            @Override
			            public void handle(ActionEvent t) {
			            	animationGroup.getChildren().setAll(item.imgView);
			            }
    				}
        		)
        	);
        }
	}

	@Override
	public void startAnimation(int wellIdx) {
		if(currWellIdxOfAnimationPley != -1)
			stopAnimation();
		currWellIdxOfAnimationPley = wellIdx;
		gridRoot[wellIdx].getChildren().add(animationGroup);
		animationTimeLine.playFromStart();
		for(AnimationItem item:animationList){
			item.imgView.fitWidthProperty().bind(gridRoot[wellIdx].widthProperty()); 
			item.imgView.fitHeightProperty().bind(gridRoot[wellIdx].heightProperty());
		}
	}

	@Override
	public void stopAnimation() {
		if(currWellIdxOfAnimationPley != -1){
			gridRoot[currWellIdxOfAnimationPley].getChildren().remove(animationGroup);
			animationTimeLine.stop();
			for(AnimationItem item:animationList){
				item.imgView.fitWidthProperty().unbind(); 
				item.imgView.fitHeightProperty().unbind();
			}
			currWellIdxOfAnimationPley = -1;
		}
		
	}

	@Override
	public void setSelectionRepeatNumber(int number) {
		this.currentSelectionRepeat = number;
	}

	@Override
	public void setInsertType(int type) {
		this.currentInsertType = type;
	}
	
	public int getInsertType(){
		return this.currentInsertType;
	}

	@Override
	public List<SelectedItem> getInsertedItemByType(int type){
		return typeListManager.getInsertedItemByType(type);
	}
	
	@Override
	public SelectedItem[] getInsertedItemByWellSequence(){
		return typeListManager.getInsertedItemByWellSequence();
	}
	
	@Override
	public SelectedItem getInsertedItemByWellIdx(int wellIdx){
		return typeListManager.getInsertedItemByWellIdx(wellIdx);
	}
	
	@Override
	public void setSelectionMode(SelectionMode mode) {
		selectionMode = mode;
	}

	@Override
	public void setInsertDirection(InsertDirection dir) {
		insertDirction = dir;
	}

	@Override
	public boolean deleteCurrSelection() {
		System.out.println("currSelection:" + currSelection);
		if(currSelection.size() > 0){
			deleteByWellIdx(currSelection);
			return true;
		}
		return false;
	}
	
	@Override
	public boolean deleteCurrSelectionPlusSameID() {
		System.out.println("deleteCurrSelectionPlusSameID currSelection:" + currSelection);
		if(currSelection.size() > 0){
			List<Integer> tmpSelection = new ArrayList<Integer>(currSelection);
			List<SelectedItem> siList = typeListManager.getInsertedItemByListOfWellIdx(tmpSelection);
			Set<Integer> needDeleteSet = new HashSet<Integer>();
			for(SelectedItem si:siList) {
				if(!needDeleteSet.contains(si.wellIdx)) {
					System.out.println(String.format("typeListManager.getInsertedItemByTypeAndSequenceIdx(%d, %d)", si.type, si.sequenceIdx ));
					List<SelectedItem> sameTypeAndSequenceList = typeListManager.getInsertedItemByTypeAndSequenceIdx(si.type, si.sequenceIdx);
					for(SelectedItem si2:sameTypeAndSequenceList) {
						needDeleteSet.add(si2.wellIdx);
					}
				}
			}
			System.out.println("need delte item set:" + needDeleteSet);
			deleteByWellIdx(new ArrayList(needDeleteSet));
			//fix #568 - 選擇well位置時，隨機出現無法更換well type或重複數的問題依然存在
			//typeListManager.clearLastRepeatNumber();// Jim 20191113: 加入刪除同號碼時，重置上次選擇號碼為最大值，讓下次加入的無條件加1
			//Jim 20191212: last repeat number 改為與 type 綁定
			return true;
		}
		return false;
	}
	
	private boolean deleteByWellIdx(List<Integer> idxs) {
		for(Integer i:idxs){
			System.out.println("remove step 1 idx:" +i);
			//先把UI從Pane上移除
			removePlateUIWellBaseFromPane(gridRoot[i], wellFront[i]);
			wellFront[i] = null;			
		}
		
		List<Integer> tmpSelection = new ArrayList<Integer>(idxs);
		
		//移除目前選擇
		currSelection.clear();
		
		List<SelectedItem> getDeleteItems = typeListManager.getInsertedItemByListOfWellIdx(tmpSelection);
		
		//移除selectedItem
		typeListManager.removeByWellIdx(tmpSelection);
		
		triggerOnDeleteEvent(getDeleteItems);
		
		triggerOnCleanSelectionEvent();
		return true;
	}
	
	@Override
	public boolean deleteAll() {
		boolean b_clean_selection = false;
		if(currSelection.size() > 0)
			b_clean_selection = true;
		List<SelectedItem> listForListener = new ArrayList<SelectedItem>();
		for(int i = 0; i < plateTotal; i++){
			SelectedItem si = typeListManager.getInsertedItemByWellIdx(i);
			if( si != null && deleteByWellIdxNoEvent(i))
				listForListener.add(si);
		}
		triggerOnDeleteEvent(listForListener);
		if(b_clean_selection)
			triggerOnCleanSelectionEvent();
		return true;
	}
	
	private boolean deleteByWellIdxNoEvent(int wellIdx){
		if(wellFront[wellIdx] != null){
			removePlateUIWellBaseFromPane(gridRoot[wellIdx], wellFront[wellIdx]);
			wellFront[wellIdx] = null;	
			typeListManager.removeByWellIdx(wellIdx);
			currSelection.remove((Integer)wellIdx);
			return true;
		}
		return false;
	}
	
	@Override
	public boolean deleteByWellIdx(int wellIdx){
		SelectedItem si = typeListManager.getInsertedItemByWellIdx(wellIdx);
		if(si != null && deleteByWellIdxNoEvent(wellIdx)){
			List<SelectedItem> sis = new ArrayList<SelectedItem>();
			triggerOnDeleteEvent(sis);
			return true;
		}
		return false;
		
	}

	@Override
	public boolean insertAndBindSize(int wellIdx, int insertType) {
		if(insert(wellIdx, insertType)){
			gridBindFontSize(grid);
			return true;
		}else 
			return false;
	}
	
	// listener
	private void triggerOnCleanSelectionEvent(){
		if(listener != null)
			listener.onCleanSelection();
	}
	
	private void triggerOnSelectionEvent(){
		if(currSelection.size() > 0){
			List<SelectedItem> sis = new ArrayList<SelectedItem>();
			for(Integer i:currSelection){
				sis.add(typeListManager.getInsertedItemByWellIdx(i));
			}
			if(listener != null)
				listener.onSelection(sis);
		}
	}
	
	private void triggerOnDeleteEvent(List<SelectedItem> sis){
		if(sis == null || sis.size() == 0)
			return;
		if(listener != null)
			listener.onDelete(sis);
	}
	
	private void triggerOnInsertEvent(int idx){
		List<Integer> forEventListener = new ArrayList<Integer>();
		forEventListener.add(idx);
		triggerOnInsertEvent(forEventListener);
	}
	
	
	private void triggerOnInsertEvent(List<Integer> idxs){
		if(idxs == null || idxs.size() == 0)
			return;
		List<SelectedItem> forEventListener = new ArrayList<SelectedItem>();
		for(Integer idx:idxs){
			forEventListener.add(typeListManager.getInsertedItemByWellIdx(idx));
		}
		if(listener != null)
			listener.onInsert(forEventListener);
	}

	@Override
	public void reloadSelectedItem(List<SelectedItem> list) {
		// remove all in plate
		for(int i = 0; i < plateTotal; i++){
			deleteByWellIdxNoEvent(i);
		}
		// reload data structure
		typeListManager.reloadSelectedItem(list);
		
		// show ui
		insertForReload(list);
	}
	
	private boolean insertForReload(List<SelectedItem> list){
		for(SelectedItem si: list){
			if(wellFront[si.wellIdx] != null){
				System.out.println("The well has been inserted: " + si.wellIdx);
				return false;
			}
			PlateUITypeInfo typeInfo = typeInfos.get(si.type);
			if(typeInfo == null){
				System.out.println("not support insertType: " + si.type);
				return false;
			}
			System.out.println("reload insert: " + si);
			if(wellBg[si.wellIdx].isEnableInsert()){
				//Node node = getNodeByRowColumnIndex(endPos, grid);
				Pane pane = gridRoot[si.wellIdx];
				wellFront[si.wellIdx] = new PlateUIWellFront(typeInfo.text + si.sequenceIdx, typeInfo.img);
				addPlateUIWellBaseToPane(pane, wellFront[si.wellIdx]);
			}else{
				System.out.println("This well(" + si.wellIdx + ")'s isEnableInsert flag is false");
				return false;
			}
		}
		gridBindFontSize(grid);
		return true;
	}
	
	public void setSuperFront(int wellIdx, Image image){
		if(wellFront[wellIdx] == null){
			System.err.println("This well(" + wellIdx + ") is null!");
			return;
		}
		if(wellFront[wellIdx].getSuperFront() == null){
			wellFront[wellIdx].setSuperFront(image);
			//add to pane
			Pane pane = gridRoot[wellIdx];
			addImageToPane(pane, wellFront[wellIdx].getSuperFront());
		}else{
			wellFront[wellIdx].setSuperFront(image);
		}
	}
	
	public void removeSuperFront(int wellIdx){
		if(wellFront[wellIdx] == null){
			System.err.println("This well(" + wellIdx + ") is null!");
			return;
		}
		if(wellFront[wellIdx].getSuperFront() == null){
			System.err.println("This well(" + wellIdx + ")'s super front view is null!");
		} else {
			Pane pane = gridRoot[wellIdx];
			removeImageFromPane(pane, wellFront[wellIdx].getSuperFront());
		}
	}
	
	public void changeFrontViewImage(int wellIdx, Image image){
		if(wellFront[wellIdx] == null){
			System.err.println("This well(" + wellIdx + ") is null!");
			return;
		}
		wellFront[wellIdx].changeFrontImage(image);
	}
	
	// show listener event example
//	stackPane.prefWidthProperty().addListener(
//    (ObservableValue<? extends Number> observable, Number oldValue, Number newValue) -> {
//      System.out.println("stackPane_" + System.currentTimeMillis() + "  " + stackPane.getPrefWidth());
//    });
//
//	pane.widthProperty().addListener(
//    (ObservableValue<? extends Number> observable, Number oldValue, Number newValue) -> {
//      System.out.println("pane_" + System.currentTimeMillis() + "  " + pane.getWidth());
//    });
//	stackPane.setBackground(new Background(new BackgroundFill(Color.BLUE, CornerRadii.EMPTY, Insets.EMPTY)));
	
	// listen style property example
//	if(wellInfo.getText().equals("S1")){
//		title.styleProperty().addListener(new ChangeListener(){
//			public void changed(ObservableValue arg0, Object arg1, Object arg2) {
//				System.out.println(arg0 + "," + arg1 + "," + arg2);
//			}
//		});
//	}
	
	// add listener example
//	fontSize.addListener(
//        (ObservableValue<? extends Number> observable, Number oldValue, Number newValue) -> {
//          System.out.println("fontSize;" + oldValue + "," + newValue);
//        });
	
//	grid.widthProperty().addListener( event -> {
//		grid.setStyle("-fx-font-size: " + (grid.getWidth() + grid.getHeight())/50);
//	});
	
	// list nodes on top of node example
//	Node node = getNodeByRowColumnIndex(1, 1, grid);
//	// System.out.println(node);
//	if(node instanceof Pane){
//		Pane cellPane = (Pane)node;
//		
//		ObservableList<Node> childrens = cellPane.getChildren();
//		ImageView needChangeImgView = null;
//		for (Node cellNode : childrens) {
//			if(cellNode instanceof ImageView){
//				needChangeImgView = (ImageView)cellNode;
//			}
//			System.out.println(cellNode);
//		}
//		childrens.remove(needChangeImgView);
//	}
}
