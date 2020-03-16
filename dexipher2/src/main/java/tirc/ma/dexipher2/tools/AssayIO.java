package tirc.ma.dexipher2.tools;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.codehaus.jackson.map.JsonMappingException;
import org.codehaus.jackson.map.ObjectMapper;
import org.controlsfx.dialog.ProgressDialog;
import org.springframework.dao.DuplicateKeyException;

import com.fasterxml.jackson.core.JsonParseException;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import io.reactivex.schedulers.Schedulers;
import javafx.concurrent.Task;
import javafx.event.EventHandler;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogEvent;
import javafx.stage.Window;
import tirc.ma.dexipher2.DeXipherUtil;
import tirc.ma.dexipher2.ErrorDefTable;
import tirc.ma.dexipher2.ErrorMessage;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.ErrorDef.ErrorType;
import tirc.ma.dexipher2.views.UICoordinator;
import tirc.ma.dexipher_model.Assay;
import tirc.ma.dexipher_model.ELogType;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.Protocol;
import tirc.ma.dexipher_model.TransferProcess;
import tirc.ma.dexipher_model.TransferProcess.EProcessStatus;
import tirc.tool.linker.DuplicateException;

public class AssayIO {

	private ServerManager server = UICoordinator.getInstance().getServerManager();
	
	// Jackson
    private ObjectMapper mapper = new ObjectMapper(); // can reuse, share globally
    
    private File procFile;
    
    //
    private Assay assayInfo;
    private Protocol protocolInfo;
    private Panel panelInfo;
    
    //
    public void setassayInfo(Assay assay) {
    	assayInfo = assay;
    }
    public Assay getassayInfo() {
    	return assayInfo;
    }
    
    public void setprotocolInfo(Protocol protocol) {
    	protocolInfo = protocol;
    }
    public Protocol getprotocolInfo() {
    	return protocolInfo;
    }
    
    public void setpanelInfo(Panel panel) {
    	panelInfo = panel;
    }
    public Panel getpanelInfo() {
    	return panelInfo;
    }
    
    //
    public AssayIO(File file) {
    	if(file!=null) {
    		procFile = file;
    	}
    }
    
    public AssayIO() {
    	
    }
    
    //
    private Assay getAssayData(String id) {
    	return server.findAssayById(id);
    }
    
    private Protocol getProtocol(String id) {
    	return server.findProtocolByID(id);
    }
    
    private Panel getPanel(String id) {
    	return server.findPanelByID(id);
    }
    
    private void addAssaytoServer(Assay assay) {
    	server.rxNameExistRawAssay(assay.getRawAssay().getAssayName())
    	.observeOn(JavaFxScheduler.platform())
    	.filter(resp->(resp==false))
    	.subscribe(resp->{
			server.createAssay(assay);
		});
    }
    
    private void addPaneltoServer(Panel panel) {
    	server.rxNameExistPanel(panel.getPanelName())
    	.observeOn(JavaFxScheduler.platform())
    	.filter(resp->(resp==false))
		.subscribe(resp->{
			server.createPanel(panel);
		});
    }
    
    private void addProtocoltoServer(Protocol protocol) {
    	Observable.just(server.findProtocolByID(protocol.getId()))
    	.observeOn(JavaFxScheduler.platform())
    	.filter(resp->(resp==null))
    	.subscribe(resp->{
			server.createProtocol(protocol);
		});
    }
    
    //
    private AssayIO decode() throws JsonParseException, JsonMappingException, IOException {
    	return mapper.readValue(procFile, AssayIO.class);
    }
    
    private void encode(File writeFile, AssayIO info) throws JsonParseException, JsonMappingException, IOException {
    	mapper.writeValue(writeFile, info);
    }
    
    //
    /*
    public void exportFile(File file, String assayId) throws JsonParseException, JsonMappingException, IOException {
    	
    	File writeFile;
    	
    	// set Information
    	assayInfo = getAssayData(assayId);
    	if(assayInfo.getAnalyzerID()!=null) {
    		
    		//
    		writeFile = new File(file.getAbsolutePath() + "\\" + assayInfo.getRawAssay().getAssayName() + "_" + assayInfo.getAnalyzerID() + "_" + DeXipher2Util.Date2String("yyyyMMddHHmmss",System.currentTimeMillis()) + ".txt");
    		
    		//
    		protocolInfo = getProtocol(assayInfo.getAnalyzerID());
    		panelInfo = getPanel(protocolInfo.getPanelId());
    	}
    	else {
    		
    		//
    		writeFile = new File(file.getAbsolutePath() + "\\" + assayInfo.getRawAssay().getAssayName() + "_" + DeXipher2Util.Date2String("yyyyMMddHHmmss",System.currentTimeMillis()) + ".txt");
    	}

    	//
    	System.out.println("writeFile Path : " + writeFile.getAbsolutePath());
    	
    	//
    	encode(writeFile, this);
    }
    */
    
    
    public void importFile() throws JsonParseException, JsonMappingException, IOException {
    	if(procFile!=null) {
    	
    		AssayIO info = decode();
    		
    		assayInfo = info.getassayInfo();
    		protocolInfo = info.getprotocolInfo();
    		panelInfo = info.getpanelInfo();
    		
    		//
    		if(protocolInfo!=null) {
    			addPaneltoServer(panelInfo);
    			addProtocoltoServer(protocolInfo);
    		}
    		
    		//
    		addAssaytoServer(assayInfo);
    	}
    }
    
