package tirc.ma.dexipher2.components;

import org.controlsfx.tools.Borders;

import javafx.beans.property.StringProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class TitleBorder extends StackPane {

	private Label titleLabel = new Label();
    private StackPane contentPane = new StackPane();
    private Node content;

    public void setContent(Node content,int alignment_value) {
       content.getStyleClass().add("title-border-content");
               
        if(alignment_value==0)
        	contentPane.setAlignment(Pos.CENTER);
        else
        	contentPane.setAlignment(Pos.CENTER_LEFT);
        
        contentPane.getChildren().add(content);
    }

    public Node getContent() {
        return content;
    }

    public void setTitle(String title) {
    	titleLabel.setText(" " + title + " ");
    }

    public String getTitle() {
        return titleLabel.getText();
    }
    
    public TitleBorder() {
        this.getStyleClass().add("title-border");

        titleLabel.setText("default title");               
        StackPane.setAlignment(titleLabel, Pos.TOP_LEFT);    
        titleLabel.getStyleClass().add("title-border-title");
        
        getChildren().addAll(titleLabel, contentPane);

        /*
    	Node node = Borders.wrap(contentPane)
    			.lineBorder()
    			.title("Test")
    			.buildAll();
    	getChildren().add(node);
    	*/
    	
    }
    
    public StringProperty titleProperty() {
    	return titleLabel.textProperty();
    }
    /*
    public void setTitleAlignment(Pos pos) {
    	 StackPane.setAlignment(titleLabel, pos);
    }
    */
}
