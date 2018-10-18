package tirc.ma.dexipher_model;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.DexipherModelException.Reason;
import tirc.tool.rdbasst.GenericsDAO;
import tirc.tool.rdbasst.Identifier;

@Order(3)
@Aspect
public class AuthorityObjectFilterImpl implements AuthorityObjectFilter {
	private static final Logger logger = LoggerFactory.getLogger(AuthorityObjectFilterImpl.class) ;
	@Autowired	private AccountModel accountModel ;
	@Autowired private GenericsDAO assayDAO ;
	//@Pointcut("execution(public * tirc.ma.dexipher_model..*Model.create*(..))")
	//public void createPointcut(){}

	//@Around("createPointcut()")

	//-------------------------------------------------------------------------------------------------------------------------------------

	@Around("@annotation(AuthorityObjectQuery)")
	public Object QueryAuthorityObject(ProceedingJoinPoint pjp) throws Throwable {

    	Session session = (Session) pjp.getArgs()[0] ;
    	if (session == null ) {
    		throw new DexipherModelException(Reason.SESSION_ERROR, "session is null");
    	}

		Object object = pjp.proceed() ;
		if ( object == null ) {
			logger.debug("<<Filter Pass>> null {}.{}", pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
			return object;
		}
		boolean bALLDATA = false;
    	if ( session.getGrantedDataRoles() != null ) {
    		for( String dataRole : session.getGrantedDataRoles() ) {
    			if ( "ALLDATA".equals(dataRole) ) {
    				bALLDATA = true;
//    				logger.debug("<<Filter Pass>> ALLDATA {}.{}", pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
//    				return object ;
    			}
    		}
    	}

		Method method =  pjp.getTarget().getClass().getMethod( pjp.getSignature().getName(), ((MethodSignature)pjp.getSignature()).getParameterTypes() ) ;
    	String type = method.getAnnotation(AuthorityObjectQuery.class).type() ;
    	String identifier = method.getAnnotation(AuthorityObjectQuery.class).identifier() ;
    	
    	if ( object instanceof Collection ) {
			Collection<?> cs = (Collection<?>) object ;
			if ( cs.size() == 0 ) {
				logger.debug("<<Filter Pass>> size=0 {}.{}", pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName());
				return object ;
			}
			Collection<String> grantedObjects = accountModel.findGrantedObjects( type, session.getAccount(), session.getGrantedDataRoles(), EObjectRight.READ.ordinal() ) ;
			HashSet<String> set = new HashSet<String>() ;
			for( String s : grantedObjects ) {
				set.add( s ) ;
			}
			for( Iterator<?> iterator = cs.iterator(); iterator.hasNext(); ) {
				Object o = iterator.next();
				if ( o instanceof String ) {
					
					if (!checkLicense(session,(String)o) || (!bALLDATA && !set.contains(((String)o).trim())) ) {
						logger.debug("<<Filter Reject>> {} {}.{}", o, pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
						iterator.remove();
					}
				} else {
					String id = ((String) o.getClass().getMethod(identifier).invoke(o)).trim() ;
					logger.debug(id);
					logger.debug(set.toString());
					if (!checkLicense(session,id) || (!bALLDATA && !set.contains(id)) ) {
						logger.debug("<<Filter Reject>> {} {}.{}", o, pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
						iterator.remove();
					}
				}
			}
			return object ;
		}

    	String id = null;
    	if ( object instanceof String ) {
    		id = (String) object ;
    	} else {
    		id = (String) object.getClass().getMethod(identifier).invoke(object) ;
    	}

   		DataObject dataObject = accountModel.findDataObjectByID(session, id ) ;
		if ( dataObject == null ) {
			logger.debug("<<Filter Pass>> dataObject not found");
			//不應是空的，先放過
			return object ;
		} else {
			if (!checkLicense(session,id) || (!bALLDATA && 
					!dataObject.hasPermission( session.getAccount(), session.getGrantedDataRoles(), EObjectRight.READ.ordinal() ) ) )
				throw new DexipherModelException(Reason.PERMISSION_ERROR,type,id);
			
			logger.debug("<<Filter Pass>> {}  {}.{}", id, pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
		}
		return object ;
	}
	private boolean checkLicense(Session session, String id) {
		String license = session.getLicense();
		DataObject dataObject = accountModel.findDataObjectByID(session, id ) ;
		if ( dataObject == null ) {
			return true;
		}
		//RUO可看到全部資料，MD僅能看到Kit assay資料
		if(dataObject.getType().equals("Assay")) {
			Assay assay = assayDAO.findByPK(Assay.class, id);
			if((assay.getAnalyzerType() == EAnalyzerType.QUALITATIVE_KIT || 
					assay.getAnalyzerType() == EAnalyzerType.QUANTITATIVE_KIT) && 
					(license.equals("BASE") ) )
				return false;
			else if((assay.getAnalyzerType() == EAnalyzerType.QUALITATIVE_PROTOCOL || 
					assay.getAnalyzerType() == EAnalyzerType.QUANTITATIVE_PROTOCOL) && 
					( license.equals("MD") || license.equals("BASE") ) )
				return false;
		}
		return true;
	}
}
