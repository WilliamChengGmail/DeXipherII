package tirc.ma.dexipher2.views.wm;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javafx.beans.binding.StringBinding;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.views.wm.ChildWindow.MarginRule;

public class Workspace {
	
	private StackPane rootPane = new StackPane();
	private List<ChildWindow> childWindows = new ArrayList<>();
	
	public int getChildWindowCount() {
		return childWindows.size();
	}
	public List<ChildWindow> getChildWindows() {
		return childWindows;
	}
	public void addChildWindow(ChildWindow window) {
		childWindows.add(window);
		rootPane.getChildren().add(window);
		//window.getContent().setWorkspace(this);
		window.getContent().onWindowAdded(this, window);
	}
	public void removeChildWindow(ChildWindow window) {
		int ret = window.getContent().onWindowRemoved();
		if (ret>=0) {
			childWindows.remove(window);
			rootPane.getChildren().remove(window);
		}
	}
	public void removeChildWindow(IChildWindowContent content) {
		Optional<ChildWindow> optional = childWindows
		.stream()
		.filter(window->window.getContent()==content)
		.findFirst();
		
		if (optional.isPresent()) {
			removeChildWindow(optional.get());
		}
		
		/*
		childWindows.stream()
		.collect(Collectors.toCollection(LinkedList::new))
		.descendingIterator().forEachRemaining();
		 */
	}
	
	public void removeAllChildWindows() {
		for (int i=childWindows.size()-1; i>=0; i--) {
			removeChildWindow(childWindows.get(i));
		}
	}
	public StackPane getWorkspaceRootPane() {
		return rootPane;
	}
	
	public ChildWindow showChildWindowEx(StringBinding binding, IChildWindowContent content) {
		ChildWindow childWindow = new ChildWindow(this);
		childWindow.getTitleLabel().textProperty().bind(binding);
		childWindow.setContent(content);
		childWindow.setMarginRule(MarginRule.TOP, 10);
		childWindow.setMarginRule(MarginRule.BOTTOM, 10);
		childWindow.setMarginRule(MarginRule.LEFT_PERCENT, 0.1);
		childWindow.setMarginRule(MarginRule.RIGHT_PERCENT, 0.1);
		this.addChildWindow(childWindow);	
		return childWindow;
	}
	
	public ChildWindow showChildWindowEx(StringBinding binding, IChildWindowContent content, double width, double height ) {
		ChildWindow childWindow = new ChildWindow(this);
		childWindow.getTitleLabel().textProperty().bind(binding);
		childWindow.setContent(content);
		childWindow.setMarginRule(MarginRule.MAX_WIDTH, width);
		childWindow.setMarginRule(MarginRule.MAX_HEIGHT, height);
		this.addChildWindow(childWindow);	
		return childWindow;
	}
	
}
