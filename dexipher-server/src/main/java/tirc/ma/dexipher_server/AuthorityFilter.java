package tirc.ma.dexipher_server;

import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.web.context.support.WebApplicationContextUtils;

import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.SecurityModel;


public class AuthorityFilter implements Filter{
	private Logger logger = LoggerFactory.getLogger( AuthorityFilter.class ) ;

	private AccountModel accountModel ;
	
	@Override
	public void destroy() {
		// TODO Auto-generated method stub
		
	}
	@Override
	public void doFilter(ServletRequest request, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {
		HttpServletResponse response = (HttpServletResponse) res;
		response.setHeader("Access-Control-Allow-Origin", "*");
		response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE");
		response.setHeader("Access-Control-Max-Age", "3600");
		response.setHeader("Access-Control-Allow-Headers","Content-Type");
		
		if ( request instanceof HttpServletRequest ) {
			String full_url = ((HttpServletRequest)request).getRequestURL().toString();
				if ( full_url.contains("/api/" ) && full_url.indexOf("oAuth2CallBack") < 0 ) {			
					
					String sessionID = request.getParameter("session") ;
//					System.out.println("sessionID : "+sessionID);
					if (!full_url.contains("log") && (sessionID == null || sessionID.equals("null")) ) {
						response.setStatus(HttpServletResponse.SC_NOT_FOUND);
						response.setContentType( "application/json" );
						String str = "{\"errorCode\":\"DexipherModelException\","
								+ "\"errorMsg\":\"sessionID not found\",\"reason\":\"SESSION_ERROR\",\"params\":\"\"}";
						response.getWriter().write(str);
						return ;
					}else{
						Session session = accountModel.findSessionByID(sessionID);
						
						if (session == null && !full_url.contains("log") ) {
							response.setStatus(HttpServletResponse.SC_NOT_FOUND);
							response.setContentType( "application/json" );
							String str = "{\"errorCode\":\"DexipherModelException\","
									+ "\"errorMsg\":\"session not found\",\"reason\":\"SESSION_ERROR\",\"params\":\"\"}";
							response.getWriter().write(str);
							return ;
						}else {							
							request.setAttribute("session", session);
						}
					}
				}
		}
		chain.doFilter(request, response);
	}

	@Override
	public void init(FilterConfig cfg) throws ServletException {
	    ApplicationContext ctx = WebApplicationContextUtils
	    	      .getRequiredWebApplicationContext(cfg.getServletContext());
	    this.accountModel = ctx.getBean(AccountModel.class);
		
	}
}
