package tirc.tool.linker;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.Identifier;
import tirc.tool.rdbasst.MetaData;
import tirc.tool.rdbasst.SQLWhere;
import tirc.tool.rdbasst.Unique;

public class DBMeshLinker implements MeshLinker  {
	protected GenericsDAO nodeDAO ;
	protected GenericsDAO linkDAO ;

	public void refresh() {
	}

	public void setNodeDAO( GenericsDAO nodeDAO ) {
		this.nodeDAO = nodeDAO ;
	}

	public void setLinkDAO( GenericsDAO linkDAO ) {
		this.linkDAO = linkDAO ;
	}

	@Override
	public void addNode(Node obj) {
		try {
			nodeDAO.create( new NodeHold(obj) );
		} catch (org.springframework.dao.DuplicateKeyException ex) {
			throw new DuplicateException(ex.getMessage()) ;
		}
	}

	@Override
	public void updateNode(Node obj) {
		NodeHold node = _findNodeByID( obj.getID() ) ;
		if ( node == null ) {
			throw new NotFoundException( "node " + obj.getID() + " is not found") ;
		}
		nodeDAO.update( new NodeHold(obj) );
	}

	@Override
	@Transactional(propagation=Propagation.REQUIRES_NEW) //由於有cacheDBMeshLinker，需確保沒有錯即可寫入DB，不會受其它transactional影響
	public void removeNodeByID(String nodeId) {
		nodeDAO.deleteByPK( nodeId );
		Collection<String> linkIDs = this.findLinkIDs(nodeId) ;
		removeLinksByIDs( linkIDs ) ;
	}

	@Override
	public Collection<String> findLinkIDsByNodeIDs(Collection<String> nodeIDs) {
		SQLWhere where = new SQLWhere() ;
		where.and("child_id IN (?)", nodeIDs ).or("parent_id IN (?)", nodeIDs ) ;
		Collection<String> linkIDs = linkDAO.findIDsByFilter(where) ;
		return linkIDs ;
	}

	@Override
	@Transactional
	public void removeNodesByIDs(Collection<String> ids) {
		nodeDAO.deleteByIDs(ids);
		Collection<String> linkIDs = findLinkIDsByNodeIDs( ids ) ;
		removeLinksByIDs( linkIDs ) ;
	}
	@Override
	@Transactional
	public void removeNodes(Collection<Class<? extends Node>> nodeClasses ) {
		removeNodesByIDs( findNodeIDs(nodeClasses) ) ;
	}

	@Override
	@Transactional
	public void removeNodes(Class<? extends Node> objClass) {
		Collection<String> ids = findNodeIDs( objClass ) ;
		removeNodesByIDs( ids ) ;
	}

	protected NodeHold _findNodeByID(String nodeId) {
		return nodeDAO.findByPK(NodeHold.class, nodeId) ;
	}

	protected Collection<NodeHold> _findNodesByIDs( Collection<String> ids ) {
		List<NodeHold> list = new ArrayList<NodeHold>() ;
		for( String id : ids ) {
			list.add( _findNodeByID(id) ) ;
		}
		return list ;
	}

	protected LinkHold _findLinkByID(String linkId) {
		return linkDAO.findByPK(LinkHold.class, linkId ) ;
	}

	protected Collection<LinkHold> _findLinksByIDs( Collection<String> ids ) {
		List<LinkHold> list = new ArrayList<LinkHold>() ;
		for( String id : ids ) {
			list.add( _findLinkByID(id) ) ;
		}
		return list ;
	}

	@Override
	public Node findNodeByID(String nodeId) {
		if ( nodeId == null )
			return null;
		NodeHold nodeHold = _findNodeByID( nodeId ) ;
		if ( nodeHold == null )
			return null ;
		return nodeHold.getNode() ;
	}

	@Override
	public String findNodeIDByName(Class<? extends Node> type, String name) {
		SQLWhere where = new SQLWhere() ;
		where.and("type=?", type) ;
		where.and("name=?", name) ;
		List<String> ids = nodeDAO.findIDsByFilter( where ) ;
		if ( ids == null || ids.size() == 0 )
			return null;
		if ( ids.size() == 1 )
			return ids.get(0) ;
		else
			throw new RuntimeException( "found type+name of node more than one" );
	}

