package tirc.tool.linker;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.Identifier;
import tirc.tool.rdbasst.MetaData;
import tirc.tool.rdbasst.SQLWhere;
import tirc.tool.rdbasst.Unique;

public class CacheDBMeshLinker extends DBMeshLinker implements MeshLinker  {
	private static final Logger logger = LoggerFactory.getLogger( CacheDBMeshLinker.class ) ;
	private Map<String, NodeHold>nodeCaches ;
	private Map<String, LinkHold>linkCaches ;

	public CacheDBMeshLinker() {
	}

	@PostConstruct
	@Override
	public synchronized void refresh() {
		nodeCaches = new HashMap<String, NodeHold>() ;
		linkCaches = new HashMap<String, LinkHold>() ;
		Collection<NodeHold> nhs = nodeDAO.findAll( NodeHold.class ) ;
		for( NodeHold nh : nhs ) {
			//logger.debug("load node " + nh.getID() );
			nodeCaches.put( nh.getID(), nh ) ;
		}
		Collection<LinkHold> lhs = linkDAO.findAll( LinkHold.class ) ;
		for( LinkHold lh : lhs ) {
			linkCaches.put( lh.getID(), lh ) ;
		}
	}

	protected synchronized NodeHold _findNodeByID(String nodeId) {
		NodeHold nh = nodeCaches.get( nodeId ) ;
		if ( nh != null ) {
			return nh ;
		}
		nh = super._findNodeByID(nodeId) ;
		if ( nh != null ) {
			nodeCaches.put( nh.getID(), nh ) ;
		}
		return nh ;
	}
	public synchronized void updateNode(Node obj) {
		super.updateNode(obj);
		if (obj != null ) {
			nodeCaches.remove(obj.getID() ) ;
			_findNodeByID( obj.getID() ) ;
		}
	}
	public synchronized void removeNodeByID(String nodeId){
		super.removeNodeByID(nodeId);
		if (nodeId != null ) {
			nodeCaches.remove(nodeId) ;
		}
	}
	public synchronized String dumpNodes() {
		StringBuilder sb = new StringBuilder(2048) ;
		for( NodeHold nh : nodeCaches.values() ) {
			sb.append( nh ) ;
		}
		return sb.toString();
	}
	public synchronized void removeNodesByIDs(Collection<String> ids) {
		super.removeNodesByIDs(ids);
		if (ids != null ) {
			for( String id : ids ) {
				nodeCaches.remove(id) ;
			}
		}
	}

	protected synchronized LinkHold _findLinkByID(String linkId) {
		LinkHold lh = linkCaches.get( linkId ) ;
		if ( lh != null ) {
			return lh ;
		}
		lh = super._findLinkByID(linkId) ;
		if ( lh != null ) {
			linkCaches.put( lh.getID(), lh ) ;
		}
		return lh ;
	}
	public synchronized void updateLink(Link linkObj) {
		super.updateLink(linkObj);
		if (linkObj != null ) {
			linkCaches.remove(linkObj.getID()) ;
			_findLinkByID( linkObj.getID() ) ;
		}
	}
	public synchronized void removeLinkByID(String linkId) {
		super.removeLinkByID(linkId);
		if (linkId != null ) {
			linkCaches.remove(linkId) ;
		}
	}
	public synchronized void removeLinksByIDs(Collection<String> linkIds) {
		super.removeLinksByIDs(linkIds);
		if (linkIds != null ) {
			for( String id : linkIds ) {
				linkCaches.remove(id) ;
			}
		}
	}
	public synchronized void addLink(String parentID, String childID, Link linkerObj) {
		super.addLink(parentID, childID, linkerObj);
		_findLinkByID( linkerObj.getID() ) ;
	}

	//==================================================================================

