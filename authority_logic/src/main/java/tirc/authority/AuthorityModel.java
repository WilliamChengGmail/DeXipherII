package tirc.authority;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import tirc.tool.linker.Link;
import tirc.tool.linker.LinkHold;
import tirc.tool.linker.LinkerObject;
import tirc.tool.linker.Node;
import tirc.tool.linker.NodeHold;
/**
 *
 * @author Befoo
 *
 */
public interface AuthorityModel {

	/**
	 * Creates a new User.
	 * @param user a new User.
	 */
	public void create( User user ) ;

	/**
	 * Creates a new Role.
	 * @param role a new Role.
	 */
	public void create( Role role ) ;

	/**
	 * Creates a new Application.
	 * @param app a new Application..
	 */
	public void create( Application app ) ;

	/**
	 * Creates a new ProgramGroup.
	 * @param app an new ProgramGroup.
	 * @param pg a new ProgramGroup.
	 */
	public void create( ProgramGroup pg ) ;

	/**
	 * Creates a new Program.
	 * @param program a new Program.
	 */
	public void create( Program program ) ;

	/**
	 * Creates a new Privilege.
	 * @param program a new Privilege.
	 * @param privilege a new Privilege.
	 */
	public void create( Privilege privilege ) ;

	/**
	 * Creates a new MethodPrivilege.
	 * @param mp a new MethodPrivilege.
	 */
	public void create( MethodPrivilege mp ) ;

	/**
	 * Adds a ProgramGroup to the Application.
	 * @param parent an existing Application
	 * @param child an existing ProgramGroup
	 */
	public void addLink(Application parent, ProgramGroup child) ;
	public void addLink(ProgramGroup owner, Program program ) ;
	public void addLink(Program parent, Privilege child) ;
	public void addLink(MethodPrivilege parent, Privilege child);
	public void addLink(Privilege parent, Role child) ;
	public void addLink(Role parent, User User) ;
	public void addLink(Role parent, Role child) ;

	/**
	 * Removes a Program from the ProgramGroup.
	 * @param parent an existing ProgramGroup
	 * @param child an existing Program
	 */
	public void removeLinks(Application parent, ProgramGroup child) ;
	public void removeLinks(ProgramGroup parent, Program child ) ;
	public void removeLinks(Program parent, Privilege child) ;
	public void removeLinks(MethodPrivilege parent, Privilege child);
	public void removeLinks(Privilege parent, Role child) ;
	public void removeLinks(Role parent, User child) ;
	public void removeLinks(Role parent, Role child) ;

	/**
	 * Creates a new DataObject.
	 * @param dataObject a new DataObject.
	 */
	public void create( DataObject dataObject ) ;

	/**
	 * Removes an existing User.
	 * <P>The UID of the DataObject will be changed to User Admin if the data was created by that user.
	 * @param user an existing User
	 */
	public void remove( User user ) ;

	/**
	 * Removes an existing Role.
	 * @param role an existing Role
	 */
	public void remove( Role role ) ;

	/**
	 * Removes an existing Application.
	 * @param app an existing Application
	 */
	public void remove( Application app ) ;

	/**
	 * Removes an existing ProgramGroup.
	 * @param pg an existing ProgramGroup
	 */
	public void remove( ProgramGroup pg ) ;

	/**
	 * Removes an existing Program.
	 * @param program an existing Program
	 */
	public void remove( Program program ) ;

	/**
	 * Removes an existing Privilege.
	 * @param privilege an existing Privilege
	 */
	public void remove( Privilege privilege ) ;

	/**
	 * Removes an existing MethodPrivilege.
	 * @param mp an existing MethodPrivilege
	 */
	public void remove( MethodPrivilege mp ) ;

	/**
	 * Removes an existing DataObject.
	 * @param objectID an existing DataObject
	 */
	public void removeDataObject( String objectID ) ;

	/**
	 * Updates an existing User.
	 * @param user an existing User with new attributes
	 */
	public void update( User user ) ;

	/**
	 * Updates an existing Role.
	 * @param role an existing Role with new attributes
	 */
	public void update( Role role ) ;

	/**
	 * Updates an existing Application.
	 * @param app an existing Application with new attributes
	 */
	public void update( Application app ) ;

	/**
	 * Updates an existing ProgramGroup.
	 * @param pg an existing ProgramGroup with new attributes
	 */
	public void update( ProgramGroup pg ) ;