	@Override
	public Node findNodeByName(Class<? extends Node> type, String name) {
		return findNodeByID( findNodeIDByName(type, name) ) ;
	}

	private Object getValue( LinkerObject valueObject, String field ) throws NoSuchMethodException {
		Method[] methods = valueObject.getClass().getMethods() ;
		Method method = null ;
		for( Method m : methods ) {
			if ( m.getName().equalsIgnoreCase("get"+field )
  			  || m.getName().equalsIgnoreCase("is"+field ) ) {
				if ( m.getParameterCount() == 0 ) {
					method = m ;
					break;
				}
			}
		}
		if ( method == null )
			throw new NoSuchMethodException(field) ;

		Object ret = null;
		try {
			ret = method.invoke(valueObject);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return ret ;
	}

	@Override
	public Collection<Node> findNodesByAttribute(Class<? extends Node> nodeClass, String attributeName, Object value) {
		if ( nodeClass == null )
			throw new RuntimeException( "nodeClass can not be null" ) ;
		String key = null ;
		for( Method m : nodeClass.getMethods() ) {
			if ( !m.getName().equalsIgnoreCase("get"+attributeName) && !m.getName().equalsIgnoreCase("is"+attributeName) )
				continue ;
			Unique unique = m.getAnnotation(Unique.class) ;
			//System.out.println(unique);
			if ( unique == null ) {
				break;
			}
			key = unique.key().toLowerCase() ;
			break;
		}
		if ( key == null ) {
			Collection<Node> identifiers = this.findNodes(nodeClass) ;
			Collection<Node> newIdentifiers = new ArrayList<Node>();
			for( Node identifier : identifiers ) {
				try {
					Object o = getValue( identifier, attributeName ) ;
					if ( o.equals(value) ) {
						newIdentifiers.add(identifier) ;
					}
	 			} catch(Exception ex) {}
			}
			return newIdentifiers ;
		} else {
			SQLWhere where = new SQLWhere() ;
			where.and("type=?", nodeClass.getName() )
				 .and(key+"=?", value ) ;
			Collection<String> ids = nodeDAO.findIDsByFilter(where) ;
			return this.findNodesByIDs(ids) ;
		}
	}

	@Override
	public Collection<Node> findAllNodes() {
		return findNodesByIDs( findAllNodeIDs() ) ;
	}

	@Override
	public Collection<String> findNodeIDs(Class<? extends Node> nodeClass) {
		SQLWhere where = new SQLWhere() ;
		where.and("type =?", nodeClass ) ;
		return nodeDAO.findIDsByFilter(where) ;
	}

	@Override
	public Collection<String> findNodeIDs(Collection<Class<? extends Node>> nodeClasses) {
		SQLWhere where = new SQLWhere() ;
		where.and("type IN (?)", nodeClasses ) ;
		return nodeDAO.findIDsByFilter(where) ;
	}

	@Override
	public Collection<Node> findNodesByIDs( Collection<String> ids ) {
		List<Node> nodes = new ArrayList<Node>() ;
		for ( String id : ids ) {
			Node node = this.findNodeByID( id ) ;
			if ( node != null )
				nodes.add(node) ;
		}
		return nodes ;
	}

	//------------------------
	@Override
	public Collection<Node> findNodes(Class<? extends Node> nodeClass) {
		return findNodesByIDs( findNodeIDs( nodeClass) ) ;
	}

	@Override
	public Collection<Node> findNodes(Collection<Class<? extends Node>> nodeClasses) {
		return findNodesByIDs( findNodeIDs( nodeClasses) ) ;
	}

	@Override
	public int nodeSize() {
		return nodeDAO.rowCount() ;
	}

	@Override
	public void addLink(String parentID, String childID, Link linkerObj) {
		Set<String> ids = new HashSet<String>() ;
		ids.add( parentID ) ;
		ids.add( childID ) ;
		Collection<Node> nodes = this.findNodesByIDs( ids ) ;
		if ( nodes.size() != 2 ) {
			throw new NotFoundException("node not found or parentID=childID");
		}
		LinkHold link = new LinkHold() ;
		link.setLinkerObj(linkerObj);
		link.setParentID(parentID);
		link.setChildID(childID);
		try {
			linkDAO.create( link );
		} catch (org.springframework.dao.DuplicateKeyException ex) {
			throw new tirc.tool.linker.DuplicateException(ex.getMessage()) ;
		}
	}

	@Override
	public void updateLink(Link linkerObj) {
		LinkHold link = linkDAO.findByPK(LinkHold.class, linkerObj.getID() ) ;
		if ( link == null )
			throw new RuntimeException("link not found") ;
		link.setLinkerObj(linkerObj);
		linkDAO.update( link );
	}

	@Override
	@Transactional
	public void removeLinks(String nodeID) {
		removeLinksByIDs( findLinkIDs(nodeID) ) ;
	}


	@Override
	@Transactional
	public void removeLinkByID(String linkId) {
		linkDAO.deleteByPK(linkId);
	}
	@Override
	@Transactional
	public void removeLinksByIDs(Collection<String> linkIds) {
		linkDAO.deleteByIDs(linkIds);
	}
	@Override
	@Transactional
	public void removeLinks(Collection<Class<? extends Link>> linkClasses ) {
		removeLinksByIDs( findLinkIDs( linkClasses ));
	}
	@Override
	@Transactional
	public void removeLinks(Class<? extends Link> linkClass) {
		removeLinksByIDs( findLinkIDs( linkClass ) );
	}
	@Override
	@Transactional
	public void removeLinks(String nodeId, String parentId) {
		removeLinksByIDs( findLinkIDs( nodeId, parentId) );
	}
	@Override
	@Transactional
	public void removeLinks(String nodeId, String parentId, Collection<Class<? extends Link>> linkClasses) {
		removeLinksByIDs( findLinkIDs( nodeId, parentId, linkClasses ));
	}
	@Override
	@Transactional
	public void removeLinks(String nodeId, String parentId, Class<? extends Link> linkClass) {
		removeLinksByIDs( findLinkIDs( nodeId, parentId, linkClass ));
	}

	@Override
	public Collection<Link> findLinksByIDs( Collection<String> ids ) {
		List<Link> links = new ArrayList<Link>() ;
		for ( String id : ids ) {
			Link link = this.findLinkByID( id ) ;
			links.add(link) ;
		}
		return links ;
	}

	@Override
	public Collection<String> findAllLinkIDs() {
		return linkDAO.findAllIDs();
	}
	@Override
	public Collection<String> findLinkIDs(Collection<Class<? extends Link>> linkClasses) {
		SQLWhere where = new SQLWhere() ;
		where.and("type IN (?)", linkClasses ) ;
		return linkDAO.findIDsByFilter(where);
	}
	@Override
	public Collection<String> findLinkIDs(Class<? extends Link> linkClass) {
		SQLWhere where = new SQLWhere() ;
		where.and("type = ?", linkClass ) ;
		return linkDAO.findIDsByFilter(where);
	}
	@Override
	public Collection<String> findLinkIDs(String nodeId, String parentId) {
		SQLWhere where = new SQLWhere() ;
		where.and("child_id=?", nodeId )
			.and("parent_id=?", parentId ) ;
		return linkDAO.findIDsByFilter(where);
	}
	@Override
	public Collection<String> findLinkIDs(String nodeId, String parentId, Class<? extends Link> linkClass) {
		SQLWhere where = new SQLWhere() ;
		where.and("child_id=?", nodeId )
			.and("parent_id=?", parentId )
			.and("type=?", linkClass );
		return linkDAO.findIDsByFilter(where);
	}
	@Override
	public Collection<String> findLinkIDs(String nodeId, String parentId, Collection<Class<? extends Link>> linkClasses) {
		SQLWhere where = new SQLWhere() ;
		where.and("child_id=?", nodeId )
			.and("parent_id=?", parentId )
			.and("type IN (?)", linkClasses );
		return linkDAO.findIDsByFilter(where);
	}
	@Override
	public Collection<String> findLinkIDs(String nodeID) {
		SQLWhere where = new SQLWhere() ;
		where.and("child_id=?", nodeID ).or("parent_id=?", nodeID ) ;
		Collection<String> linkIDs = linkDAO.findIDsByFilter(where);
		return linkIDs ;
	}


	@Override
	public Link findLinkByID(String linkId) {
		LinkHold link = _findLinkByID(linkId);
		if ( link == null )
			return null;
		return link.getLink() ;
	}

	@Override
	public Link findLink(String nodeId, String parentId, Class<? extends Link> linkClass) {
		Collection<String> links = findLinkIDs( nodeId, parentId, linkClass );
		if ( links == null || links.size() == 0 ) {
			return null;
		}
		if ( links.size() == 1 )
			return findLinkByID( links.iterator().next() ) ;
		else
			throw new RuntimeException("found linkClass+parentID+childID more than one");
	}

	@Override
	public Collection<Link> findLinks(String nodeId, String parentId, Class<? extends Link> linkClass) {
		return findLinksByIDs( findLinkIDs( nodeId, parentId, linkClass ) ) ;
	}
	@Override
	public Collection<Link> findLinks(String nodeId) {
		return findLinksByIDs( findLinkIDs(nodeId) ) ;
	}
	@Override
	public Collection<Link> findLinks(String nodeId, String parentId) {
		return findLinksByIDs( findLinkIDs( nodeId, parentId ) ) ;
	}
	@Override
	public Collection<Link> findLinks(String nodeId, String parentId, Collection<Class<? extends Link>> linkClasses) {
		return findLinksByIDs(findLinkIDs( nodeId, parentId, linkClasses ) ) ;
	}
	@Override
	public Collection<Link> findLinks(Collection<Class<? extends Link>> linkClasses) {
		return findLinksByIDs( findLinkIDs( linkClasses) ) ;
	}
	@Override
	public Collection<Link> findLinks(Class<? extends Link> linkClass) {
		return findLinksByIDs( findLinkIDs( linkClass) ) ;
	}
	@Override
	public Collection<Link> findAllLinks() {
		return findLinksByIDs( findAllLinkIDs() ) ;
	}

	@Override
	public Collection<Link> findLinksByAttribute(Class<? extends Link> linkClass, String attributeName, Object value) {
		if ( linkClass == null )
			throw new RuntimeException( "linkClass can not be null" ) ;
		String key = null ;
		for( Method m : linkClass.getMethods() ) {
			if ( !m.getName().equalsIgnoreCase("get"+attributeName) && !m.getName().equalsIgnoreCase("is"+attributeName) )
				continue ;
			Unique unique = m.getAnnotation(Unique.class) ;
			//System.out.println(unique);
			if ( unique == null ) {
				break;
			}
			key = unique.key().toLowerCase() ;
			break;
		}
		if ( key == null ) {
			Collection<Link> identifiers = this.findLinks(linkClass) ;
			Collection<Link> newIdentifiers = new ArrayList<Link>();
			for( Link identifier : identifiers ) {
				try {
					Object o = getValue( identifier, attributeName ) ;
					if ( o.equals(value) ) {
						newIdentifiers.add(identifier) ;
					}
	 			} catch(Exception ex) {}
			}
			return newIdentifiers ;
		} else {
			SQLWhere where = new SQLWhere() ;
			where.and("type=?", linkClass.getName() )
				 .and(key+"=?", value ) ;
			Collection<String> ids = linkDAO.findIDsByFilter(where) ;
			return this.findLinksByIDs(ids) ;
		}
	}

	@Override
	public int linkSize() {
		return linkDAO.rowCount() ;
	}

	@Override
	public boolean hasParent(String nodeId, String parentId) {
		Collection<String> ids = findLinkIDs( nodeId, parentId ) ;
		if ( ids != null && ids.size() > 0 )
			return true;
		else
			return false ;
	}

	@Override
	public boolean hasParent(String nodeId, String parentId, Class<? extends Link> linkClass) {
		Collection<String> ids = findLinkIDs( nodeId, parentId, linkClass ) ;
		if ( ids != null && ids.size() > 0 )
			return true;
		else
			return false ;
	}

	@Override
	public boolean hasChild(String nodeId, String childId) {
		return hasParent( childId, nodeId ) ;
	}

	@Override
	public boolean hasChild(String nodeId, String childId, Class<? extends Link> linkClass) {
		return hasParent( childId, nodeId, linkClass ) ;
	}

	protected Collection<NodeHold> _findChildrenNode(String nodeId
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses) {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.IGNORE ) ;
		String sql = "RIGHT JOIN " + linkDAO.getTableName()
				+ " ON " + linkDAO.getTableName() + ".child_id="
				+ nodeDAO.getTableName() + ".id";
		where.and( linkDAO.getTableName() + ".parent_id=?", nodeId )
			.and( linkDAO.getTableName() + ".type=?", linkClasses )
			.and( nodeDAO.getTableName() + ".type=?", nodeClasses );
		Collection<String> ids = nodeDAO.findIDsBySQL( sql, where) ;
		return this._findNodesByIDs(ids) ;
	}

