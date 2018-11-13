package tirc.ma.dexipher2.components.plate;

import java.util.List;

public interface PlateUIEventListener {
	public void onInsert(List<SelectedItem> items);
	public void onDelete(List<SelectedItem> items);
	public void onCleanSelection();
	public void onSelection(List<SelectedItem> items);
}
