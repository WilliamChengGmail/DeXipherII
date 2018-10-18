package tirc.lib.filewatcher;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchEvent.Kind;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tirc.lib.err.ret.Result;
import tirc.lib.json.BasicJsonConfig;
import tirc.lib.utils.ExceptionPrinter;

public class FileWatcher {
	
	private static Logger logger = LoggerFactory.getLogger(FileWatcher.class) ;
	
	WatchService watcher;
	Path dir;
	boolean b_exit = false;
	private Thread thread = null;
	private long lastEventTime;
	private WatchEvent<?> lastEvent;
	private String watch_dir =  null;
	
	private Map<String, IFileWatchListener> watchListener = new HashMap<String, IFileWatchListener>();
	
	public FileWatcher() {}
	
	public FileWatcher(String watchDir) {
		this.watch_dir = watchDir;
	}
	
	/** 監看的目錄，包含被監看的檔案。
	 * @param watchDir 目錄位置
	 */
	public void setWatchFolder(String watchDir) {
		this.watch_dir = watchDir;
	}
	
	/** 加入檔案修改監聽，一個檔名配對一個listener
	 * @param fileName 檔名
	 * @param listener 輸入的listener
	 */
	public void addWatchFile(String fileName, IFileWatchListener listener) {
		watchListener.put(fileName, listener);
	}
	
	/** 加入檔案修改監聽
	 * @param bjc 輸入BasicJsonConfig物件，並實作onFileChange與getWathFileName兩個Function
	 */
	public void addWatchFile(BasicJsonConfig bjc) {
		addWatchFile(bjc.getWatchFileName(), new IFileWatchListener() {
			public boolean onNotify(Kind<?> kind, String fileName) {
				if(kind == StandardWatchEventKinds.ENTRY_MODIFY) {
					Result result = bjc.onFileChange();
					if(!result.isSuccess())
						return false;						
					else 
						return true;
				}
				return false;
			}
		});
	}
	
	public void init(){
		logger.trace("[WatcheFileService] start.");
		try {
			watcher = FileSystems.getDefault().newWatchService();
			dir = Paths.get( this.watch_dir );
			WatchKey key = dir.register(watcher, StandardWatchEventKinds.ENTRY_MODIFY);
		} catch (IOException x) {
			ExceptionPrinter.printError(logger, x);
		}
		thread = new Thread() { 
			public void run() {
			    while (!b_exit) {
		
				    // wait for key to be signaled
				    WatchKey key = null;
					try {
						key = watcher.poll(500, TimeUnit.MILLISECONDS);
					} catch (InterruptedException e) {
						ExceptionPrinter.printError(logger, e);
					}    
				    if(key == null) {
				    	//logger.trace("key is null");
				    	continue;
				    }
				    
				    for (WatchEvent<?> event: key.pollEvents()) {
				        WatchEvent.Kind<?> kind = event.kind();
		
				        // This key is registered only
				        // for ENTRY_CREATE events,
				        // but an OVERFLOW event can
				        // occur regardless if events
				        // are lost or discarded.
				        if (kind == StandardWatchEventKinds.OVERFLOW) {
				            continue;
				        }
				        IFileWatchListener listener = watchListener.get(event.context().toString());
				        if(listener != null) {
				        	logger.trace(" Event kind:" + event.kind() 
		                    			+ ". File affected: " + event.context() + ".");
				        	if(System.currentTimeMillis()-lastEventTime<500) { //避免相同命令快速發生
				        		if(lastEvent == null ||
				        		   lastEvent.kind() != kind || 
				        		   !event.context().toString().equals(lastEvent.context().toString())) {
				        			notifyListener(listener, event);
				        		}
				        	}else {
				        		notifyListener(listener, event);
				        	}
				        }
				    }
		
				    // Reset the key -- this step is critical if you want to
				    // receive further watch events.  If the key is no longer valid,
				    // the directory is inaccessible so exit the loop.
				    boolean valid = key.reset();
				    if (!valid) {
				        break;
				    }
				}
			}
		};
		thread.start();
	}
	
	private void notifyListener(IFileWatchListener listener, WatchEvent<?> event) {
		boolean b_success = false;
		if(listener != null) {
			b_success = listener.onNotify(event.kind(), event.context().toString());
		}
		if(b_success) {
			lastEventTime = System.currentTimeMillis();
			lastEvent = event;
		}
	}
	
	public void deinit() {
		b_exit = true;
		try {
			thread.join();
		} catch (InterruptedException e1) {
			ExceptionPrinter.printError(logger, e1);
		}
		try {
			watcher.close();
		} catch (IOException e) {
			ExceptionPrinter.printError(logger, e);
		}
		logger.trace("[WatcheFileService] exit.");
	}
	
	//example 1 自定義監聽，可能還會做其他事
//	FileWatcher fw = new FileWatcher(".");
//	fw.addWatchFile(UserSettings.getInstance().getWatchFileName(), new IFileWatchListener() {
//		public void onNotify(Kind<?> kind, String fileName) {
//			if(kind == StandardWatchEventKinds.ENTRY_MODIFY) {
//				UserSettings.getInstance().reload();
//				System.out.println(UserSettings.getInstance().toString());
//			}
//		}
//	});
//	fw.init();
	//example 2 單純只更新檔案
//	FileWatcher fw = new FileWatcher(".");
//	fw.addWatchBasicJsonConfig(UserSettings.getInstance());
//	fw.init();
}
