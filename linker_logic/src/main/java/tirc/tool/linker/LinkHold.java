package tirc.tool.linker;

import java.io.Serializable;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import tirc.tool.rdbasst.Identifier;
import tirc.tool.rdbasst.Unique;
import tirc.tool.rdbasst.ValueObject;

public class LinkHold extends ValueObject implements Cloneable, Serializable {
	private static final long serialVersionUID = 1L;
	private Link link ;
	private String ID ;
	private String key1;
	private String key2;
	private String key3;
	private String parentID ;
	private String childID ;
	private String type ;
	private String attributes ;

	public LinkHold() {

	}

	public LinkHold( Link link ) {
		setLinkerObj( link ) ;
	}

	public String getParentID() {
		return parentID;
	}

	public void setParentID(String parentID) {
		this.parentID = parentID;
	}

	public String getChildID() {
		return childID;
	}

	public void setChildID(String childID) {
		this.childID = childID;
	}

	public Link getLink() {
		return link;
	}
	public void setLinkerObj(Link link) {
		this.type = link.getClass().getName() ;
		this.ID = link.getID() ;

		for( Method m : link.getClass().getMethods() ) {
			//System.out.println(m);
			Unique unique = m.getAnnotation(Unique.class) ;
			//System.out.println(unique);
			if ( unique != null ) {
				if ( unique.key().equalsIgnoreCase("key1") ) {
					try {
						this.key1 = (String) m.invoke(link) ;
					} catch (Exception e) {	e.printStackTrace(); }
				} else if (unique.key().equalsIgnoreCase("key2")) {
					try {
						this.key2 = (String) m.invoke(link) ;
					} catch (Exception e) {	e.printStackTrace(); 	}
				} else if (unique.key().equalsIgnoreCase("key3")) {
					try {
						this.key3 = (String) m.invoke(link) ;
					} catch (Exception e) {	e.printStackTrace(); 	}
				}
			}
		}
		this.link = link;
	}
	public String getID() {
		return ID;
	}
	public String getAttributes() {
		Gson gson = new Gson() ;
		return gson.toJson( link ) ;
	}
	public void setAttributes( String json ) {
		this.attributes = json ;
		createLink() ;
	}
	public void createLink() {
		if ( type != null && attributes != null && link == null ) {
			try {
				Class c = Class.forName(type) ;
				Gson gson = new Gson() ;
				this.setLinkerObj( (Link) gson.fromJson( attributes, c ) );
				attributes = null;
			} catch (ClassNotFoundException e) {
				e.printStackTrace();
			}
		}
	}
	public void setID(String id) {
		this.ID = id;
		if ( link != null )
			link.setID( id );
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
		createLink() ;
	}
}
