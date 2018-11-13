package tirc.ma.dexipher2.views.wm;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.scene.layout.StackPane;
import tirc.ma.dexipher2.views.UICoordinator.WorkspaceID;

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
		window.getContent().setWorkspace(this);
		window.getContent().onWindowAdded();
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
	
}
