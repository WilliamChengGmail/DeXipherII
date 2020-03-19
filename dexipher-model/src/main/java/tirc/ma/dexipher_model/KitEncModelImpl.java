package tirc.ma.dexipher_model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.annotation.Resource;

import tirc.authority.Session;
import tirc.ma.dexipher_config.ServerSettings;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.tool.rdbasst.GenericsDAO;

public class KitEncModelImpl implements KitEncModel {
	@Resource private GenericsDAO kitEncDAO ;
	@Resource private LogModel logModel;
	@Override
	public void create( Session session, KitEnc kitEnc ) {
		kitEncDAO.create( kitEnc );
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CREATE,KitEnc.class,kitEnc.getId(),"kitEnc",
		//		"kitId:"+kitEnc.getKitId()+", lotId1:"+kitEnc.getLotId1()+", lotId2:"+kitEnc.getLotId2());
		
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} create kitEnc (kitId:{1}, lotId1:{2}, lotId2:{3})"
		String note = String.format("@@auditlog.create_kitenc,%s,%s,%s,%s", session.getAccount(),kitEnc.getKitId(),kitEnc.getLotId1(),kitEnc.getLotId2());				
		logModel.create(session,null,EAction.CREATE,KitEnc.class,kitEnc.getId(),"kitEnc",note);
	}

	@Override
	public List<String> findAllKitEncIds( Session session ) {
		return kitEncDAO.findAllIDs( "expiration_date desc" ) ;
	}

	@Override
	public KitEnc findByID( Session session, String id ) {
		return kitEncDAO.findByPK(KitEnc.class, id) ;
	}
	
	@Override
	public void deleteById( Session session, String id ) {
		//*********log*********
		KitEnc kitEnc = findByID(session, id);
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.DELETE,KitEnc.class,null,"kitEnc",
		//		"kitId:"+kitEnc.getKitId()+", lotId1:"+kitEnc.getLotId1()+", lotId2:"+kitEnc.getLotId2());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} delete kitEnc(kitId:{1}, lotId1:{2}, lotId2:{3})"
		String note = String.format("@@auditlog.delete_kitenc,%s,%s,%s,%s", session.getAccount(),
				kitEnc.getKitId(),kitEnc.getLotId1(),kitEnc.getLotId2());
		logModel.create(session,null,EAction.DELETE,KitEnc.class,null,"kitEnc",note);

		kitEncDAO.deleteByPK(id);		
	}

	@Override
	public void uploadKitEnc(Session session, String id, InputStream is) throws IOException {
		KitEnc kitEnc = findByID(session,id);
		
		if(kitEnc == null)
			throw new DexipherModelException(Reason.KITENC_NOT_FOUND,id);
		
		String pathName = ServerSettings.getInstance().getKitEnc_location();
		File path = new File(pathName) ;
		path.mkdirs();
		
		String fileName = pathName+File.separator+kitEnc.getId()+".enc" ;
		File file = new File(fileName) ;
		if ( file.exists() ) {
			file.delete();
		}
		FileOutputStream fileOutputStream = new FileOutputStream(file);
        byte[] buffer = new byte[1024];
        int idx = 0;
        while ((idx = is.read(buffer)) != -1) {
                fileOutputStream.write(buffer, 0, idx);
        }
        is.close();
        fileOutputStream.close();
	}

	@Override
	public InputStream downloadKitEnc(Session session, String id) throws IOException {
		KitEnc kitEnc = findByID(session,id);
		if(kitEnc == null)
			throw new DexipherModelException(Reason.KITENC_NOT_FOUND,id);
		
		String fileName = ServerSettings.getInstance().getKitEnc_location() + File.separator + kitEnc.getId()+".enc";
		FileInputStream is = new FileInputStream( new File(fileName) ) ;
		return is;
	}
}
