package tirc.ui.controls;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.model.StyleSpans;
import org.fxmisc.richtext.model.StyleSpansBuilder;
import org.fxmisc.wellbehaved.event.EventPattern;
import org.fxmisc.wellbehaved.event.InputMap;
import org.fxmisc.wellbehaved.event.Nodes;
import org.reactfx.Subscription;

import javafx.event.Event;
import javafx.geometry.Insets;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;

public class CssTextEditor extends CodeArea{
	
    private List<String> categories = new ArrayList<>();
    private HashMap<String, String> groupMap = new HashMap<>();
    private Pattern compiledPattern = null;    
    private Subscription cleanupWhenNoLongerNeedIt;
    boolean prompt = false;
    boolean promptMsg = false;
    
	public CssTextEditor() {
		super();
		
        // plain changes = ignore style changes that are emitted when syntax highlighting is reapplied
        // multi plain changes = save computation by not rerunning the code multiple times
        // when making multiple changes (e.g. renaming a method at multiple parts in file)
        cleanupWhenNoLongerNeedIt = this.multiPlainChanges()
        		// do not emit an event until 500 ms have passed since the last emission of previous stream
                .successionEnds(Duration.ofMillis(500))
                // run the following code block when previous stream emits an event
                .subscribe(ignore -> setStyleSpans(0, computeHighlighting(getText())));           
	}
    public void destroy() {
    	cleanupWhenNoLongerNeedIt.unsubscribe();
    }
    public void disableMultiLine() {
    	InputMap<Event> map = InputMap.consume(EventPattern.keyPressed(KeyCode.ENTER, KeyCombination.SHORTCUT_ANY, KeyCombination.SHIFT_ANY));
    	Nodes.addInputMap(this, map);
    	this.setPadding(new Insets(2,0,0,0));
    }
    
    public void newSyntaxPattern(String[] words, String group, String styleClass) {
    	categories.clear();
    	addSyntaxPattern(words, group, styleClass);
    }    
    
    public void addSyntaxPattern(String[] words, String group, String styleClass) {   
    	String pattern = "\\b(" + String.join("|", words) + ")\\b";
    	String category = "(?<"+group+">" + pattern + ")";    	
    	categories.add(category);
    	groupMap.put(group, styleClass);
    }

    public void addSyntaxPattern(String pattern, String group, String styleClass) {    
    	String category = "(?<"+group+">" + pattern + ")";    	
    	categories.add(category);
    	groupMap.put(group, styleClass);
    }

    public void compileSyntaxPattern() {
    	String pattern = String.join("|", categories);
    	compiledPattern = Pattern.compile(pattern);
    }
            
    private StyleSpans<Collection<String>> computeHighlighting(String text) {
        Matcher matcher = compiledPattern.matcher(text);
        int lastKwEnd = 0;
        StyleSpansBuilder<Collection<String>> spansBuilder
                = new StyleSpansBuilder<>();
        while(matcher.find()) {        		
            String styleClass = findGroupStyleClass(matcher);           		
            spansBuilder.add(Collections.emptyList(), matcher.start() - lastKwEnd);
            spansBuilder.add(Collections.singleton(styleClass), matcher.end() - matcher.start());
            lastKwEnd = matcher.end();
        }
        spansBuilder.add(Collections.emptyList(), text.length() - lastKwEnd);
        return spansBuilder.create();
    }
    
    private String findGroupStyleClass(Matcher matcher) {
    	
    	Optional<String> result = groupMap.entrySet().stream()
    	.filter((entry)->(null!=matcher.group(entry.getKey())))
    	.map(entry->entry.getValue())
    	.findFirst();
    	
    	return (result.isPresent())? result.get(): "";
    }
    
}
