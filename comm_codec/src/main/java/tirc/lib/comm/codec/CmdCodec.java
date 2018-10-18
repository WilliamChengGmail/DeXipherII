package tirc.lib.comm.codec;

import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.reflections.Reflections;
import org.reflections.util.ClasspathHelper;
import org.reflections.util.ConfigurationBuilder;
import org.reflections.util.FilterBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class CmdCodec implements ICmdCodec {

	private static final Logger logger = LoggerFactory.getLogger( CmdCodec.class ) ;

	protected String packageName ;
	private Map<String, Class<?>>map = new HashMap<String, Class<?>>() ;

	private IDataLink dataLink;
	private ICmdReceiver cmdReceiver;

	public Map<String, Class<?>> getResponseCommands() {
		return map ;
	}

	public CmdCodec( String prefix) {
		this.packageName = prefix ;
		FilterBuilder fb = new FilterBuilder() ;
		fb.include(prefix.replace(".", "\\.") + ".*") ;
		/*
		//修理資料夾位置編碼問題 add by Jim:2016/3/23
		Set<URL> setUrl = ClasspathHelper.getUrlsForPackagePrefix(prefix);
		List<URL> tmpUrl = new ArrayList<URL>();
		for(URL url:setUrl){
			try {
				tmpUrl.add(new URL(URLDecoder.decode(url.toString())));
			} catch (MalformedURLException e) {
				e.printStackTrace();
			}
		}
		setUrl = new HashSet<URL>(tmpUrl);
		//end of 修理資料夾位置編碼問題

		Reflections reflections = new Reflections(new ConfigurationBuilder()
	            .filterInputsBy( fb )
				 .setUrls(setUrl));
		*/
		Reflections reflections = new Reflections(prefix);
		Set<Class<?>> annotated = reflections.getTypesAnnotatedWith(ResponseCommand.class);
		logger.info( "Load Response Commands (package:{})", prefix );
		logger.info( "=========================================" );
		for( Class<?> c : annotated ) {
			ResponseCommand cd = c.getAnnotation(ResponseCommand.class) ;
			logger.info( String.format("%s ==> %s", cd.cmdID() , c.getSimpleName() )  );
			map.put( cd.cmdID(), c ) ;
		}
		logger.info( "=========================================" );
	}

	protected Command newCommand( String cmdID, byte[] payload, int offset, int length )  {
		Command cmd = null ;
		Class<?> c = map.get( cmdID ) ;
		if ( c == null ) {
			logger.warn( "[{}] decode : CmdID=({}), but not supported!" , packageName, cmdID );
			return cmd ;
		}
		try {
			cmd = (Command) c.newInstance() ;
			cmd.decode( payload, offset, length);
		} catch (Exception e) {
			logger.error( "[{}] decode : CmdID=({}), but error occured! {}" , packageName, cmdID, e.getMessage() );
			e.printStackTrace();
		}
		return cmd ;
	}

	public void setDataLink(IDataLink dataLink){
		this.dataLink = dataLink;
	}

	public void setCmdReceiver(ICmdReceiver cmdReceiver){
		this.cmdReceiver = cmdReceiver;
	}

	public void onDataLinkEvent(Event event) {
		if ( cmdReceiver != null )
			cmdReceiver.onEvent(event);
	}

	public void read(byte[] packet, int offset, int size){
		Command cmd = decode(packet, offset, size); // need implementation
		if ( cmd == null )
			return ;
		if ( cmdReceiver != null ) {
			try {
				cmdReceiver.onReceive(cmd);
			} catch (Exception e) {
				e.printStackTrace();
				logger.warn("[{}] cmdReceiver Error : {} ", packageName, e.getMessage(), e );
			}
		}
	}

	public int write(Command command){
		byte[] packet = encode(command); // need implementation
		int ret = this.dataLink.write(packet, 0, packet.length, command.getPriority(), command.allowPacketLoss());
		return ret;
	}


}
