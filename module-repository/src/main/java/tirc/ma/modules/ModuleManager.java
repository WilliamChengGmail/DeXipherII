package tirc.ma.modules;

import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import tirc.ma.modules.reader.bmb.ReaderBMBModule;
import tirc.ma.modules.reader.camera.ReaderCameraModule;

/**
 * 模組管理者
 * <BR>
 * 模組管理者用於代管已知的模組，並對上層提供單一執行界面。
 *  
 */
@Component
public class ModuleManager {
    private static final Logger logger = LoggerFactory.getLogger(ModuleManager.class);
    
	@Autowired (required = false)
	private ReaderCameraModule reader_camera;
	@Autowired (required = false)
	private ReaderBMBModule reader_bmb;
	
	private HashMap<Class<?>, AbstractModule> moduleMap = new HashMap<Class<?>, AbstractModule>();
	
	/**
	 * 初始化所有模組
	 */
	public void init() {
		if (null != reader_camera) {
			moduleMap.put(ReaderCameraModule.class, reader_camera);
		}
		if (null != reader_bmb) {
			moduleMap.put(ReaderBMBModule.class, reader_bmb);
		}
		
		moduleMap.forEach((key,value)->{
			logger.info("init module: {}\t({})", key.getSimpleName(),  value.getClass().getName());
			value.init();
		});
	}
	/**
	 * 缷載所有模組
	 */
	public void deinit() {
		moduleMap.forEach((key,value)->{
			logger.info("deinit module: {}\t({})", key.getSimpleName(),  value.getClass().getName());
			value.destroy();
		});
	}
	/**
	 * 執行模組功能
	 * @param req
	 * @return
	 */
	public Observable<ModuleResponse> execute(ModuleRequest req) {
		RequestHandler handler = req.getClass().getAnnotation(RequestHandler.class);

		if (handler != null) {
			AbstractModule module = moduleMap.get(handler.value());
			if (null != module) {
				return module.execute(req);
			} else {
				throw new ModuleNotFoundException("module("+handler.value().getSimpleName()+") not loaded");
			}
		}
		
		throw new RequestHandlerNotAssignedException("request("+req.getClass().getName()+") need a specified handler");
	}
	
}
