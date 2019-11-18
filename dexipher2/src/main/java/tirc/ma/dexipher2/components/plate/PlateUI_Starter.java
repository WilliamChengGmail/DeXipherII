package tirc.ma.dexipher2.components.plate;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class PlateUI_Starter extends Application {  
	
	//final static Image DOG_1 =  new Image(PlateUI_Starter.class.getResource("/images/1.png").toString());
    //final static Image DOG_2 =  new Image(PlateUI_Starter.class.getResource("/images/2.png").toString());
    //final static Image DOG_3 =  new Image(PlateUI_Starter.class.getResource("/images/3.png").toString());
    //final static Image DOG_4 =  new Image(PlateUI_Starter.class.getResource("/images/4.png").toString());
    //final static Image DOG_5 =  new Image(PlateUI_Starter.class.getResource("/images/5.png").toString());
    //final static Image DOG_6 =  new Image(PlateUI_Starter.class.getResource("/images/6.png").toString());
    //final static Image DOG_7 =  new Image(PlateUI_Starter.class.getResource("/images/7.png").toString());
    //final static Image DOG_8 =  new Image(PlateUI_Starter.class.getResource("/images/8.png").toString());
    //final static Image DOG_9 =  new Image(PlateUI_Starter.class.getResource("/images/9.png").toString());

    @Override
    public void start(Stage primaryStage) { 
    	
    	PlateUI plateUI = new PlateUI();
    	plateUI.setSelectionMode(SelectionMode.Multi);
    	//plateUI.setInsertDirection(InsertDirection.VerticalFirst);
    	//plateUI.setSelectionRepeatNumber(2);
    	//plateUI.setAutoResizeFont(false);
    	//plateUI.setFontSize(20);
    	
    	//setup bg info
    	Image wellBgImg = new Image(PlateUI_Starter.class.getResource("/images/backgroundTransparent.png").toString());
    	for(int i = 0;i<PlateUI.plateTotal;i++){
    		plateUI.setBackgroundIcon(i, wellBgImg, String.format("%02d", i), true);
    	}
    	//setup front info
    	Image type1Img = new Image(PlateUI_Starter.class.getResource("/images/front1.png").toString());
    	Image type2Img = new Image(PlateUI_Starter.class.getResource("/images/front2.png").toString());
    	plateUI.setTypeInfo(0, new PlateUITypeInfo("S", type1Img));
    	plateUI.setTypeInfo(1, new PlateUITypeInfo("U", type2Img, 3));
    	
    	
    	//initialize ui
    	AnchorPane root = plateUI.initUI();
    	
    	plateUI.setTypeLimit(0, 2);
    	
    	//test before input
    	plateUI.setBackgroundBorderColor(20, new Color(1,1,1,1));
    	plateUI.setBackgroundOpacity(20, 0.8);
    	
    	//test animation
    	//plateUI.setupAnimation( 100, DOG_1);
    	//plateUI.setupAnimation( 200, DOG_2);
    	//plateUI.setupAnimation( 300, DOG_3);
    	//plateUI.setupAnimation( 400, DOG_4);
    	//plateUI.setupAnimation( 500, DOG_5);
    	//plateUI.setupAnimation( 600, DOG_6);
    	//plateUI.setupAnimation( 700, DOG_7);
    	//plateUI.setupAnimation( 800, DOG_8);
    	//plateUI.setupAnimation( 900, DOG_9);
    	//plateUI.buildAnimation();
    	
    	//event listener
    	plateUI.setEventListener(new PlateUIEventListener(){

			public void onInsert(List<SelectedItem> items) {
				System.out.println("Event onInsert:" + items);
			}

			public void onDelete(List<SelectedItem> items) {
				System.out.println("Event onDelete:" + items);
			}

			public void onCleanSelection() {
				System.out.println("Event onCleanSelection");
			}

			public void onSelection(List<SelectedItem> items) {
				System.out.println("Event onSelection:" + items);
			}
    		
    	});
    	
    	//for debug
    	if(true){
	    	plateUI.setDebugExecutor(new PlateUIDebugExecutor(){
	    		
				public void onValidMouseReleasedEvent(PlatePos endPos) {
					debug_function(plateUI, endPos);
				}
				
				public String getFunctionName(int idx) {
					return debug_getFunctionName(idx);
				}
	    	});
    	}

        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add("plateGrid.css");
        primaryStage.setTitle("PlateUI Test");
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // reload test
//        List<SelectedItem> list = new ArrayList<SelectedItem>();
//		list.add(new SelectedItem(0, 20, 3));
//		list.add(new SelectedItem(1, 22, 1));
//		list.add(new SelectedItem(0, 24, 1));
//		list.add(new SelectedItem(1, 28, 3));
//		list.add(new SelectedItem(1, 30, 1));
//		plateUI.reloadSelectedItem(list);
//		
//		plateUI.setSuperFront(20, DOG_1);
    }
    
    private void debug_function(PlateUI plateUI, PlatePos endPos){
		if(endPos.row == 0){
			plateUI.setInsertType(endPos.col-1);
			System.out.println("debug_simulateInsertType:" + plateUI.getInsertType());
		}
		if(endPos.col == 0 && endPos.row == 1){
			//System.out.println("debug_startAnimation");
			//plateUI.startAnimation(30);
			System.out.println("setSelectionRepeatNumber(1)");
			plateUI.setSelectionRepeatNumber(1);
		}
		if(endPos.col == 0 && endPos.row == 2){
			//System.out.println("debug_stopAnimation");
			//plateUI.stopAnimation();
			System.out.println("setSelectionRepeatNumber(2)");
			plateUI.setSelectionRepeatNumber(2);
		}
		if(endPos.col == 0 && endPos.row == 3){
			System.out.println("debug_setInsertDirection:" + InsertDirection.HorizontalFirst.name());
			plateUI.setInsertDirection(InsertDirection.HorizontalFirst);
		}
		if(endPos.col == 0 && endPos.row == 4){
			System.out.println("debug_setInsertDirection"+ InsertDirection.VerticalFirst.name());
			plateUI.setInsertDirection(InsertDirection.VerticalFirst);
		}
		if(endPos.col == 0 && endPos.row == 5){
			System.out.println("debug_setSelectionMode:" + SelectionMode.Single.name());
			plateUI.setSelectionMode(SelectionMode.Single);
		}
		if(endPos.col == 0 && endPos.row == 6){
			System.out.println("debug_setSelectionMode"+ SelectionMode.Multi.name());
			plateUI.setSelectionMode(SelectionMode.Multi);
		}
		if(endPos.col == 0 && endPos.row == 7){
			System.out.println("debug_deleteAll");
			plateUI.deleteAll();
		}
		if(endPos.col == 0 && endPos.row == 8){
			System.out.println("debug_remove");
			//plateUI.deleteCurrSelection();
			plateUI.deleteCurrSelectionPlusSameID();
			//System.out.println("debug_change_background");
			//plateUI.setBackgroundIcon(0, DOG_1, String.format("%02d", 66), true);
		}
//		if(plateUI.getInsertType() == -1){
//			debug_changeBackgroundRect(plateUI, endPos);
//		}
	}
    
    private void debug_changeBackgroundRect(PlateUI plateUI, PlatePos endPos){
		int idx = plateUI.convertGridPosToIdx(endPos);
		if(idx >= 0 && idx <= PlateUI.plateTotal){
			plateUI.setBackgroundOpacity(idx, 0.8);
			plateUI.setBackgroundBorderColor(idx, new Color(1,1,1,1));
		}
	}
    
    private String debug_getFunctionName(int idx){
    	switch(idx){
		case 0:
			return "an1";
		case 1:
			return "an0";
		case 2:
			return "hor";
		case 3:
			return "ver";
		case 4:
			return "sin";
		case 5:
			return "mul";
		case 6:
			return "deA";
		case 7:
			return "deS";
		}
		return null;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
