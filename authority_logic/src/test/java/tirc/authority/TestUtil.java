package tirc.authority;

public class TestUtil {

	public static void createTestData(AuthorityModel authModel){
		//create role
		Role role = new Role("Engineer");
		authModel.create(role);
		Role role2 = new Role("Staff");
		authModel.create(role2);
		Role role3 = new Role("Designer");
		authModel.create(role3);
		//create user
		User user = new User();
		user.setAccount("evan");
		user.setDefaultDataRole("Manager");
		user.setPassword("12345");
		authModel.create(user);
		User user2 = new User();
		user2.setAccount("sara");
		user2.setDefaultDataRole("saraDataRole");
		user2.setPassword("12345");
		authModel.create(user2);
		//create application
		Application app = new Application();
		app.setName("內部網站");
		authModel.create(app);
		Application app2 = new Application();
		app2.setName("測試網站");
		authModel.create(app2);
		//create program group
		ProgramGroup pg = new ProgramGroup();
		pg.setName("研發工作");
		authModel.create(pg);
		authModel.addLink(app, pg);
		ProgramGroup pg2 = new ProgramGroup();
		pg2.setName("行政管理");
		authModel.create(pg2) ;
		authModel.addLink(app, pg2);

		//create program
		Program program = new Program();
		program.setName("工作紀錄撰寫");
		authModel.create(program);
		Program program2 = new Program();
		program2.setName("員工每天工時");
		authModel.create(program2);
		//create privilege
		Privilege privilege = new Privilege();
		privilege.setName("工作紀錄撰寫EDIT");
		authModel.create( privilege );
		authModel.addLink(program, privilege);

		Privilege privilege2 = new Privilege();
		privilege2.setName("工作紀錄撰寫VIEW");
		authModel.create( privilege2 ) ;
		authModel.addLink(program, privilege2);

		//create method privilege
		MethodPrivilege mp = new MethodPrivilege();
		mp.setName("讀取工作日誌");
		authModel.create(mp);
		MethodPrivilege mp2 = new MethodPrivilege();
		mp2.setName("讀取工時");
		authModel.create(mp2);
		//create data object
		DataObject dataObject = new DataObject() ;
		dataObject.setGroupName("Manager");
		dataObject.setAccount(user.getAccount());
		dataObject.setType("assay");
		dataObject.setId("123456");
		dataObject.setUserPermission( 0, true );
		dataObject.setUserPermission( 1, true );
		dataObject.setUserPermission( 2, true );
		dataObject.setGroupPermission( 0, true );
		dataObject.setGroupPermission( 1, true );
		dataObject.setGroupPermission( 2, false );
		dataObject.setOtherPermission( 0, false );
		dataObject.setOtherPermission( 1, false );
		dataObject.setOtherPermission( 2, true );

		authModel.create(dataObject);
		//add link
		authModel.addLink(mp, privilege );
		authModel.addLink(pg, program);

		authModel.addLink(privilege, role); // role & privilege
		authModel.addLink(role2, role); // role & role

		authModel.addLink(role, user); // user & role
	}
}
