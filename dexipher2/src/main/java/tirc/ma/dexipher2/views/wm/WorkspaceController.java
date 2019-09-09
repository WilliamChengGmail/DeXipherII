package tirc.ma.dexipher2.views.wm;

import java.awt.Insets;
import java.io.IOException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.disposables.Disposable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;

public abstract class WorkspaceController extends Workspace{
	
	private static final Logger logger = LoggerFactory.getLogger(WorkspaceController.class);
	private WorkspaceID workspaceId;
	private Tab	ownerTab = null;  //設定此controller附屬於哪個tab中
	private TabPane childTabPane = new TabPane();
	private Disposable d;
	private boolean  bFirstSelected = false;
	private WorkspaceController parentController;
	
	public void onCreated() {
		logger.debug("{}({}) onCreated", this.getClass().getSimpleName(), this.getWorkspaceId().name());		
	}
	
	public void onFirstSelected() {
		logger.debug("{}({}) onFirstSelected", this.getClass().getSimpleName(), this.getWorkspaceId().name());				
	}
	
	public void onSelected() {
		if (!bFirstSelected) {
			onFirstSelected();
			bFirstSelected = true;
		}
		
		logger.debug("{}({}) onSelected", this.getClass().getSimpleName(), this.getWorkspaceId().name());
		childTabPane.getTabs().forEach(tab->{
			if (tab.isSelected()) {
				WorkspaceController controller = getWorkspaceController(tab);
				if (null!=controller) controller.onSelected();
			}
		});			
	}
	public void onDeselected() {
		logger.debug("{}({}) onDeselected", this.getClass().getSimpleName(), this.getWorkspaceId().name());
		childTabPane.getTabs().forEach(tab->{
			WorkspaceController controller = getWorkspaceController(tab);
			if (null!=controller) controller.onDeselected();
		});		
	}
	public void onClosed() {
		logger.debug("{}({}) onClosed", this.getClass().getSimpleName(), this.getWorkspaceId().name());
		
		if (null != d && !d.isDisposed()) d.dispose(); //fix bugs

		childTabPane.getTabs().forEach(tab->{
			WorkspaceController controller = getWorkspaceController(tab);
			if (null!=controller) controller.onClosed();
		});
	}
	
	public WorkspaceID getWorkspaceId() {
		return workspaceId;
	}
	public void setWorkspaceId(WorkspaceID workspaceId) {
		this.workspaceId = workspaceId;
	}

	public void onReceived(Object data) {
		logger.debug("{}({}) onReceived:{}", this.getClass().getSimpleName(), this.getWorkspaceId().name(),data);		
	}
	
	
	public void initChildTabPane() {
		
		if (getWorkspaceRootPane().getChildren().contains(childTabPane)) return;
		
		childTabPane.getStyleClass().add("custom-tab-pane");
		
		getWorkspaceRootPane().getChildren().add(childTabPane);
				
		d = JavaFxObservable.changesOf(childTabPane.getSelectionModel().selectedItemProperty()) 
			.subscribe(changes->{
				if (null==ownerTab) return;				
				if (!ownerTab.isSelected()) return;				
				Tab oldTab = changes.getOldVal();
				if (null==oldTab) return;
				WorkspaceController controller = getWorkspaceController(oldTab);
				if (null != controller) controller.onDeselected();
				Tab newTab = changes.getNewVal();
				controller = getWorkspaceController(newTab);
				if (null != controller) controller.onSelected();
				
			});
	}	
	public void addChildTab(Tab tab) {
		childTabPane.getTabs().add(tab);
		WorkspaceController childController = getWorkspaceController(tab);
		if (null!=childController) {
			childController.parentController = this;
		}
	}
	
	public WorkspaceController getParentController() {
		return this.parentController;
	}
	
	
	public Tab findChildTab(WorkspaceID wsId) {
		Optional<Tab> result = childTabPane.getTabs().stream()
		.filter(tab->{
			WorkspaceController controller = getWorkspaceController(tab);
			if (null == controller) return false;
			if (controller.getWorkspaceId()==wsId) return true;
			return false;
		})
		.findFirst();
		
		if (result.isPresent()) return result.get();
		return null;
	}

	public static WorkspaceController getWorkspaceController(Tab tab) {
		Node content = tab.getContent();
		if (null!=tab.getContent() && null!=content.getUserData() && 
			content.getUserData() instanceof WorkspaceController) 
		{
			WorkspaceController controller = (WorkspaceController)content.getUserData();
			return controller;
		}
		return null;		
	}

    public static WorkspaceController create(WorkspaceID workspaceId, String fxmlpath) {    	
    	FXMLLoader loader = UICoordinator.getInstance().createFXMLoader(fxmlpath);    	
        if (null != loader) {
        	try {
        		Pane pane = (Pane)loader.load();
        		WorkspaceController controller = loader.<WorkspaceController>getController();
        		//設定WorkspaceId
        		controller.setWorkspaceId(workspaceId);
        		//多增加一個stackpane，當成最底層，為了顯示浮動子視窗
        		controller.getWorkspaceRootPane().getChildren().add(pane);
        		//建立基底StackPane與WorkspaceController的關係
        		controller.getWorkspaceRootPane().setUserData(controller);
        		//呼叫onCreated callback
        		controller.onCreated();
        		return controller;    			
       		} catch (IOException e) {
       			logger.error(e.getMessage(), e);
   			}
       	}  
        return null;
    }
	public Tab getOwnerTab() {
		return ownerTab;
	}
	public void setOwnerTab(Tab ownerTab) {
		this.ownerTab = ownerTab;
	}

}
