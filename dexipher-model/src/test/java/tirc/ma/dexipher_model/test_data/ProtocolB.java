package tirc.ma.dexipher_model.test_data;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Component;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.ProtocolBeadDef;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;

@Component
public class ProtocolB implements TestDataCreator {
	@Resource private ProtocolModel protocolModel ;

	public void create( Session session, String id ) {
		Protocol protocol = new Protocol() ;
		protocol.setId( id );
		protocol.setProtocolName( id + "_name");
		protocol.setPanelId("panelB1");
		protocol.setProtocolDesc( id + " description");
		protocol.setProtocolType( EProtocolType.QUALITATIVE );
		protocol.setConditions( new String[] {"ZG_6 >= 5000","ZG_6 <=10000"} );
		List<ProtocolBeadDef> beadDefs = new ArrayList<ProtocolBeadDef>() ;
		protocol.setBeadDefs( beadDefs );

		beadDefs.add( new ProtocolBeadDef() );
		beadDefs.get(beadDefs.size()-1).setMaskId( "ZG_6" );
		beadDefs.get(beadDefs.size()-1).setBeadType( EBeadType.CONTROL );
		beadDefs.get(beadDefs.size()-1).setBeadDesc( "a" );
		beadDefs.get(beadDefs.size()-1).setStandardUnit("ml");
		beadDefs.get(beadDefs.size()-1).setControlUnit("ul");
		beadDefs.get(beadDefs.size()-1).setStandardConcentration( null );
		beadDefs.get(beadDefs.size()-1).setControlConcentration( null );

		beadDefs.add( new ProtocolBeadDef() );
		beadDefs.get(beadDefs.size()-1).setMaskId( "ZP_24" );
		beadDefs.get(beadDefs.size()-1).setBeadType( EBeadType.BLANK );
		beadDefs.get(beadDefs.size()-1).setBeadDesc( "b" );
		beadDefs.get(beadDefs.size()-1).setStandardUnit("ml");
		beadDefs.get(beadDefs.size()-1).setControlUnit("ul");
		beadDefs.get(beadDefs.size()-1).setStandardConcentration(null);
		beadDefs.get(beadDefs.size()-1).setControlConcentration(null);

		protocolModel.create(session, protocol);
	}
}
