package tirc.ma.reader;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckFluorImageDone;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckFluorImageReq;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckStdImageDone;
import tirc.ma.modules.reader.camera.intf.RCRecogCheckStdImageReq;
import tirc.ma.modules.reader.camera.intf.RCRecogEnterReq;
import tirc.ma.modules.reader.camera.intf.RCRecogExitReq;
import tirc.ma.modules.reader.camera.intf.RCRecogGetResultDone;
import tirc.ma.modules.reader.camera.intf.RCRecogGetResultReq;
import tirc.ma.modules.reader.camera.intf.RCRecogSetBeadVersionReq;

/**
 * 執行辨識操作 
 */
@Component
public class RecogOperator {

	private static final Logger logger = LoggerFactory.getLogger(RecogOperator.class);
	
	@Autowired 
	private ModuleManager mm;
		
	private String stdImgPath = "";
	private List<String> fluImgPathList = new ArrayList<>();
	
	private BeadVersionEnum beadVersion = BeadVersionEnum.UNKNOWN;
	
	public RecogOperator() {
	}
	/**
	 * 設定待辨識的相片路徑
	 * @param stdImgPath 正常相片路徑
	 * @param fluImgPaths 螢光相片路徑
	 */
	public void setImagePath(String stdImgPath, String...fluImgPaths){
		this.stdImgPath = stdImgPath;
		this.fluImgPathList = Arrays.asList(fluImgPaths);
	}
	
	/**
	 * 設定欲辨識的bead版本，若設定為BeadVersionEnum.UNKNOWN，則由程式決定適合的bead版本
	 * @param type bead版本
	 */
	public void setBeadVersion(BeadVersionEnum version) {
		beadVersion = version;
	}
	
	/**
	 * 取得辨識的結果，若先前設定為BeadVersionEnum.UNKNOWN，成功執行辨識後，可藉此函式，得到辨識的版本
	 * @return 辨識到的bead版本
	 */
	public BeadVersionEnum getBeadVersion() {
		return beadVersion;
	}
	
	private Observable<ModuleResponse> init(){
		return Observable.defer(()->mm.execute(new RCRecogEnterReq()));
	}
		
	private Observable<ModuleResponse> deinit() {
		return Observable.defer(()->mm.execute(new RCRecogExitReq()));
	}
	/**
	 * 將目前設定bead版本，更新至下層模組
	 * @return
	 */
	private Observable<ModuleResponse> confirmBeadVersion() {
		return Observable.defer(()->{
			RCRecogSetBeadVersionReq req = new RCRecogSetBeadVersionReq();
			req.setBeadVersion(beadVersion);
			return mm.execute(req);
		});
	}
	
	/**
	 * 取得最可能的bead版本，根據個數猜測
	 * @param beadMap
	 * @return
	 */
	private BeadVersionEnum getPossibleBeadVersion(HashMap<BeadVersionEnum, Long> beadMap) {
		Entry<BeadVersionEnum, Long> result = null;
		for (Entry<BeadVersionEnum, Long> entry: beadMap.entrySet()) {
			if (null==result) {
				result = entry;
			} else {
				if (entry.getValue() > result.getValue()) {
					result = entry;
				}
			}
		}	
		if (null==result) {
			return BeadVersionEnum.UNKNOWN;
		} else {
			return result.getKey();
		}
	}
	
	private Observable<RecogProgress> check_std_image()  {	
		return Observable.defer(()->{
			RCRecogCheckStdImageReq req = new RCRecogCheckStdImageReq();
			req.setPath(this.stdImgPath);
			return mm.execute(req)
				.cast(RCRecogCheckStdImageDone.class)
				.flatMap(result->{
					RecogProgress stdImgReport = new RecogProgress();
					stdImgReport.setType(RecogProgress.Type.STD_IMG);
					stdImgReport.setPath(this.stdImgPath);

					//自動檢查bead版本
					if (BeadVersionEnum.UNKNOWN==beadVersion) {
						HashMap<BeadVersionEnum, Long> beadMap = result.getNumOfBead();
						logger.debug("found {} bead type", beadMap.size());
						// 猜測可能的bead版本，並儲存至變數中，未來的操作將參考此變數執行
						beadVersion = getPossibleBeadVersion(beadMap); 
						logger.debug("got possible bead type:{}", beadVersion.name());
						// 確認版本後，立刻更新至下層模組，避免取得錯誤結果
						if (BeadVersionEnum.UNKNOWN != beadVersion) {
							confirmBeadVersion().blockingSubscribe();
						}
					}
					
					logger.debug("current bead type:{}", beadVersion.name());
					
					long bead_num = 0;
					if (BeadVersionEnum.UNKNOWN!=beadVersion) {
						bead_num = result.getNumOfBead(beadVersion);
						logger.debug("bead num:{}", bead_num);
					}
										
					if (bead_num>0) { //found beads
						return Observable.just(stdImgReport);
					} else { // no bead found 
						RecogProgress failedReport = new RecogProgress();
						failedReport.setType(RecogProgress.Type.FAILED);
						return Observable.just(stdImgReport,failedReport);
					}
				});
			});
	}

	private Observable<RecogProgress> check_fluor_image()  {
		return Observable.range(0, fluImgPathList.size())
				.flatMap(idx->{
					RCRecogCheckFluorImageReq req = new RCRecogCheckFluorImageReq(idx);
					req.setPath(fluImgPathList.get(idx));
					return mm.execute(req)
						.cast(RCRecogCheckFluorImageDone.class)
						.map(result->{
							RecogProgress report = new RecogProgress();
							report.setType(RecogProgress.Type.FLOUR_IMG);
							report.setFluIdx(idx);
							report.setPath(fluImgPathList.get(idx));
							return report;
						});				
				},1); // set max concurrency = 1	


	}
	
	private Observable<RecogProgress> get_result()  {
		return Observable.defer(()->{
			return mm.execute(new RCRecogGetResultReq())
				.cast(RCRecogGetResultDone.class)
				.map(result->{
					RecogProgress report = new RecogProgress();
					report.setType(RecogProgress.Type.SUCCES);
					report.setResult(result.getInfoList());
					return report;
				});
		});
	}
	/**
	 * 執行辨識操作
	 * @return 辨識進度回報
	 * @see RecogProgress 
	 */
	public Observable<RecogProgress> execute() {
		
		List<Observable<?>> observables = new ArrayList<>();
		observables.add(init());
		observables.add(confirmBeadVersion());
		observables.add(check_std_image());
		observables.add(check_fluor_image());
		observables.add(get_result());
		
		return Observable.concat(observables)
			.takeUntil(resp->{
				if (resp instanceof RecogProgress) {
					switch(((RecogProgress)resp).getType()) {
					case FAILED:
					case SUCCES:
						return true;
					default:
						return false;
					}
				} else {
					return false;
				}
			})
			.filter(resp -> (resp instanceof RecogProgress))
			.cast(RecogProgress.class)
			.flatMap(report->{
				switch(report.getType()) {
				case FAILED:
				case SUCCES:
					return deinit().flatMap(m->Observable.just(report));
				default:
					return Observable.just(report);
				}
			});
	}
}
