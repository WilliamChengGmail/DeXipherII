package tirc.authority;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import tirc.tool.linker.DuplicateException;
import tirc.tool.linker.EventHandler;
import tirc.tool.linker.Link;
import tirc.tool.linker.LinkerObject;
import tirc.tool.linker.MeshLinker;
import tirc.tool.linker.Node;
import tirc.tool.linker.NotFoundException;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.ObjectConverter;
import tirc.tool.rdbasst.SQLWhere;

public class AuthorityModelImpl implements AuthorityModel {
	private static Logger logger = LoggerFactory.getLogger( AuthorityModelImpl.class) ;
	private MeshLinker meshLinker ;
	private GenericsDAO dataObjectDAO ;
	@Autowired private JdbcTemplate jdbcTemplate ;
	@Resource private PlatformTransactionManager platformTransactionManager;
	private Class<? extends Application> cApplication = Application.class ;
	private Class<? extends ProgramGroup> cProgramGroup = ProgramGroup.class ;
	private Class<? extends Program> cProgram = Program.class ;
	private Class<? extends Privilege> cPrivilege = Privilege.class ;
	private Class<? extends MethodPrivilege> cMethodPrivilege = MethodPrivilege.class ;
	private Class<? extends Role> cRole = Role.class ;
	private Class<? extends User> cUser = User.class ;

	public void setMeshLinker( MeshLinker meshLinker ) {
		this.meshLinker = meshLinker ;
	}

	public void setDataObjectDAO( GenericsDAO dataObjectDAO ) {
		this.dataObjectDAO = dataObjectDAO ;
	}

	@Override
	public void refresh() {
		meshLinker.refresh();
	}

	@Override
	public void setApplicationClass( Class<? extends Application> cApplication ) {
		this.cApplication = cApplication ;
	}
	@Override
	public void setProgramGroupClass( Class<? extends ProgramGroup> cProgramGroup ) {
		this.cProgramGroup = cProgramGroup ;
	}
	@Override
	public void setProgramClass( Class<? extends Program> cProgram ) {
		this.cProgram = cProgram ;
	}
	@Override
	public void setPrivilegeClass( Class<? extends Privilege> cPrivilege) {
		this.cPrivilege = cPrivilege ;
	}
	@Override
	public void setMethodPrivilegeClass( Class<? extends MethodPrivilege> cMethodPrivilege) {
		this.cMethodPrivilege = cMethodPrivilege ;
	}
	@Override
	public void setRoleClass( Class<? extends Role> cRole) {
		this.cRole = cRole ;
	}
	@Override
	public void setUserClass( Class<? extends User> cUser) {
		this.cUser = cUser ;
	}

