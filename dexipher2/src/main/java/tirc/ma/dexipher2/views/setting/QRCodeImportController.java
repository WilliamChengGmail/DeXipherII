package tirc.ma.dexipher2.views.setting;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.reactivex.Observable;
import io.reactivex.rxjavafx.observables.JavaFxObservable;
import io.reactivex.rxjavafx.schedulers.JavaFxScheduler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.AnchorPane;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.views.wm.ChildWindow;
import tirc.ma.dexipher2.views.wm.IChildWindowContent;
import tirc.ma.dexipher2.views.wm.Workspace;

import tirc.ma.dexipher_qrcode.IBarReader;
import tirc.ma.dexipher_qrcode.MS842BarReader;
import tirc.ma.dexipher_qrcode.QRCode2Enc;
import tirc.ma.dexipher_qrcode.QREncConst;

public class QRCodeImportController implements IChildWindowContent {
	private static final Logger logger = LoggerFactory.getLogger(QRCodeImportController.class);

	public static final String FXML_PATH = "fxml/setting/QRCodeImport.fxml";

	@FXML
	private AnchorPane rootPane;

	@FXML
	private Label scannerStatusLabel;

	@FXML
	private Label scannerStatusValueLabel;

	@FXML
	private Label kitEncNameLabel;

	@FXML
	private ProgressBar progressBar;

	@FXML
	private Label progressLabel;

	@FXML
	private Label messageLabel;

	@FXML
	private Label kitEncNameValueLabel;

	@FXML
	private Label progressValueLabel;

	@FXML
	private Label messageValueLabel;

	@FXML
	private Button confirmBtn;

	@FXML
	private Button cancelBtn;
	
	private IBarReader scanner;
	private byte[] decodeData;

	private Workspace workspace;

	private ChildWindow owner;
	
	@FXML
	private void initialize() {
		clear();
		
		init_language();
		
		JavaFxObservable.actionEventsOf(this.cancelBtn)
		.subscribe(ae->{
			workspace.removeChildWindow(this);
		});
		
		JavaFxObservable.actionEventsOf(this.confirmBtn)
		.doOnNext(ae->{
			if (null!=decodeData) {
				owner.sendEvent(null, decodeData);
			}
		})
		.retry()
		.subscribe(ae->{
			workspace.removeChildWindow(this);
		});
	}
	
	private void init_language() {
		scannerStatusLabel.textProperty().bind(I18N.createStringBinding("kitenc.qrcode.scanner.status"));
		kitEncNameLabel.textProperty().bind(I18N.createStringBinding("kitenc.qrcode.kit_enc_name"));
		progressLabel.textProperty().bind(I18N.createStringBinding("kitenc.qrcode.progress"));
		messageLabel.textProperty().bind(I18N.createStringBinding("kitenc.qrcode.message"));
		confirmBtn.textProperty().bind(I18N.createStringBinding("common.confirm"));
		cancelBtn.textProperty().bind(I18N.createStringBinding("common.cancel"));
	}

	private void clear() {
		scannerStatusValueLabel.setText("");
		kitEncNameValueLabel.setText("");
		progressValueLabel.setText("");
		messageValueLabel.setText("");
		
		progressBar.setProgress(0);
		
		confirmBtn.setDisable(true);
	}
	
	private void updateScannerStatus(boolean connected) {
		if (connected) {
			//#602 - 視窗多國語系修改
			scannerStatusValueLabel.setText(I18N.get("common.connected"));
		} else {
			//#602 - 視窗多國語系修改
			scannerStatusValueLabel.setText(I18N.get("common.disconnected"));
		}
	}
	
	private void init_scanner() {
		scanner = new MS842BarReader();
		scanner.open();
		updateScannerStatus(scanner.isConnected());
		
		scanner.setListener(new QRCode2Enc() {

			@Override
			public void onConnected(boolean connected) {
				Observable.just(connected)
				.observeOn(JavaFxScheduler.platform())
				.subscribe(QRCodeImportController.this::updateScannerStatus);
			}

			@Override
			public void dataParsed(int parseResult, List<Byte> data, int payloadIdx) {
				Observable.just(1)
				.observeOn(JavaFxScheduler.platform())
				.subscribe(n->{
					if (0==parseResult) {
						
						kitEncNameValueLabel.setText( this.getEncName());
						//#602 - 視窗多國語系修改
						//messageValueLabel.setText(String.format("OK, %s Part %d", this.getEncName(), payloadIdx+1));
						messageValueLabel.setText(I18N.get("qrcode.import.ok_part", this.getEncName(), payloadIdx+1));
						progressValueLabel.setText(String.format("%d/%d", this.getCompletedNum(), this.getTotalCount()));
						
						progressBar.setProgress((double)this.getCompletedNum() / (double)this.getTotalCount());
						
						confirmBtn.setDisable(!this.isCompleted());
						
						if (this.isCompleted()) {
							decodeData = this.decodePayload();
						} else {
							decodeData = null;
						}
						
						
					} else {
						if (0==this.getCompletedNum()) {
							kitEncNameValueLabel.setText("");
							progressValueLabel.setText("");
							messageValueLabel.setText("");							
							progressBar.setProgress(0);							
							confirmBtn.setDisable(true);
							decodeData = null;
						}

						if (QREncConst.ERROR_CODE_DATA_FORMAT==parseResult) {
							//#602 - 視窗多國語系修改
							//messageValueLabel.setText("ERROR, incorrect data format");
							messageValueLabel.setText(I18N.get("qrcode.import.err_data_fmt"));
						} else if  (QREncConst.ERROR_CODE_INDEX_OUT_OF_RANGE==parseResult) {
							//#602 - 視窗多國語系修改
							//messageValueLabel.setText("ERROR, index out of range");
							messageValueLabel.setText(I18N.get("qrcode.import.err_index"));
						} else if  (QREncConst.ERROR_CODE_CHECKSUM==parseResult) {
							//#602 - 視窗多國語系修改
							//messageValueLabel.setText("ERROR, incorrect checksum");
							messageValueLabel.setText(I18N.get("qrcode.import.err_checksum"));
						} else {
							//#602 - 視窗多國語系修改
							//messageValueLabel.setText("ERROR");							
							messageValueLabel.setText(I18N.get("dialog.title.error"));
						}
						
					}
				});
				
			}
		});
		
	}
	

	@Override
	public Node getContentNode() {
		return rootPane;
	}

	@Override
	public void onWindowAdded(Workspace workspace, ChildWindow owner) {
		init_scanner();
		this.workspace = workspace;
		this.owner = owner;
	}

	@Override
	public int onWindowRemoved() {
		if (null!=scanner) scanner.close();
		return 0;
	}
}
