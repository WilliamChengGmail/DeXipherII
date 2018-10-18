package tirc.ma.dexipher_adapter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javax.annotation.Resource;

import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.EBeadType;
import tirc.ma.dexipher_model.ELicense;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.PanelBead;
import tirc.ma.dexipher_model.PanelModel;
import tirc.tool.test_tool.CaseResultCollector;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
@FixMethodOrder(MethodSorters.NAME_ASCENDING)

public class PanelModelTest extends CaseResultCollector{
	private static final Logger logger = LoggerFactory.getLogger( PanelModelTest.class ) ;
	@Resource private AccountModel accountModel ;
	@Resource private PanelModel panelModel ;
	private Session session ;

	@Before
	public void init() {
		session = accountModel.createSession( AccountModel.PLEXBIO_ADMIN, AccountModel.PLEXBIO_ADMIN, ELicense.RUO, "123" ) ;
	}
	
	@Test
	@Transactional
	public void TC001() {
		logger.warn("*** createSession ***");
		assertNotNull(session);
		
		logger.warn("*** findAll ***");
		List<String> list = panelModel.findAll(session);
		assertNotNull(list);
		
		logger.warn("*** createPanel ***");
		Panel panel = new Panel() ;
		panel.setId("panelD2");
		panel.setPanelName( "panelD2_Name_UPDATE" );
		panel.setPanelDesc("panelD2_Desc");

		List<PanelBead>panelBeads = new ArrayList<PanelBead>() ;
		panel.setPanelBeads(panelBeads);

		PanelBead pb1 = new PanelBead() ;
		pb1.setMaskId("ZA_1");
		pb1.setBeadDesc("123 desc");
		pb1.setBeadType( EBeadType.ANALYTE );
		panelBeads.add(pb1) ;

		PanelBead pb2 = new PanelBead() ;
		pb2.setMaskId("ZA_10");
		pb2.setBeadDesc("234 desc");
		pb2.setBeadType( EBeadType.ANALYTE );
		panelBeads.add(pb2) ;
		
		panelModel.create(session, panel);
		
		logger.warn("*** findPanelByID ***");
		panel = panelModel.findByID(session,panel.getId());
		
		assertEquals(panel.getPanelName(),"panelD2_Name_UPDATE");
		
		logger.warn("*** existsByName ***");
		Boolean bExist = panelModel.existsByName(session,"panelD2_Name_UPDATE");
		
		assertEquals(true,bExist);
		
		logger.warn("*** findPanelByName ***");
		panel = panelModel.findByName(session,"panelD2_Name_UPDATE");
		assertNotNull(panel);
		
		logger.warn("*** updatePanel ***");
		panel.setPanelName("panelD2_Name");
		panelModel.update(session, panel);
		panel = panelModel.findByID(session,panel.getId());

		assertEquals("panelD2_Name",panel.getPanelName());

		logger.warn("*** removePanel ***");
		panelModel.delete(session, panel.getId());
		panel = panelModel.findByID(session,panel.getId());
		
		assertNull(panel);
		

	}
}
