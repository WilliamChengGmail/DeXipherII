package tirc.ma.dexipher2.views.wm;

import javafx.scene.Node;

public interface IChildWindowContent {
	//public void setWorkspace(Workspace workspace);
	public Node getContentNode();
	public void onWindowAdded(Workspace workspace, ChildWindow owner);
	public int onWindowRemoved();
}
