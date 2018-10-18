package tirc.ma.dexipher_model.test_data;

import java.util.UUID;

import javax.annotation.Resource;

import org.springframework.stereotype.Component;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.User;
@Component
public class AdminA implements TestDataCreator{
	@Resource private AccountModel accountModel ;

	public void create( Session session, String id ) {
		User user = accountModel.findUserByAccount( session, id ) ;
		if ( user != null ) {
			accountModel.deleteUser( session, user.getID() );
		}
		user = new User() ;
		user.setID( UUID.randomUUID().toString() );
		user.setAccount( id );
		user.setUserName(id + " name");
		user.setPassword( id );
		user.setDefaultDataRole( "A" );
		user.getGrantedDataRoles().add("A") ;
		user.getGrantedDataRoles().add("ALLDATA") ;
		accountModel.createUser( session, user );
		Role role = accountModel.findRoleByName(session, "ADMIN" ) ;
		accountModel.grant( session, user, role ) ;
	}
}
