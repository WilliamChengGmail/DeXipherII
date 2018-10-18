package tirc.tool.linker;

import java.util.Collection;
import java.util.Set;

import org.springframework.transaction.annotation.Transactional;

import tirc.tool.rdbasst.GenericsDAO;

public interface MeshLinker {
	void refresh() ;

	void addNode(Node obj);
	void updateNode(Node obj);

	void removeNodeByID(String nodeId);
	void removeNodesByIDs(Collection<String> ids);
	void removeNodes(Collection<Class<? extends Node>> nodeClasses);
	void removeNodes(Class<? extends Node> objClass);

	Node findNodeByID(String nodeId);
	Node findNodeByName(Class<? extends Node> type, String name);
	String findNodeIDByName(Class<? extends Node> type, String name);

	Collection<Node> findAllNodes();
	Collection<Node> findNodesByIDs(Collection<String> ids);
	Collection<Node> findNodes(Class<? extends Node> nodeClass);
	Collection<Node> findNodes(Collection<Class<? extends Node>> nodeClasses);

	Collection<String> findAllNodeIDs() ;
	Collection<String> findNodeIDs(Collection<Class<? extends Node>> nodeClasses);
	Collection<String> findNodeIDs(Class<? extends Node> nodeClass);

	Collection<Node> findNodesByAttribute(Class<? extends Node> nodeClass, String attributeName, Object value);

	String dumpNodes();
	String dumpLinks();

	int nodeSize();
	int linkSize();

	void addLink(String parentID, String childID, Link linkerObj);
	void updateLink(Link linkerObj);

	void removeLinkByID(String linkId);
	void removeLinksByIDs(Collection<String> linkIds);
	void removeLinks(Collection<Class<? extends Link>> linkClasses);
	void removeLinks(Class<? extends Link> linkClass);
	void removeLinks(String nodeId, String parentId);
	void removeLinks(String nodeId, String parentId, Class<? extends Link> linkClass);
	void removeLinks(String nodeId, String parentId, Collection<Class<? extends Link>> linkClasses);
	void removeLinks(String nodeID);


	Collection<String> findAllLinkIDs();
	Collection<String> findLinkIDs(Collection<Class<? extends Link>> linkClasses);
	Collection<String> findLinkIDs(Class<? extends Link> linkClass);
	Collection<String> findLinkIDs(String nodeId, String parentId);
	Collection<String> findLinkIDs(String nodeId, String parentId, Class<? extends Link> linkClass);
	Collection<String> findLinkIDs(String nodeId, String parentId, Collection<Class<? extends Link>> linkClasses);
	Collection<String> findLinkIDs(String nodeID);
	Collection<String> findLinkIDsByNodeIDs(Collection<String> nodeIDs);

	Link findLinkByID(String linkId);
	Link findLink(String nodeId, String parentId, Class<? extends Link> linkClass);

	Collection<Link> findLinksByIDs(Collection<String> ids);
	Collection<Link> findAllLinks();
	Collection<Link> findLinks(Collection<Class<? extends Link>> linkClasses);
	Collection<Link> findLinks(Class<? extends Link> linkClass);
	Collection<Link> findLinks(String nodeId, String parentId);
	Collection<Link> findLinks(String nodeId, String parentId, Class<? extends Link> linkClass);
	Collection<Link> findLinks(String nodeId, String parentId, Collection<Class<? extends Link>> linkClasses);
	Collection<Link> findLinks(String nodeId);

	Collection<Link> findLinksByAttribute(Class<? extends Link> linkClass, String attributeName, Object value);


	Collection<Node> findChildren(String nodeId, Collection<Class<? extends Node>> nodeClass,
			Collection<Class<? extends Link>> linkClass);
	Collection<Node> findParents(String nodeId, Collection<Class<? extends Node>> nodeClasses,
			Collection<Class<? extends Link>> linkClasses);

	boolean hasParent(String nodeId, String parentId);
	boolean hasParent(String nodeId, String parentId, Class<? extends Link> linkClass);

	boolean hasChild(String nodeId, String childId);
	boolean hasChild(String nodeId, String childId, Class<? extends Link> linkClass);

	void traceDescendants(Node node, Collection<Class<? extends Node>> nodeClasses,
			Collection<Class<? extends Link>> linkClasses, EventHandler handler);
	void traceAncestors(Node node, Collection<Class<? extends Node>> nodeClasses,
			Collection<Class<? extends Link>> linkClasses, EventHandler handler);

	Set<Node> findDescendants(Node node, Collection<Class<? extends Node>> nodeClasses,
			Collection<Class<? extends Link>> linkClasses);
	Set<Node> findAncestors(Node node, Collection<Class<? extends Node>> nodeClasses,
			Collection<Class<? extends Link>> linkClasses);

	String dumpAncestors(Node node, Collection<Class<? extends Node>> nodeClasses,
			Collection<Class<? extends Link>> linkClasses);
	String dumpDescendants(Node node, Collection<Class<? extends Node>> nodeClasses,
			Collection<Class<? extends Link>> linkClasses);
}