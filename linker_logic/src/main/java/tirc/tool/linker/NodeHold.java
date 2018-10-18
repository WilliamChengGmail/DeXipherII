package tirc.tool.linker;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import tirc.tool.rdbasst.Identifier;
import tirc.tool.rdbasst.Unique;
import tirc.tool.rdbasst.ValueObject;


public class NodeHold extends ValueObject implements Cloneable, Serializable {
	private static final long serialVersionUID = 1L;
	private Node node ;
	private String ID ;
	private String name ;
	private String key1;
	private String key2;
	private String key3;
	private String type ;
	private String attributes ;

	public NodeHold() {

	}

	public NodeHold( Node node ) {
		setLinkerObj( node ) ;
	}

	public Node getNode() {
		return node;
	}
	public void setLinkerObj(Node node) {
		this.type = node.getClass().getName() ;
		this.ID = node.getID() ;
		this.name = node.getName() ;

		for( Method m : node.getClass().getMethods() ) {
			//System.out.println(m);
			Unique unique = m.getAnnotation(Unique.class) ;
			//System.out.println(unique);
			if ( unique != null ) {
				if ( unique.key().equalsIgnoreCase("key1") ) {
					try {
						this.key1 = (String) m.invoke(node) ;
					} catch (Exception e) {	e.printStackTrace(); }
				} else if (unique.key().equalsIgnoreCase("key2")) {
					try {
						this.key2 = (String) m.invoke(node) ;
					} catch (Exception e) {	e.printStackTrace(); 	}
				} else if (unique.key().equalsIgnoreCase("key3")) {
					try {
						this.key3 = (String) m.invoke(node) ;
					} catch (Exception e) {	e.printStackTrace(); 	}
				}
			}
		}
		this.node = node;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getID() {
		return ID;
	}
	public String getAttributes() {
		Gson gson = new Gson() ;
		return gson.toJson( node ) ;
	}
	public void setAttributes( String json ) {
		this.attributes = json ;
		createNode() ;
	}
	private void createNode() {
		if ( type != null && attributes != null && node == null ) {
			try {
				Class c = Class.forName(type) ;
				Gson gson = new Gson() ;
				this.setLinkerObj( (Node) gson.fromJson( attributes, c ) );
				attributes = null;
			} catch (ClassNotFoundException e) {
				e.printStackTrace();
			}
		}
	}
	public void setID(String id) {
		this.ID = id;
		if ( node != null )
			node.setID( id );
	}
	public String getKey1() {
		return key1;
	}
	public void setKey1(String key1) {
		this.key1 = key1;
	}
	public String getKey2() {
		return key2;
	}
	public void setKey2(String key2) {
		this.key2 = key2;
	}
	public String getKey3() {
		return key3;
	}
	public void setKey3(String key3) {
		this.key3 = key3;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
		createNode() ;
	}

}