	/**
	 * Updates an existing Program.
	 * @param program an existing Program with new attributes
	 */
	public void update( Program program ) ;

	/**
	 * Updates an existing Privilege.
	 * @param privilege an existing Privilege with new attributes
	 */
	public void update( Privilege privilege ) ;

	/**
	 * Updates an existing MethodPrivilege.
	 * @param mp an existing MethodPrivilege with new attributes
	 */
	public void update( MethodPrivilege mp ) ;

	/**
	 * Updates an existing DataObject.
	 * @param dataObject an existing DataObject with new attributes
	 */
	public void updateDataObject( DataObject dataObject ) ;

	/**
	 * Finds the node that matches the supplied id.
	 * @param id the name of the object
	 * @return the User to which the specified id is mapped, or null if this model contains no mapping for the id
	 */
	public <T> T findNodeByID( String id, Class<? extends Node> type ) ;

	/**
	 * Finds the node that matches the supplied id.
	 * @param id the name of the object
	 * @return the Role to which the specified id is mapped, or null if this model contains no mapping for the id
	 */
	public <T> T  findNodeByName( String name, Class<? extends Node> type ) ;

	/**
	 * Finds the User that matches the supplied account.
	 * @param account the name of the User
	 * @return the User to which the specified account is mapped, or null if this model contains no mapping for the account
	 */
	public User findUserByAccount( String account ) ;

	/**
	 * Finds the DataObject that matches the id.
	 * @param objectId the id of the DataObject
	 * @return the DataObject to which the specified name is mapped, or null if this model contains no mapping for the name
	 */
	public DataObject findDataObject( String objectId ) ;

	/**
	 * Returns all Users.
	 * @return a collection view of the Users contained in this model.
	 */
	public Collection<User> findAllUsers() ;

	/**
	 * Returns all Roles.
	 * @return a collection view of the Roles contained in this model.
	 */
	public Collection<Role> findAllRoles() ;

	/**
	 * Returns all Applications.
	 * @return a collection view of the Applications contained in this model.
	 */
	public Collection<Application> findAllApplications() ;

	/**
	 * Returns all ProgramGroups.
	 * @return a collection view of the ProgramGroups contained in this model.
	 */
	public Collection<ProgramGroup> findAllProgramGroups() ;

	/**
	 * Returns all Programs.
	 * @return a collection view of the Programs contained in this model.
	 */
	public Collection<Program> findAllPrograms() ;

	/**
	 * Returns all Privileges.
	 * @return a collection view of the Privileges contained in this model.
	 */
	public Collection<Privilege> findAllPrivileges() ;

	/**
	 * Returns all MethodPrivileges.
	 * @return a collection view of the MethodPrivileges contained in this model.
	 */
	public Collection<MethodPrivilege> findAllMethodPrivileges() ;

	//=======================================================================
	public List<Menu> findMenuTree( Application app ) ;
	public List<Menu> findMenusByUser( String apName, User user ) ;
	public List<Menu> findMenusByRole( String apName, Role role ) ;
	public void updatePermissionByRole( Role role, Collection<Menu> menus ) ;

	//=======================================================================

	/**
	 * Query the users who are granted the specified data permissions
	 * @param dataGroup
	 * @return
	 */
	Collection<User> findUsersByGrantedDataGroup(String dataGroup);

	/**
	/**
	 * Finds the Roles that is granted by that user
	 * @param user an existing User
	 * @return a collection view of the Roles
	 */
	public Collection<Role> findGrantedRoles( User user ) ;
	/**
	 * Finds the Roles that is granted by supplied Role.
	 * @param role an existing role
	 * @return a collection view of the Roles
	 */
	public Collection<Role> findGrantedRoles( Role role ) ;


	/**
	 * Finds the Privileges that is granted by that Role.
	 * @param role an existing Role
	 * @return a collection view of the Privileges
	 */
	public Set<Privilege> findGrantedPrivileges( Role role ) ;

	public Set<Privilege> findGrantedPrivileges( User user ) ;

	/**
	 * Returns true if the supplied User has the specified permission.
	 * @param user an existing user
	 * @param app permission
	 * @return true if the supplied User has the specified permission
	 */
	public boolean hasPermission( User user, Application app );

	/**
	 * Returns true if the supplied User has the specified permission.
	 * @param user an existing user
	 * @param pg permission
	 * @return true if the supplied User has the specified permission
	 */
	public boolean hasPermission( User user, ProgramGroup pg );