	@Override
	public void createByCommand( List<String> cmdLines ) {
		Pattern createFunctionPtn = Pattern.compile("([ \\w.&!@#$%*+-]*),([ \\w.&!@#$%*+-]*),([ \\w.&!@#$%*+-]*),([ \\w.&!@#$%*+-]*)\n");
		Pattern GrantRole2PrivilegePtn = Pattern.compile("([ \\w.&!@#$%*+-]*),([ \\w.&!@#$%*+-]*)\n");
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        TransactionStatus status = platformTransactionManager.getTransaction(def);
		try {
			for( int i=0; i<cmdLines.size(); i++ ) {
				String cmdLine = cmdLines.get(i) ;
				if ( cmdLine.startsWith("#") )
					continue ;
				if ( cmdLine.trim().isEmpty() )
					continue ;
				int cmdEndIdx = cmdLine.indexOf(" ") ;
				if ( cmdEndIdx == -1 )
					throw new RuntimeException("command not found");
				String cmd = cmdLine.substring(0, cmdEndIdx ) ;
				System.out.print("{"+cmd+"}") ;
				String para = cmdLine.substring(cmdEndIdx) + "\n" ;
				System.out.println("para:"+para);

				if ( cmd.equalsIgnoreCase("CreateFunction") ) {
					Matcher matcher = createFunctionPtn.matcher(para);
					if ( !matcher.find() )
						throw new RuntimeException("CreateFunction syntax error");

					String application =  matcher.group(1).trim();
					String mainMenu = matcher.group(2).trim();
					String subMenu = matcher.group(3).trim();
					String privilegeName = matcher.group(4).trim();
					forceCreatePrivilege(application, mainMenu, subMenu, privilegeName) ;
				} else if ( cmd.equalsIgnoreCase("GrantRole2Privilege") ) {
					Matcher matcher = GrantRole2PrivilegePtn.matcher(para);
					if ( !matcher.find() )
						throw new RuntimeException("GrantRole2Privilege syntax error");

					String roleName =  matcher.group(1).trim();
					String privilegeName = matcher.group(2).trim();
					Privilege privilege = findNodeByName(privilegeName, cPrivilege ) ;
					if ( privilege == null ) {
						throw new RuntimeException("Privilege not found") ;
					}
					Role role = findNodeByName(roleName, cRole ) ;
					if ( role == null ) {
						try {
							role = cRole.newInstance() ;
							role.setName( roleName );
							this.create(role);
						} catch(Exception ex) {
							throw new RuntimeException("create role " + roleName + " error");
						}
					}
					this.addLink(privilege, role);
				}
			}
			platformTransactionManager.commit(status);
		} catch(Exception ex ) {
			platformTransactionManager.rollback(status);
			meshLinker.refresh() ;
			ex.printStackTrace();
		}
	}
	@Override
	public void forceCreatePrivilege(String application, String mainMenu, String subMenu, String privilegeName ) {
		//System.out.printf("quickCreate %s,%s,%s,%s\n", application, mainMenu, subMenu, privilegeName );
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        TransactionStatus status = platformTransactionManager.getTransaction(def);
		try {
		Application ap = findNodeByName(application, cApplication ) ;
		if ( ap == null ) {
			ap = new Application(application) ;
			create(ap);
		}
		ProgramGroup pg = findNodeByName( mainMenu, cProgramGroup ) ;
		if ( pg == null ) {
			pg = new ProgramGroup(mainMenu) ;
			create(pg);
			addLink( ap, pg ) ;
		}
		if ( subMenu == null )
			subMenu = "_" + subMenu ;
		Program program = findNodeByName(subMenu, cProgram ) ;
		if ( program == null ) {
			program = new Program(subMenu) ;
			create(program);
			addLink(pg, program);
		}
		Privilege privilege = new Privilege(privilegeName) ;
		create( privilege ) ;
		addLink( program, privilege );
		platformTransactionManager.commit(status);
		} catch(Exception ex) {
			platformTransactionManager.rollback(status);
			meshLinker.refresh();
			ex.printStackTrace();
		}
	}

	@Override
	public void create(Application app) {
		if ( app.getName() == null || app.getName().isEmpty() )
			throw new IllegalArgumentException("application name is null");
		meshLinker.addNode(app);
	}

	@Override
	@Transactional
	public void create(ProgramGroup pg) {
		if ( pg.getName() == null || pg.getName().isEmpty() ) {
			throw new IllegalArgumentException("program is null or its name is empty");
		}
		meshLinker.addNode(pg);
	}

	@Override
	public void create(Program pgm) {
		if ( pgm.getName() == null || pgm.getName().isEmpty() ) {
			throw new IllegalArgumentException("program is null or its name is empty");
		}
		meshLinker.addNode(pgm);
	}

	@Override
	@Transactional
	public void create(Privilege privilege) {
		if ( privilege.getName() == null || privilege.getName().isEmpty() ) {
			throw new IllegalArgumentException("privilege is null or its name is empty");
		}
		meshLinker.addNode(privilege);
	}

	@Override
	public void create(MethodPrivilege mp) {
		if ( mp.getName() == null || mp.getName().isEmpty() ) {
			throw new IllegalArgumentException("methodPrivilege is null or its name is empty");
		}
		meshLinker.addNode(mp);
	}

	@Override
	public void create(Role role) {
		if ( role.getName() == null || role.getName().isEmpty() ) {
			throw new IllegalArgumentException("role is null or its name is empty");
		}
		meshLinker.addNode(role);
	}