    private void configureProgressDialog(Dialog<?> dlg, String title, String content) {
        Window owner = UICoordinator.getInstance().getMainStage();
        dlg.initOwner(owner);
        dlg.setTitle(title);
        dlg.setHeaderText(null);
        dlg.setContentText(content);
        dlg.getDialogPane().getButtonTypes().add( ButtonType.CANCEL);               
    }
    
    class AssayProgressTask<T> extends Task<Object> {
        @Override
        protected Object call() throws Exception {
        	
        	while (true) {
                Thread.sleep(100);   
                
        		TransferProcess process = server.getAssayTransferProgress();
        		
            	if (0==process.getTotalWell()) {
            		updateProgress(-1, 99);
            		//#602 - 視窗多國語系修改
                    //updateMessage("Please wait...");
            		updateMessage(I18N.get("common.please_wait"));
            	} else {
            		int progress = process.getFinishWell() * 100 /process.getTotalWell();
            		updateProgress(progress, 99);
            		//#602 - 視窗多國語系修改
                    //updateMessage("Progress: " + progress +"%");
            		updateMessage(I18N.get("common.progress_pecent", progress));
            	}
                
            	if (EProcessStatus.FINISH==process.getStatus()) break;
            	
        	}
            return null;
        }

    }
    
    public void exportAssayFile(File output, String assayName, String[] assayIds, boolean bExportImage) throws Exception {
    	
    	AssayProgressTask<Object> worker = new AssayProgressTask<>();

    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.doOnNext(n->server.exportAssay(bExportImage, output.getCanonicalPath(), assayIds))
    	.observeOn(JavaFxScheduler.platform())
    	.doOnError(ex->{
    		if (!worker.isCancelled()) worker.cancel();
    		
			ErrorMessage msg = ErrorDefTable.getMessage(ex);
			String title = I18N.get("dialog.title.error");
			if (ErrorType.Unknown==msg.getDef().getType()) {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), ex);
			}else {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), null);
			}
    		
    	})
    	.subscribe();
    	
        ProgressDialog dlg = new ProgressDialog(worker);
        //#602 - 視窗多國語系修改
        //configureProgressDialog(dlg, "Export Assay", assayName);
        configureProgressDialog(dlg, I18N.get("filedialog.title.export_assay"), assayName);
        
        
        dlg.setOnCloseRequest(e->{
        	if (!worker.isDone()) {
        		worker.cancel();  
        		server.cancelAssayTransfer();
        	}
        });
        
        Thread th = new Thread(worker);
        th.setDaemon(true);
        th.start();
           	
    }
    
    public void importAssayFile(File file) throws Exception {
    	AssayProgressTask<Object> worker = new AssayProgressTask<>();

    	Observable.just(1)
    	.observeOn(Schedulers.io())
    	.doOnNext(n->server.importAssay(file.getCanonicalPath()))
    	.observeOn(JavaFxScheduler.platform())
    	.doOnError(ex->{
    		if (!worker.isCancelled()) worker.cancel();
    		
			ErrorMessage msg = ErrorDefTable.getMessage(ex);
			String title = I18N.get("dialog.title.error");
			if (ErrorType.Unknown==msg.getDef().getType()) {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), ex);
			}else {
				DialogUtil.showErrorDialog(title, null, msg.getLocalizedMessage(), null);
			}    		
    	})
    	.subscribe();

        ProgressDialog dlg = new ProgressDialog(worker);
        //#602 - 視窗多國語系修改
        configureProgressDialog(dlg, I18N.get("filedialog.title.import_assay"), "");
        
        dlg.setOnCloseRequest(e->{
        	if (!worker.isDone()) {
        		worker.cancel();
        		server.cancelAssayTransfer();
        	}
        });
        
        Thread th = new Thread(worker);
        th.setDaemon(true);
        th.start();
    	
   		
    }

    public void exporProtocol(File output, String protocolId) throws Exception {
    	
    	// set Information
    	/***************************************************************************
    	Protocol protocol = this.getProtocol(protocolId);
    	File writeFile = new File(file.getAbsolutePath(), protocol.getProtocolName()  + "_" + DeXipher2Util.Date2String("yyyyMMddHHmmss", System.currentTimeMillis()) + ".zip");
    	 
    	System.out.println("output file:"+ writeFile.getAbsolutePath());
    	//
    	InputStream stream = server.exportProtocol(protocolId);
    	byte[] buffer = new byte[stream.available()];
    	stream.read(buffer);
    	stream.close();
    			
    	//
    	OutputStream outStream = new FileOutputStream(writeFile);
        outStream.write(buffer);
        outStream.close();
       	********************************************************************************/
    	
    	server.exportProtocol(output.getCanonicalPath(), protocolId);

    }
    
    public void importProtocol(File file) throws Exception {
    	server.importProtocol(file.getCanonicalPath());
    }
     
}
