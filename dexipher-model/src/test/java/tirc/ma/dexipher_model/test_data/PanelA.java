package tirc.ma.dexipher_model.test_data;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Component;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAssayWellType;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.EAssayStatus;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.PanelModel;
import tirc.ma.dexipher_model.ProtocolModel;
import tirc.ma.dexipher_model.RawAssay;
import tirc.ma.dexipher_model.RawAssayModel;

@Component
public class PanelA implements TestDataCreator {
	@Resource private PanelModel panelModel ;

	public void create( Session session, String id ) {
		Panel panel = new Panel() ;
		panel.setId( id );
		panel.setPanelName( id + "_Name" );
		panel.setPanelDesc( id + "_Desc");
		List<PanelBead>panelBeads = new ArrayList<PanelBead>() ;
		panel.setPanelBeads( panelBeads );
		panelBeads.add( new PanelBead() );
		panelBeads.get(panelBeads.size()-1).setMaskId( "ZH_30" );
		panelBeads.get(panelBeads.size()-1).setBeadDesc( "1");
		panelBeads.get(panelBeads.size()-1).setBeadType( EBeadType.ANALYTE );
		panelBeads.add( new PanelBead() );
		panelBeads.get(panelBeads.size()-1).setMaskId( "ZQ_24" );
		panelBeads.get(panelBeads.size()-1).setBeadDesc( "2");
		panelBeads.get(panelBeads.size()-1).setBeadType( EBeadType.ANALYTE );
		panelBeads.add( new PanelBead() );
		panelBeads.get(panelBeads.size()-1).setMaskId( "ZG_6" );
		panelBeads.get(panelBeads.size()-1).setBeadDesc( "3");
		panelBeads.get(panelBeads.size()-1).setBeadType( EBeadType.CONTROL );
		panelBeads.add( new PanelBead() );
		panelBeads.get(panelBeads.size()-1).setMaskId( "ZP_24" );
		panelBeads.get(panelBeads.size()-1).setBeadDesc( "4");
		panelBeads.get(panelBeads.size()-1).setBeadType( EBeadType.BLANK );
		panelModel.create(session, panel);
	}
}
