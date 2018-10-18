package tirc.ma.dexipher_model;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;

import tirc.authority.Session;
import tirc.ma.dexipher_model.DexipherModelException.Reason;

@Order(0)
@Aspect
public class SecurityModelImpl implements SecurityModel {
	private static final Logger logger = LoggerFactory.getLogger(SecurityModelImpl.class) ;
	@Autowired	private AccountModel accountModel ;

	private boolean byPass = false;

	public void setByPass(boolean byPass){
		this.byPass = byPass;
	}

	@Pointcut("execution(public * tirc.ma.dexipher_model..*Model.*(..))")
	public void model() {}

    @Around("model()")
    public Object aroundModel(ProceedingJoinPoint pjp) throws Throwable{
    	if(byPass)
    		return pjp.proceed();
		Session session = null;
    	if ( pjp.getArgs().length == 0 || !(pjp.getArgs()[0] instanceof Session) ) {
    		//logger.debug("<<Security>> : {}.{} ...Skip", pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName());
    		return pjp.proceed() ;
    	} else {
    		session = (Session) pjp.getArgs()[0] ;
    		if ( session == null ) {
    			throw new DexipherModelException(Reason.SESSION_ERROR,"session is null");
    		}
    		if ( accountModel.findSessionByID(session.getId()) == null ) {
    			session = accountModel.findSessionByID(session.getId());
    			throw new DexipherModelException(Reason.SESSION_ERROR,"session not found");
    		}
    		if ( !session.isChecked() )
    			logger.debug("<<Session PASS>> : {}.{}", pjp.getSignature().getDeclaringTypeName() , pjp.getSignature().getName());
    		session.setChecked( true );
    	}
        Object obj = pjp.proceed();
        session.setChecked( false );
        return obj ;
    }


}
