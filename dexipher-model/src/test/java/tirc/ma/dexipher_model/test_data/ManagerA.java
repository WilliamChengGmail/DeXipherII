package tirc.ma.dexipher_model.test_data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.springframework.stereotype.Component;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.AssayModel;
import tirc.ma.dexipher_model.AssaySample;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAnalyzerType;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;
import tirc.ma.dexipher_model.Role;
import tirc.ma.dexipher_model.User;

@Component
public class ManagerA implements TestDataCreator {
	@Resource private AccountModel accountModel ;

	public void create( Session session, String id ) {
		User user = accountModel.findUserByAccount( session, id ) ;
		if ( user != null ) {
			accountModel.deleteUser( session, user.getID() );
		}
		user = new User() ;
		user.setID( UUID.randomUUID().toString() );
		user.setAccount( id );
		user.setUserName(id + " manager");
		user.setPassword( id );
		user.setDefaultDataRole( "A" );
		user.getGrantedDataRoles().add("A") ;
		user.getGrantedDataRoles().add("B") ;
		accountModel.createUser( session, user );
		Role role = accountModel.findRoleByName(session, "MANAGER" ) ;
		accountModel.grant( session, user, role ) ;
	}
}