	protected Collection<NodeHold> _findParentsNode(String nodeId
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses) {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.IGNORE ) ;
		String sql = "RIGHT JOIN " + linkDAO.getTableName()
				+ " ON " + linkDAO.getTableName() + ".parent_id="
				+ nodeDAO.getTableName() + ".id";
		where.and( linkDAO.getTableName() + ".child_id=?", nodeId )
			.and( linkDAO.getTableName() + ".type=?", linkClasses )
			.and( nodeDAO.getTableName() + ".type=?", nodeClasses );
		Collection<String> ids = nodeDAO.findIDsBySQL( sql, where) ;
		return this._findNodesByIDs(ids) ;
	}

	protected Collection<LinkHold> _findChildrenLink(String nodeId
			, Collection<Class<? extends Link>> linkClasses) {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.IGNORE ) ;
		where.and( linkDAO.getTableName() + ".parent_id=?", nodeId )
			.and( linkDAO.getTableName() + ".type=?", linkClasses ) ;
		Collection<String> ids = linkDAO.findIDsByFilter( where) ;
		return this._findLinksByIDs(ids) ;
	}

	protected Collection<LinkHold> _findParentsLink(String nodeId
			, Collection<Class<? extends Link>> linkClasses) {
		SQLWhere where = new SQLWhere( SQLWhere.NullMode.IGNORE ) ;
		where.and( linkDAO.getTableName() + ".child_id=?", nodeId )
			.and( linkDAO.getTableName() + ".type=?", linkClasses ) ;
		Collection<String> ids = linkDAO.findIDsByFilter( where) ;
		return this._findLinksByIDs(ids) ;
	}

	private Collection<Node> toLinkerObjByNode( Collection<NodeHold> nodes ) {
		if ( nodes == null )
			return null ;
		Collection<Node> linkerObj = new ArrayList<Node>() ;
		for( NodeHold node : nodes ) {
			linkerObj.add( node.getNode() ) ;
		}
		return linkerObj ;
	}

	@Override
	public Collection<Node> findChildren(String nodeId
			, Collection<Class<? extends Node>> nodeClass
			, Collection<Class<? extends Link>> linkClass) {
		Collection<NodeHold> nodes =  _findChildrenNode( nodeId, nodeClass, linkClass ) ;
		return toLinkerObjByNode( nodes ) ;
	}

	@Override
	public Collection<Node> findParents(String nodeId
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses) {
		Collection<NodeHold> nodes =  _findParentsNode( nodeId, nodeClasses, linkClasses ) ;
		return toLinkerObjByNode( nodes ) ;
	}

	private boolean checkType( Object obj, Collection<Class<? extends LinkerObject>> classT) {
		if ( classT != null ) {
			for( Class<?> c : classT ) {
				if ( obj.getClass().isAssignableFrom(c)) {
					return true ;
				}
			}
		} else {
			return true ;
		}
		return false ;
	}

	@SuppressWarnings("unchecked")
	private void _traceDescendants( int level
			, Link link
			, Node node
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses
			, EventHandler handler ) {
		if ( link != null && handler.beforeLinkStop(link) ) {
			return ;
		}
		if ( level!=0 && handler.beforeNodeStop(node) ) {
			return ;
		}
		if ( level!=0 && checkType( node, (Collection<Class<? extends LinkerObject>>)(Collection<?>) nodeClasses) ) {
			boolean flag = handler.event( level, link, node);
			if ( !flag ) {
				return ;
			}
		}

		Collection<LinkHold> links = _findChildrenLink( node.getID(), linkClasses ) ;
		for( LinkHold lk : links ) {
			NodeHold n = _findNodeByID( lk.getChildID() ) ;
			_traceDescendants( level+1, lk.getLink(), n.getNode(), nodeClasses, linkClasses, handler ) ;
		}
	}

	@SuppressWarnings("unchecked")
	private void _traceAncestors( int level
			, Link link
			, Node node
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses
			, EventHandler handler ) {
		if ( link != null && handler.beforeLinkStop(link) ) {
			return ;
		}
		if ( level!=0 && handler.beforeNodeStop(node) ) {
			return ;
		}
		if ( level!=0 && checkType( node, (Collection<Class<? extends LinkerObject>>)(Collection<?>) nodeClasses) ) {
			boolean flag = handler.event( level, link, node);
			if ( !flag ) {
				return ;
			}
		}

		Collection<LinkHold> links = _findParentsLink( node.getID(), linkClasses ) ;
		for( LinkHold lk : links ) {
			NodeHold n = _findNodeByID( lk.getParentID() ) ;
			_traceAncestors( level+1, lk.getLink(), n.getNode(), nodeClasses, linkClasses, handler ) ;
		}
	}

	@Override
	public void traceDescendants(Node node
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses
			, EventHandler handler) {
		_traceDescendants( 0, null, node, nodeClasses, linkClasses, handler ) ;
	}

	@Override
	public void traceAncestors(Node node
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses
			, EventHandler handler) {
		_traceAncestors( 0, null, node, nodeClasses, linkClasses, handler ) ;
	}

	@Override
	public Set<Node> findDescendants(Node node
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses ) {
		Set<Node> linkerObjs = new HashSet<Node>() ;
		traceDescendants( node, nodeClasses, linkClasses, new EventHandler() {
			@Override
			public boolean event(int level, Link link, Node node) {
				linkerObjs.add(node) ;
				return true ;
			}
		} ) ;
		return linkerObjs;
	}

	@Override
	public Set<Node> findAncestors(Node node
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses ) {
		Set<Node> linkerObjs = new HashSet<Node>() ;
		traceAncestors( node, nodeClasses, linkClasses, new EventHandler() {
			@Override
			public boolean event(int level, Link link, Node node) {
				linkerObjs.add(node) ;
				return true ;
			}
		} ) ;
		return linkerObjs;
	}

	@Override
	public String dumpAncestors(Node node
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses ) {
		StringBuilder sb = new StringBuilder(2048) ;
		traceAncestors( node, nodeClasses, linkClasses, new EventHandler() {
			@Override
			public boolean event(int level, Link link, Node node) {
				for( int i=0; i<level*3; i++ ) {
					sb.append("   ") ;
				}
				sb.append( link + "\n" ) ;
				sb.append( "   " + node + "\n" ) ;
				return true ;
			}
		} ) ;
		return sb.toString();
	}

	@Override
	public String dumpDescendants(Node node
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses ) {
		StringBuilder sb = new StringBuilder(2048) ;
		traceDescendants( node, nodeClasses, linkClasses, new EventHandler() {
			@Override
			public boolean event(int level, Link link, Node node) {
				for( int i=0; i<level*3; i++ ) {
					sb.append("   ") ;
				}
				sb.append( link + "\n" ) ;
				sb.append( "   " + node + "\n" ) ;
				return true ;
			}
		} ) ;
		return sb.toString();
	}

	/* (non-Javadoc)
	 * @see tirc.tool.linker.MeshLinker2#dumpNodes()
	 */
	public String dumpNodes() {
		StringBuilder sb = new StringBuilder(2048) ;
		Collection<NodeHold> nodes = nodeDAO.findAll( NodeHold.class ) ;
		for( NodeHold node : nodes ) {
			sb.append( node ) ;
		}
		return sb.toString() ;
	}


	/* (non-Javadoc)
	 * @see tirc.tool.linker.MeshLinker2#dumpLinks()
	 */
	public String dumpLinks() {
		StringBuilder sb = new StringBuilder(2048) ;
		Collection<LinkHold> links = linkDAO.findAll( LinkHold.class ) ;
		for( LinkHold link : links ) {
			sb.append( link ) ;
		}
		return sb.toString() ;
	}

	@Override
	public Collection<String> findAllNodeIDs() {
		return nodeDAO.findAllIDs() ;
	}


}
