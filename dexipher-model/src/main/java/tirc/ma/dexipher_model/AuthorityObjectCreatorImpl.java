package tirc.ma.dexipher_model;

import java.lang.reflect.Method;
import java.util.Collection;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.transaction.annotation.Transactional;

import tirc.authority.DataObject;
import tirc.authority.Session;
import tirc.ma.dexipher_model.DexipherModelException.Reason;


@Order(2)
@Aspect
public class AuthorityObjectCreatorImpl implements AuthorityObjectCreator {
	private static final Logger logger = LoggerFactory.getLogger(AuthorityObjectCreatorImpl.class) ;
	@Autowired	private AccountModel accountModel ;
	@Autowired	private LockModel lockModel ;

	@Transactional
	@Around("@annotation(AuthorityObjectCreate)")
	public Object create( ProceedingJoinPoint pjp ) throws Throwable{
    	if ( pjp.getArgs().length < 2  || !(pjp.getArgs()[0] instanceof Session) ) {
    		return pjp.proceed();
    	}

    	Method method =  pjp.getTarget().getClass().getMethod( pjp.getSignature().getName(), ((MethodSignature)pjp.getSignature()).getParameterTypes() ) ;
    	String type = method.getAnnotation(AuthorityObjectCreate.class).type() ;
    	String identifier = method.getAnnotation(AuthorityObjectCreate.class).identifier() ;
    	Session session = (Session) pjp.getArgs()[0] ;

    	String id = (String) pjp.getArgs()[1].getClass().getMethod(identifier).invoke(pjp.getArgs()[1]) ;

    	DataObject dataObject = new DataObject() ;
    	dataObject.setType( type );
    	dataObject.setId( id );
    	dataObject.setAccount( session.getAccount() );
    	dataObject.setGroupName( session.getDefaultDataRole() );
    	dataObject.setUserPermission( EObjectRight.READ.ordinal(), true );
    	dataObject.setUserPermission( EObjectRight.WRITE.ordinal(), true );
    	dataObject.setGroupPermission( EObjectRight.READ.ordinal(), true );
    	dataObject.setGroupPermission( EObjectRight.WRITE.ordinal(), true );
    	dataObject.setOtherPermission( EObjectRight.READ.ordinal(), false );
    	dataObject.setOtherPermission( EObjectRight.WRITE.ordinal(), false );

    	accountModel.createDataObject(session, dataObject );
    	Object obj = pjp.proceed() ;

		logger.debug("<<CREATE>>{} {}.{}", id, pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
    	return obj;
	}

//	@Transactional
//	@Around("@annotation(AuthorityObjectUpdate)")
//	public Object update( ProceedingJoinPoint pjp ) throws Throwable{
//    	if ( !(pjp.getArgs()[1] instanceof String ) ) {
//    		logger.warn("<<UPDATE type not support>> {}.{} ", pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName());
//    		return pjp.proceed() ;
//    	}
//    	Session session = (Session) pjp.getArgs()[0] ;
//    	String id = (String) pjp.getArgs()[1] ;
//    	
//    	if(pjp.getSignature().getName().equals("deleteUser")) {
//    		User user = accountModel.findUserByID(session, id);
//        	if(user != null) {
//        		Collection<DataObject> objs= accountModel.findDataObjectByAccount(user.getAccount());
//        		for(DataObject obj:objs) {
//                	obj.setAccount( session.getAccount() );
//                	obj.setGroupName( session.getDefaultDataRole() );
//                	accountModel.updateDataObject(session, obj );	
//        		}
//        	}
//    	}
//    	Object obj = pjp.proceed() ;
//		logger.debug("<<UPDATE>> {} {}.{} ", id, pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
//    	return obj;
//	}
	
	@Transactional
	@Around("@annotation(AuthorityObjectExecute)")
	public Object ExecuteAuthorityObject(ProceedingJoinPoint pjp) throws Throwable {
		
    	Session session = (Session) pjp.getArgs()[0] ;
		Method method =  pjp.getTarget().getClass().getMethod( pjp.getSignature().getName(), ((MethodSignature)pjp.getSignature()).getParameterTypes() ) ;
    	String type = method.getAnnotation(AuthorityObjectExecute.class).type() ;
    	String identifier = method.getAnnotation(AuthorityObjectExecute.class).identifier() ;
    	EAction action = method.getAnnotation(AuthorityObjectExecute.class).action() ;
    	
    	if (session == null ) {
    		throw new DexipherModelException(Reason.SESSION_ERROR, "session is null");
    	}
    	
    	//#609 Sync Lock
    	if(type.equals("Protocol")) {
    		String id = null;
    		
    		if(action == EAction.DELETE)
    			id = (String) pjp.getArgs()[1];
    		else
    			id = ((Protocol)pjp.getArgs()[1]).getId();

    		if(!lockModel.isExecutable(session, id))
    			throw new DexipherModelException(Reason.LOCK_ERROR, id);
    	}
    	
    	//ALLDATA Pass
    	boolean bAllDATA = false;
    	if ( session.getGrantedDataRoles() != null ) {
    		for( String dataRole : session.getGrantedDataRoles() ) {
    			if ( "ALLDATA".equals(dataRole) ) {
    				logger.debug("<<Execute Pass>> ALLDATA {}.{}", pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
    				bAllDATA = true;
    			}
    		}
    	}
    	//Get Object id
    	String id = null;
    	Object obj = pjp.getArgs()[1];
    	if ( obj instanceof String ) {
    		id = (String) obj ;
    	} else {
    		id = (String) obj.getClass().getMethod(identifier).invoke(obj) ;
    	}

    	DataObject dataObject = accountModel.findDataObjectByID(session, id ) ;
    	if ( dataObject == null ) {
			logger.debug("<<Execute Pass>> dataObject not found");
			return pjp.proceed();
    	}
    	
//    	logger.debug("session account : "+session.getAccount());
//    	logger.debug("session grantedGroup : "+session.getGrantedDataRoles());
//    	logger.debug("dataObject account : "+dataObject.getAccount());
//    	logger.debug("dataObject grantedGroup : "+dataObject.getGroupName());
    	
    	//Throw exception when user has no write permission
    	if ( !bAllDATA && !dataObject.hasPermission( session.getAccount(), session.getGrantedDataRoles(), EObjectRight.WRITE.ordinal() ) )
			throw new DexipherModelException(Reason.PERMISSION_ERROR,type,id);
    			
		Object object = pjp.proceed() ;
    	if(action == EAction.DELETE) {    		
    		accountModel.deleteDataObject(session, id );
    	}
    	
    	logger.debug("<<Execute Pass>> {}  {}.{}", id, pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName() );
    	return object;
   	}

}
