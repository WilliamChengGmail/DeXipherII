package tirc.ma.dexipher_model;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.jdbc.core.JdbcTemplate;

import tirc.authority.Session;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.SQLWhere;

public class CalibrationModelImpl implements CalibrationModel {
	@Resource private GenericsDAO calibrationEncDAO ;
	@Resource private JdbcTemplate jdbcTemplate ;
	@Resource private GenericsDAO calibrationDAO ;
	@Resource private LogModel logModel;
	@Override
	public void createEnc( Session session, CalibrationEnc calibrationEnc ) {
		calibrationEncDAO.create( calibrationEnc );

		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CREATE,CalibrationEnc.class,calibrationEnc.getId(),"calibrationEnc",
		//		"instrumentModel:"+calibrationEnc.getInstrumentModel()+", lotId1:"+calibrationEnc.getLotId1()+", lotId2:"+calibrationEnc.getLotId2());
	
		//#606 - Log訊息及Report支援多國語系
		//message: "{0} create calibrationEnc(instrumentModel:{1}, lotId1:{2}, lotId2:{3})"
		String note = String.format("@@auditlog.create_calibenc,%s,%s,%s,%s", session.getAccount(),
				calibrationEnc.getInstrumentModel(),
				calibrationEnc.getLotId1(),
				calibrationEnc.getLotId2());		
		logModel.create(session,null,EAction.CREATE,CalibrationEnc.class,calibrationEnc.getId(),"calibrationEnc",note);
	
	}

	@Override
	public CalibrationEnc findById( Session session, String id ) {
		return calibrationEncDAO.findByPK( CalibrationEnc.class, id ) ;
	}

	@Override
	public CalibrationEnc findEnc( Session session, String instrumentModel, int lotId1, int lotId2 ) {
		SQLWhere where = new SQLWhere() ;
		where.and( "instrument_model=?", instrumentModel ) ;
		where.and( "lot_id1=?", lotId1 ) ;
		where.and( "lot_id2=?", lotId2 ) ;
		List<CalibrationEnc> list = calibrationEncDAO.findByFilter( CalibrationEnc.class, where) ;
		if ( list != null && list.size() > 0 ) {
			return list.get(0) ;
		}
		return null;
	}

	@Override
	public List<String> findAllEncIds( Session session ) {
		return calibrationEncDAO.findAllIDs("expiration_date desc") ;
	}

	@Override
	public Calibration findCalibrationByID( Session session, String id ) {
		return calibrationDAO.findByPK( Calibration.class, id ) ;
	}

	@Override
	public List<Calibration> findCalibrations( Session session, String instrumentModel, String instrumentSN ) {
		SQLWhere where = new SQLWhere() ;
		where.and( "instrument_model=?", instrumentModel ) ;
		where.and( "instrument_sn=?", instrumentSN ) ;
		return calibrationDAO.findByFilter( Calibration.class, where, "created_ts desc" ) ;
	}

	@Override
	public void createCalibration( Session session, Calibration calibration ) {
		calibration.setCreatorId( session.getAccount() );
		calibration.setCreatorName( session.getUserName() );
		calibrationDAO.create(calibration);
		
		//*********log*********
		//#606 - Log訊息及Report支援多國語系
		//logModel.create(session,null,EAction.CREATE,Calibration.class,calibration.getId(),"calibration",
		//		"blank:"+calibration.getCalibrationBlank()+", factor:"+calibration.getCalibrationFactor());

		//#606 - Log訊息及Report支援多國語系
		//message: "{0} create calibration(blank:{1}, factor:{2})"
		String note = String.format("@@auditlog.create_calib,%s,%s,%s", session.getAccount(),calibration.getCalibrationBlank(),calibration.getCalibrationFactor());		
		logModel.create(session,null,EAction.CREATE,Calibration.class,calibration.getId(),"calibration",note);
	
	}
}