	@Override
	@Transactional
	public void create(User user) {
		if ( user.getAccount() == null ) {
			throw new IllegalArgumentException( "account is null" );
		}
		if ( user.getDefaultDataRole() == null ) {
			throw new IllegalArgumentException( "default dataRole is null" ) ;
		}

		meshLinker.addNode(user);

	}
	@Override
	public void remove(Application app) {
		meshLinker.removeNodeByID( app.getID() );
	}
	@Override
	public void remove(ProgramGroup pg) {
		meshLinker.removeNodeByID( pg.getID() );
	}
	@Override
	public void remove(Program program) {
		meshLinker.removeNodeByID( program.getID() );
	}
	@Override
	public void remove(Privilege privilege) {
		meshLinker.removeNodeByID( privilege.getID() );
	}
	@Override
	public void remove(MethodPrivilege mp) {
		meshLinker.removeNodeByID( mp.getID() );
	}
	@Override
	public void remove(Role role) {
		meshLinker.removeNodeByID( role.getID() );
	}
	@Override
	public void remove(User user) {
		meshLinker.removeNodeByID( user.getID() );
	}

	@Override
	public void update(Application app) {
		if ( app.getName() == null || app.getName().isEmpty() )
			throw new IllegalArgumentException("name is null");
		meshLinker.updateNode( app );
	}
	@Override
	public void update(ProgramGroup pg) {
		if ( pg.getName() == null || pg.getName().isEmpty() )
			throw new IllegalArgumentException("name is null");
		meshLinker.updateNode( pg );
	}
	@Override
	public void update(Program program) {
		if ( program.getName() == null || program.getName().isEmpty() )
			throw new IllegalArgumentException("name is null");
		meshLinker.updateNode( program );
	}
	@Override
	public void update(Privilege privilege) {
		if ( privilege.getName() == null || privilege.getName().isEmpty() )
			throw new IllegalArgumentException("name is null");
		meshLinker.updateNode( privilege );
	}
	@Override
	public void update(MethodPrivilege mp) {
		if ( mp.getName() == null || mp.getName().isEmpty() )
			throw new IllegalArgumentException("name is null");
		meshLinker.updateNode(mp);
	}
	@Override
	public void update(Role role) {
		if ( role.getName() == null || role.getName().isEmpty() )
			throw new IllegalArgumentException("name is null");
		meshLinker.updateNode(role);
	}
	@Override
	@Transactional
	public void update(User user) {
		if ( user.getAccount() == null ) {
			throw new IllegalArgumentException( "account is null" );
		}
		if ( user.getDefaultDataRole() == null ) {
			throw new IllegalArgumentException( "default dataRole is null" ) ;
		}

		meshLinker.updateNode(user);
	}
	@Override
	public void addLink(Application parent, ProgramGroup child) {
		meshLinker.addLink(parent.getID(), child.getID(), new AuthLink() );
	}
	@Override
	public void addLink(ProgramGroup parent, Program child) {
		meshLinker.addLink(parent.getID(), child.getID(), new AuthLink() );
	}
	@Override
	public void addLink(Program parent, Privilege child) {
		meshLinker.addLink(parent.getID(), child.getID(), new AuthLink() );
	}
	@Override
	public void addLink(Privilege parent, Role child) {
		meshLinker.addLink(parent.getID(), child.getID(), new AuthLink() );
	}
	@Override
	public void addLink(MethodPrivilege parent, Privilege child) {
		meshLinker.addLink(parent.getID(), child.getID(), new AuthLink() );
	}
	@Override
	public void addLink(Role parent, User child) {
		meshLinker.addLink(parent.getID(), child.getID(), new AuthLink() );
	}
	@Override
	public void addLink(Role parent, Role child) {
		meshLinker.addLink(parent.getID(), child.getID(), new AuthLink() );
	}
	@Override
	public void removeLinks(Application parent, ProgramGroup child) {
		meshLinker.removeLinks(child.getID(), parent.getID() );
	}
	@Override
	public void removeLinks(ProgramGroup parent, Program child) {
		meshLinker.removeLinks(child.getID(), parent.getID() );
	}
	@Override
	public void removeLinks(Program parent, Privilege child) {
		meshLinker.removeLinks(child.getID(), parent.getID() );
	}
	@Override
	public void removeLinks(Privilege parent, Role child) {
		meshLinker.removeLinks(child.getID(), parent.getID() );
	}
	@Override
	public void removeLinks(MethodPrivilege parent, Privilege child) {
		meshLinker.removeLinks(child.getID(), parent.getID() );
	}
	@Override
	public void removeLinks(Role parent, User child) {
		meshLinker.removeLinks(child.getID(), parent.getID() );
	}
	@Override
	public void removeLinks(Role parent, Role child) {
		meshLinker.removeLinks(child.getID(), parent.getID() );
	}
	@SuppressWarnings("unchecked")
	@Override
	public Collection<Application> findAllApplications() {
		return (Collection<Application>)(Collection<?>) meshLinker.findNodes( cApplication ) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<ProgramGroup> findAllProgramGroups() {
		return (Collection<ProgramGroup>)(Collection<?>) meshLinker.findNodes( cProgramGroup ) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Program> findAllPrograms() {
		return (Collection<Program>)(Collection<?>) meshLinker.findNodes( cProgram ) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Privilege> findAllPrivileges() {
		return (Collection<Privilege>)(Collection<?>) meshLinker.findNodes( cPrivilege ) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<MethodPrivilege> findAllMethodPrivileges() {
		return (Collection<MethodPrivilege>)(Collection<?>) meshLinker.findNodes( cMethodPrivilege ) ;
	}
	@SuppressWarnings("unchecked")
	@Override
	public Collection<Role> findAllRoles() {
		return (Collection<Role>)(Collection<?>) meshLinker.findNodes( cRole ) ;
	}
	@SuppressWarnings("unchecked")
	@Override
	public Collection<User> findAllUsers() {
		return (Collection<User>)(Collection<?>) meshLinker.findNodes( cUser ) ;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Collection<ProgramGroup> findProgramGroups( Application app ) {
		return (Collection<ProgramGroup>)(Collection<?>) meshLinker.findChildren(
				app.getID(), Arrays.asList(cProgramGroup), null ) ;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Collection<Program> findPrograms( ProgramGroup group ) {
		return (Collection<Program>)(Collection<?>) meshLinker.findChildren(
				group.getID(), Arrays.asList(cProgram), null ) ;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Collection<Privilege> findPrivileges( Program program ) {
		return (Collection<Privilege>)(Collection<?>) meshLinker.findChildren(
				program.getID(), Arrays.asList(cPrivilege), null ) ;
	}
	@SuppressWarnings("unchecked")
	public Collection<MethodPrivilege> findMethodPrivileges( Privilege privilege ) {
		return (Collection<MethodPrivilege>)(Collection<?>) meshLinker.findParents(
				privilege.getID(), Arrays.asList(cMethodPrivilege), null ) ;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Collection<Role> findLinkedRoles( User user ) {
		return (Collection<Role>)(Collection<?>) meshLinker.findParents(
				user.getID(), Arrays.asList(cRole), Arrays.asList(AuthLink.class) ) ;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Set<Role> findGrantedRoles( User user ) {
		return (Set<Role>)(Set<?>) meshLinker.findAncestors(
				user, Arrays.asList(cRole), Arrays.asList(AuthLink.class) ) ;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Collection<Role> findLinkedRoles( Role role ) {
		return (Collection<Role>)(Collection<?>) meshLinker.findParents(
				role.getID(), Arrays.asList(cRole), Arrays.asList(AuthLink.class) ) ;
	}
	@SuppressWarnings("unchecked")
	@Override
	public Set<Role> findGrantedRoles(Role role) {
		return (Set<Role>)(Set<?>) meshLinker.findAncestors(
				role, Arrays.asList(cRole), Arrays.asList(AuthLink.class) ) ;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Collection<User> findUsersByLinked( Role role ) {
		return (Collection<User>)(Collection<?>) meshLinker.findChildren(
				role.getID(), Arrays.asList(cUser), Arrays.asList(AuthLink.class) ) ;
	}
	@Override
	@SuppressWarnings("unchecked")
	public Set<User> findUsersByGranted( Role role ) {
		return (Set<User>)(Set<?>) meshLinker.findDescendants(
				role, Arrays.asList(cUser), Arrays.asList(AuthLink.class) ) ;
	}

	@Override
	public Collection<User> findUsersByGrantedDataGroup(String dataGroup) {
		Collection<User> users = this.findAllUsers() ;
		List<User> ret = new ArrayList<User>();
		for( User user : users ) {
			if (user.getGrantedDataRoles().contains(dataGroup)) {
				ret.add(user) ;
			}
		}
		return ret ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> T findNodeByID( String id, Class<? extends Node> type ) {
		return (T) meshLinker.findNodeByID( id ) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T> T findNodeByName( String name, Class<? extends Node> type ) {
		return (T) meshLinker.findNodeByName(type, name) ;
	}

	//======================================================

	@Override
	public User findUserByAccount(String account) {
		Collection<Node> users = meshLinker.findNodesByAttribute( cUser, "account", account) ;
		if ( users == null || users.size() == 0 )
			return null;
		if ( users.size() != 1 )
			throw new RuntimeException( "return User more than one" ) ;
		return (User) users.iterator().next() ;
	}

	//====================================================================================

	@Override
	public boolean hasPermission(User user, Application app) {
		Set<Node> objs = meshLinker.findAncestors( user
				, Arrays.asList( cApplication )
				, Arrays.asList( AuthLink.class) ) ;
		if ( objs.contains( app) )
			return true ;
		else
			return false ;
	}

	@Override
	public boolean hasPermission(User user, ProgramGroup pg) {
		Set<Node> objs = meshLinker.findAncestors( user
				, Arrays.asList( cProgramGroup )
				, Arrays.asList( AuthLink.class ) ) ;
		if ( objs.contains( pg ) )
			return true ;
		else
			return false ;
	}

	@Override
	public boolean hasPermission(User user, Program program) {
		Set<Node> objs = meshLinker.findAncestors( user
				, Arrays.asList( cProgram )
				, Arrays.asList( AuthLink.class ) ) ;
		if ( objs.contains( program ) )
			return true ;
		else
			return false ;
	}

	@Override
	public boolean hasPermission(User user, Privilege privilege) {
		Set<Node> objs = meshLinker.findAncestors( user
				, Arrays.asList( cPrivilege )
				, Arrays.asList( AuthLink.class ) ) ;
		if ( objs.contains( privilege ) )
			return true ;
		else
			return false ;
	}

	@Override
	public boolean hasPermission(User user, MethodPrivilege mp) {
		Set<Node> objs = meshLinker.findAncestors( user
				, Arrays.asList( cMethodPrivilege )
				, Arrays.asList( AuthLink.class ) );
		if ( objs.contains( mp ) )
			return true ;
		else
			return false ;
	}

	@Override
	public boolean hasPermission(User user, Role role) {
		Set<Node> objs = meshLinker.findAncestors( user
				, Arrays.asList( cRole )
				, Arrays.asList( AuthLink.class ) ) ;
		if ( objs.contains( role ) )
			return true ;
		else
			return false ;
	}

	@Override
	public boolean hasPermission(Role role, Privilege privilege) {
		Collection<Node> objs = meshLinker.findAncestors( role
				, Arrays.asList( cPrivilege )
				, Arrays.asList( AuthLink.class ) ) ;
		if ( objs.contains( privilege ) )
			return true ;
		else
			return false ;
	}

	@Override
	public List<Menu> findMenuTree( Application app ) {
		List<Menu> list = new ArrayList<Menu>() ;
		meshLinker.traceDescendants(app
				,Arrays.asList( cProgramGroup, cProgram, cPrivilege)
				,Arrays.asList( AuthLink.class )
				,new EventHandler() {
			private String programGroup = null;
			private String program = null;
			@Override
			public boolean event(int level, Link link, Node node) {
				if ( node instanceof ProgramGroup ) {
					programGroup = ((ProgramGroup)node).getName() ;
				} else if ( node instanceof Program ) {
					program = ((Program)node).getName() ;
				} else if ( node instanceof Privilege ) {
					Menu up = new Menu() ;
					up.setProgramGroup( programGroup );
					up.setProgram( program );
					up.setPrivilege(((Privilege)node).getName()) ;
					list.add( up ) ;
				} else {
					return false ;
				}
				return true;
			}
		});
		return list ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Set<Privilege> findGrantedPrivileges( User user ) {
		return (Set<Privilege>) (Set<?>) meshLinker.findAncestors( user
				, Arrays.asList( cPrivilege )
				, Arrays.asList( AuthLink.class ) ) ;
	}

	@SuppressWarnings("unchecked")
	@Override
	public Set<Privilege> findGrantedPrivileges( Role role ) {
		return (Set<Privilege>) (Set<?>) meshLinker.findAncestors( role
				, Arrays.asList( cPrivilege )
				, Arrays.asList( AuthLink.class ) ) ;
	}

	@Override
	public List<Menu> findMenusByUser( String apName, User user ) {
		Application app = (Application) this.findNodeByName( apName, cApplication ) ;
		if ( app == null )
			throw new NotFoundException("app '" + apName + "' not found") ;
		List<Menu> list = findMenuTree( app ) ;
		Set<String> privilegeStrs = new HashSet<String>() ;
		Set<Privilege> privileges = findGrantedPrivileges( user ) ;
		for( Privilege p : privileges ) {
			privilegeStrs.add( p.getName() ) ;
		}
		for( Menu menu : list ) {
			if ( privilegeStrs.contains( menu.getPrivilege() ) ) {
				menu.setEnabled(true);
			} else {
				menu.setEnabled(false);
			}
		}
		return list ;
	}

	@Override
	public List<Menu> findMenusByRole( String apName, Role role ) {
		Application app = (Application) this.findNodeByName( apName, cApplication ) ;
		if ( app == null )
			throw new NotFoundException("app '" + apName + "' not found") ;
		List<Menu> list = findMenuTree( app ) ;
		Set<String> privilegeStrs = new HashSet<String>() ;
		Set<Privilege> privileges = findGrantedPrivileges( role ) ;
		for( Privilege p : privileges ) {
			privilegeStrs.add( p.getName() ) ;
		}
		for( Menu menu : list ) {
			if ( privilegeStrs.contains( menu.getPrivilege() ) ) {
				menu.setEnabled(true);
			} else {
				menu.setEnabled(false);
			}
		}
		return list ;
	}

	@Override
	@Transactional
	public void updatePermissionByRole( Role role, Collection<Menu> menus ) {
		if ( meshLinker.findNodeByID(role.getID()) == null ) {
			throw new NotFoundException( "role not found" + role ) ;
		}
		Collection<Node> parents = meshLinker.findParents( role.getID(), Arrays.asList(Privilege.class), null ) ;
		for( Node n : parents ) {
			meshLinker.removeLinks( role.getID(), n.getID() );
		}
		for( Menu menu : menus ) {
			if ( menu.isEnabled() ) {
				Node n = meshLinker.findNodeByName( Privilege.class, menu.getPrivilege() ) ;
				meshLinker.addLink( n.getID(), role.getID(), new AuthLink() );
			}
		}
	}

	//===================================================================================

	@Override
	public void create(DataObject dataObject) {
		if ( dataObject.getId() == null )
			throw new java.lang.IllegalArgumentException ("id of DataObject is null");
		if ( dataObject.getType() == null )
			throw new java.lang.IllegalArgumentException ("type of DataObject is null");
		if ( dataObject.getAccount() == null )
			throw new java.lang.IllegalArgumentException ("account of DataObject is null");
		if ( dataObject.getGroupName() == null )
			throw new java.lang.IllegalArgumentException ("groupName of DataObject is null");
		try {
			dataObjectDAO.create( dataObject );
		} catch (org.springframework.dao.DuplicateKeyException ex) {
			throw new DuplicateException(ex.getMessage() ) ;
		}
	}

	@Override
	public void removeDataObject(String objectID) {
		dataObjectDAO.deleteByPK( objectID );
	}

	@Override
	@Transactional
	public void updateDataObject(DataObject dataObject) {
		if ( dataObject.getId() == null )
			throw new java.lang.IllegalArgumentException ("id of DataObject is null");
		if ( dataObject.getType() == null )
			throw new java.lang.IllegalArgumentException ("type of DataObject is null");
		if ( dataObject.getAccount() == null )
			throw new java.lang.IllegalArgumentException ("account of DataObject is null");
		if ( dataObject.getGroupName() == null )
			throw new java.lang.IllegalArgumentException ("groupName of DataObject is null");
		dataObjectDAO.deleteByPK( dataObject.getId() );
		dataObjectDAO.create( dataObject );
	}

	@Override
	public DataObject findDataObject(String objectId) {
		return dataObjectDAO.findByPK( DataObject.class, objectId ) ;
	}
	@Override
	public Collection<DataObject> findDataObjectByAccount(String account) {
		SQLWhere where = new SQLWhere() ;
		where.and( "account=?", account );
		return dataObjectDAO.findByFilter(DataObject.class, where);
	}
	@Override
	public Collection<String> findGrantedObjects( String type, String account, Set<String> grantedDataRoles, int right ) {
		if (right < 0 || right > 9 )
			throw new RuntimeException("right range error");

		if ( grantedDataRoles.contains("ALLDATA")) {
			SQLWhere where = new SQLWhere() ;
			where.and( "type=?", type ) ;
			return dataObjectDAO.findIDsByFilter(where) ;
		}
		if ( grantedDataRoles.size() == 0 ) {
			SQLWhere where = new SQLWhere() ;
			where.and( "type=?", type )
				.andGroup()
					.orGroup()
						.and( "account=?", account )
						.and( "u_" + right + "=?", 1 )
						.endGroup()
					.orGroup()
						.and( "account <>?", account )
						.and( "o_" + right + "=?", 1 )
						.endGroup()
					.endGroup();
			return dataObjectDAO.findIDsByFilter( where) ;
		} else {
			SQLWhere where = new SQLWhere() ;
			where.and( "type=?", type )
				.andGroup()
					.orGroup()
						.and( "account=?", account )
						.and( "u_" + right + "=?", 1 )
						.endGroup()
					.orGroup()
						.and( "group_name IN (?)", grantedDataRoles )
						.and( "g_" + right + "=?", 1 )
						.endGroup()
					.orGroup()
						.and( "account <>?", account )
						.and( "group_name NOT IN (?)", grantedDataRoles )
						.and( "o_" + right + "=?", 1 )
						.endGroup()
					.endGroup();
			return dataObjectDAO.findIDsByFilter( where) ;
		}
	}

	@Override
	public ObjectRight findObjectPermission(User user, String objectId) {
		DataObject dataObject = dataObjectDAO.findByPK( DataObject.class, objectId ) ;
		return new ObjectRight(
				dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 0)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 1)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 2)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 3)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 4)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 5)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 6)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 7)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 8)
				,dataObject.hasPermission(user.getAccount(), user.getGrantedDataRoles(), 9)
				) ;
	}

	@Override
	public Collection<String> findGrantedObjects( String type, User user, int right ) {
		return findGrantedObjects( type, user.getAccount(), user.getGrantedDataRoles(), right ) ;
	}

	@Override
	public String dumpDescendants(Node node, Collection<Class<? extends Node>> nodeClass, Collection<Class<? extends Link>> linkClass) {
		return meshLinker.dumpDescendants(node, nodeClass, linkClass) ;
	}
	@Override
	public String dumpAncestors(Node node, Collection<Class<? extends Node>> nodeClass, Collection<Class<? extends Link>> linkClass) {
		return meshLinker.dumpAncestors(node, nodeClass, linkClass) ;
	}

	@Override
	public String dumpNodes() {
		return meshLinker.dumpNodes() ;
	}

	@Override
	public String dumpLinks() {
		return meshLinker.dumpLinks() ;
	}

	@Override
	public Collection<String> findAllDataGroup(Session session) {
		Collection<String> dgs = new HashSet<String>();
		for(User user:findAllUsers()) {
			dgs.add(user.getDefaultDataRole());
			for(String dg:user.getGrantedDataRoles()) {
				dgs.add(dg);
			}
		}
		return dgs;
	}

	@Override
	public void transferUserGrantedObjects(String sourceUserAccount, String destUserAccount) {
		String sql = "UPDATE data_object SET account = ? WHERE account = ? ;";
		jdbcTemplate.update(sql,destUserAccount,sourceUserAccount);
	}

	@Override
	public void transferGroupGrantedObjects(String sourceGroup, String destGroup) {
		String sql = "UPDATE data_object SET group_name = ? WHERE group_name = ? ;";
		jdbcTemplate.update(sql,destGroup,sourceGroup);
	}


}
