package tirc.ma.dexipher2.views.assay;

import java.util.List;
import java.util.Map;

import tirc.ma.dexipher2.components.plate.SelectedItem;
import tirc.ma.dexipher2.components.plate.WellTypeDesc;

public interface ISelectionState {
	void enter(SelectionContext ctx);
	Map<String, List<SelectedItem>> insert(SelectionContext ctx, List<SelectedItem> items);
	void delete(SelectionContext ctx, List<SelectedItem> deletedItems, List<SelectedItem> plateItems);
	void setType(SelectionContext ctx, WellTypeDesc type);
}