	/**
	 * Returns true if the supplied User has the specified permission.
	 * @param user an existing user
	 * @param program permission
	 * @return true if the supplied User has the specified permission
	 */
	public boolean hasPermission( User user, Program program );

	/**
	 * Returns true if the supplied User has the specified permission.
	 * @param user an existing user
	 * @param privilege permission
	 * @return true if the supplied User has the specified permission
	 */
	public boolean hasPermission( User user, Privilege privilege );

	/**
	 * Returns true if the supplied User has the specified permission.
	 * @param user an existing user
	 * @param mp permission
	 * @return true if the supplied User has the specified permission
	 */
	public boolean hasPermission( User user, MethodPrivilege mp );

	/**
	 * Returns true if the supplied User has the specified permission.
	 * @param user an existing user
	 * @param role permission
	 * @return true if the supplied User has the specified permission
	 */
	public boolean hasPermission( User user, Role role );

	/**
	 * Gets the permission information of the DataObject.
	 * @param user an existing User
	 * @param objectId the id of the DataObject
	 * @return true if the supplied User has the specified permission
	 */
	public ObjectRight findObjectPermission( User user, String objectId );

	//===================================================================

	/**
	 * Finds the all ProgramGroups under the Application.
	 * @param app an existing Application
	 * @return a Collection view of the ProgramGroupss
	 */
	public Collection<ProgramGroup> findProgramGroups( Application app ) ;

	/**
	 * Finds the all Programs under the ProgramGroup.
	 * @param group an existing ProgramGroup
	 * @return a Collection view of the Programs
	 */
	public Collection<Program> findPrograms( ProgramGroup group ) ;

	/**
	 * Finds the all Privileges used by Program.
	 * @param program an existing Program
	 * @return a Collection view of the Privileges
	 */
	public Collection<Privilege> findPrivileges( Program program ) ;

	/**
	 * Finds the MethodPrivileges used by Privilege.
	 * @param privilege an existing Privilege
	 * @return a Collection view of the MethodPrivileges
	 */
	public Collection<MethodPrivilege> findMethodPrivileges( Privilege privilege ) ;

	/**
	 * Create a application if the application does not exist
	 * Create a mainMenu if the programGroup does not exist
	 * Create a subMenu if the program does not exist
	 * Create a privilege if the privilege does not exist
	 * @param application
	 * @param mainMenu
	 * @param subMenu
	 * @param privilegeName
	 */
	void forceCreatePrivilege(String application, String mainMenu, String subMenu, String privilegeName);

	/**
	 * Create a object by command line
	 * Syntax : <Command> para1,para2,para2
	 * #CreateFunction  Application,MainMenu,SubMenu,Function
	 * @param cmdLines
	 */
	void createByCommand(List<String> cmdLines);

	void setApplicationClass(Class<? extends Application> cApplication);

	void setProgramGroupClass(Class<? extends ProgramGroup> cProgramGroup);

	void setProgramClass(Class<? extends Program> cProgram);

	void setPrivilegeClass(Class<? extends Privilege> cPrivilege);

	void setMethodPrivilegeClass(Class<? extends MethodPrivilege> cMethodPrivilege);

	void setRoleClass(Class<? extends Role> cRole);

	void setUserClass(Class<? extends User> cUser);

	public String dumpDescendants(Node node, Collection<Class<? extends Node>> nodeClass, Collection<Class<? extends Link>> linkClass) ;
	public String dumpAncestors(Node node, Collection<Class<? extends Node>> nodeClass, Collection<Class<? extends Link>> linkClass) ;

	String dumpNodes();

	String dumpLinks();


	Collection<String> findGrantedObjects(String objectType, User user, int right);

	boolean hasPermission(Role role, Privilege privilege);

	Collection<String> findGrantedObjects(String type, String uid, Set<String> grantedDataRoles, int right);

	Collection<Role> findLinkedRoles(User user);

	Collection<Role> findLinkedRoles(Role role);

	Collection<User> findUsersByLinked(Role role);

	Collection<User> findUsersByGranted(Role role);

	void refresh();

	Collection<DataObject> findDataObjectByAccount(String account);

	public Collection<String> findAllDataGroup(Session session);

	public void transferUserGrantedObjects(String sourceUserAccount, String destUserAccount);

	public void transferGroupGrantedObjects(String sourceGroup, String destGroup);

}