	@Override
	public synchronized Collection<String> findAllLinkIDs() {
		List<String> list = new ArrayList<String>() ;
		for( LinkHold lh : linkCaches.values() ) {
			list.add( lh.getID() ) ;
		}
		return list ;
	}
	@Override
	public synchronized Collection<String> findLinkIDs(Collection<Class<? extends Link>> linkClasses) {
		List<String> list = new ArrayList<String>() ;
		for( LinkHold lh : linkCaches.values() ) {
			for( Class<? extends Link> c : linkClasses ) {
				if ( lh.getType().equals(c.getName()) ) {
					list.add( lh.getID() ) ;
					break;
				}
			}
		}
		return list;
	}
	@Override
	public synchronized Collection<String> findLinkIDs(Class<? extends Link> linkClass) {
		return findLinkIDs( Arrays.asList(linkClass) ) ;
	}
	@Override
	public Collection<String> findLinkIDs(String nodeId, String parentId) {
		List<String> list = new ArrayList<String>() ;
		for( LinkHold lh : linkCaches.values() ) {
			if ( lh.getChildID().equals(nodeId) && lh.getParentID().equals(parentId) ) {
				list.add(lh.getID() ) ;
			}
		}
		return list;
	}
	@Override
	public synchronized Collection<String> findLinkIDs(String nodeId, String parentId, Class<? extends Link> linkClass) {
		if ( linkClass == null ) {
			return findLinkIDs( nodeId, parentId ) ;
		}
		return findLinkIDs( nodeId, parentId, Arrays.asList(linkClass) ) ;
	}
	@Override
	public synchronized Collection<String> findLinkIDs(String nodeId, String parentId, Collection<Class<? extends Link>> linkClasses) {
		if ( linkClasses == null ) {
			return findLinkIDs( nodeId, parentId ) ;
		}
		List<String> list = new ArrayList<String>() ;
		for( LinkHold lh : linkCaches.values() ) {
			for( Class<? extends Link> c : linkClasses ) {
				if ( lh.getType().equals(c.getName()) ) {
					if ( lh.getChildID().equals(nodeId) && lh.getParentID().equals(parentId) ) {
						list.add(lh.getID() ) ;
						break;
					}
				}
			}
		}
		return list;
	}
	@Override
	public synchronized Collection<String> findLinkIDs(String nodeID) {
		List<String> list = new ArrayList<String>() ;
		for( LinkHold lh : linkCaches.values() ) {
			if ( lh.getChildID().equals(nodeID) || lh.getParentID().equals(nodeID)) {
				list.add( lh.getID() ) ;
			}
		}
		return list ;
	}

	protected synchronized Collection<NodeHold> _findChildrenNode(String nodeId
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses) {
		Collection<LinkHold>lhs = this._findChildrenLink( nodeId, linkClasses ) ;

		List<NodeHold>nhs = new ArrayList<NodeHold>() ;
		for( LinkHold lh : lhs ) {
			NodeHold nh = nodeCaches.get( lh.getChildID() ) ;
			if ( nodeClasses == null ) {
				nhs.add( nh ) ;
			} else {
				for( Class<? extends Node> c : nodeClasses ) {
					if ( nh.getType().equals(c.getName())) {
						nhs.add( nh ) ;
						break;
					}
				}
			}
		}

		return nhs ;
	}

	protected synchronized Collection<NodeHold> _findParentsNode(String nodeId
			, Collection<Class<? extends Node>> nodeClasses
			, Collection<Class<? extends Link>> linkClasses) {
		Collection<LinkHold>lhs = this._findParentsLink( nodeId, linkClasses ) ;

		List<NodeHold>nhs = new ArrayList<NodeHold>() ;
		for( LinkHold lh : lhs ) {
			NodeHold nh = nodeCaches.get( lh.getParentID() ) ;
			if ( nodeClasses == null ) {
				nhs.add( nh ) ;
			} else {
				for( Class<? extends Node> c : nodeClasses ) {
					if ( nh.getType().equals(c.getName())) {
						nhs.add( nh ) ;
						break;
					}
				}
			}
		}

		return nhs ;
	}

	protected synchronized Collection<LinkHold> _findChildrenLink(String nodeId
			, Collection<Class<? extends Link>> linkClasses) {
		List<LinkHold>lhs = new ArrayList<LinkHold>() ;
		for( LinkHold lh : linkCaches.values() ) {
			if ( lh.getParentID().equals(nodeId) ) {
				if ( linkClasses == null ) {
					lhs.add(lh) ;
				} else {
					for ( Class<? extends Link> c : linkClasses ) {
						if ( lh.getType().equals(c.getName()) ) {
							lhs.add(lh) ;
							break;
						}
					}
				}
			}
		}
		return lhs ;
	}

	protected synchronized Collection<LinkHold> _findParentsLink(String nodeId
			, Collection<Class<? extends Link>> linkClasses) {
		List<LinkHold>lhs = new ArrayList<LinkHold>() ;
		for( LinkHold lh : linkCaches.values() ) {
			if ( lh.getChildID().equals(nodeId) ) {
				if ( linkClasses == null ) {
					lhs.add(lh) ;
				} else {
					for ( Class<? extends Link> c : linkClasses ) {
						if ( lh.getType().equals(c.getName()) ) {
							lhs.add(lh) ;
							break;
						}
					}
				}
			}
		}
		return lhs ;
	}
}
