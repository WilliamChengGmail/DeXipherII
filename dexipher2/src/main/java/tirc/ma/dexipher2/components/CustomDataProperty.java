package tirc.ma.dexipher2.components;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;

import org.controlsfx.control.PropertySheet.Item;
import org.controlsfx.property.editor.AbstractPropertyEditor;
import org.controlsfx.property.editor.PropertyEditor;

import javafx.beans.value.ObservableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.Label;
import tirc.ma.dexipher2.I18N;

public class CustomDataProperty {
    private Map<String, Object> customDataMap = new LinkedHashMap<>();
    
    public void clear() {
        customDataMap.clear();
    }

    public void put(String key, String value) {
    	customDataMap.put(key, value);    	
    }
    
    public ObservableList<Item>  getItems() {
        ObservableList<Item> list = FXCollections.observableArrayList();
        for (Entry<String, Object> entry : customDataMap.entrySet()) {
                list.add(new SimpleItem(entry.getKey(), entry.getValue()));
        }
        return list;
    }
    
    public static class ReadOnlyEditor implements PropertyEditor<String> {
    	private String item;
    	private Label lb = new Label();
		@Override
		public Node getEditor() {
			return lb;
		}

		@Override
		public String getValue() {
			return item;
		}

		@Override
		public void setValue(String value) {
			item = value;
			lb.setText(item);
		}

    	
    }
    class SimpleItem implements Item {

        private String key;
        private Object value;

        public SimpleItem(String key, Object value) {
            this.key = key;
            this.value = value;
        }

        @Override
        public Class<?> getType() {
            return value.getClass();
        }

        @Override
        public String getCategory() {
            return "";
        }

        @Override
        public String getName() {
            return key;
        }

        @Override
        public String getDescription() {
            return null;
        }

        @Override
        public Object getValue() {
            return value;
        }

        @Override
        public void setValue(Object value) {
            this.value = value;
        }

        @Override
        public Optional<ObservableValue<? extends Object>> getObservableValue() {
            return Optional.empty();
        }
        
        @Override
        public boolean isEditable() {
            return true;
        }
    }
}
