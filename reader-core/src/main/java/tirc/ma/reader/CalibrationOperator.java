package tirc.ma.reader;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import io.reactivex.Observable;
import tirc.ma.modules.ModuleManager;
import tirc.ma.modules.ModuleResponse;
import tirc.ma.modules.reader.bmb.intf.RBMotorGoHomeReq;
import tirc.ma.modules.reader.bmb.intf.RBMotorGotoUnitFromA1Req;
import tirc.ma.modules.reader.bmb.intf.RBMotorHomingReq;
import tirc.ma.modules.reader.bmb.intf.RBSetBrightLedReq;
import tirc.ma.modules.reader.bmb.intf.RBSetFluorShutterReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetExposureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.Feature;
import tirc.ma.modules.reader.camera.intf.RCCameraSetFeatureReq.PixelFormat;
import tirc.ma.modules.reader.camera.intf.RCCameraSetImagePathReq;
import tirc.ma.modules.reader.camera.intf.RCCameraTakeImageDone;
import tirc.ma.modules.reader.camera.intf.RCCameraTakeImageReq;
import tirc.ma.reader.CalibrationProgress.Type;
import tirc.ma.reader.LinearRegression.Coefficient;
import tirc.ma.reader.LinearRegression.weightingMethodType;
import tirc.ma.reader.ReaderException.ReasonType;


/**
 * 
 * <b>流程說明:</b>
 * <br/>
 * 用螢光2的曝光時間, 拍攝螢光照片1388 * 1038個pixels排序後, 取中位數, 得到raw MFI <br/>
 * Raw MFI先乘以16, 從12bit的data放大成16bit的data再乘以4, 變成相當於螢光1長曝時間的data <br/>
 * 執行線性回歸, 就以這個已經放大到螢光1曝光時間的訊號來計算16個wells裡面, <br/>
 * 兩個兩個wells為2重覆, 每個濃度的MFI先取2數平均值, 然後和ENC裡面記載的預期濃度, 組成(X, Y)座標, 跑線性回歸
 * 
 * @author ryan_hsieh
 *
 */
@Component
public class CalibrationOperator {
	
	private static Logger logger = LoggerFactory.getLogger(CalibrationOperator.class) ;
				
	// lotWellsDef's order presents high bit to low bit
	private final int[] lotWellsDef = {85, 73, 61, 49, 37, 25, 13, 1, 84, 72, 60, 48, 36, 24, 12, 0};
	// keep order
    private final int[][] controlWellsDef = { 
        {90, 78, 66, 54, 42, 30, 18, 6 },
        {89, 77, 65, 53, 41, 29, 17, 5 }
    };
    //螢光值倍率
    public static final double factorMFI = 4;
    //校正斜率與截距之限制
    private int slopeLimit = 3;

    //放Lot ID的well
    private List<Integer> lotWells = new ArrayList<>();
    //放螢光校正液的wells
    private List<Integer> controlWells = new ArrayList<>();    
        
    private int expTime = 50000;
    private String imagePath = "d:\\";
    private boolean deleteRawImage = true;
    private int lotNo = 0;
    private HashMap<Integer, Integer> allResult = new HashMap<>();
    private int jpgQuality = -1;
    
	private double[] results;
    private double[] standards;
    private double[] lowerBounds;
    private double[] upperBounds;
    private double[] calibResults;
    private double[] cvResults;
    
    private List<Integer> incorrectControlWells = new ArrayList<>();
    
    private Coefficient coefficient = null;
    
	@Autowired 
	private ModuleManager mm;
	@Autowired 
	private Plate96Info plateInfo;

	private boolean reqCancel;
	
	private boolean resultValid = false;
    
    public CalibrationOperator() {    	
    	for (int i=0; i<lotWellsDef.length; i++) {
    		lotWells.add(lotWellsDef[i]);
    	}
    	for (int ri = 0; ri<controlWellsDef.length; ri++) {
    		for (int li = 0; li < controlWellsDef[ri].length; li++) {
    			controlWells.add(controlWellsDef[ri][li]);
    		}
    	}
    }
    /**
     * 取得結果數據
     * @return
     */
    public double[] getResults() {
    	return this.results;
    }
    /**
     * 取得標準數據
     * @return
     */
    public double[] getStandards() {
    	return this.standards;
    }
    /**
     * 取得校正完的結果數據
     * @return
     */
    public double[] getCalibResults() {
    	return this.calibResults;    	
    }
    /**
     * 取得校正完結果的變異係數(cv)
     * @return
     */
    public double[] getCvResults() {
    	return this.cvResults;
    }
    /**
     * 取得lot wells
     * @return
     */
    public List<Integer> getLotWells() {
    	return lotWells;
    }
    public void setLotWells(List<Integer> wells) {
    	lotWells = wells;    	
    }
    /**
     * 取得control wells
     * @return
     */
    public List<Integer> getControlWells() {
    	return controlWells;
    }
    public void setControlWells(List<Integer> wells) {
    	controlWells = wells;
    }
    /**
     * 取得不正確的control wells
     * @return
     */
    public List<Integer> getIncorrectControlWells() {
    	return incorrectControlWells;
    }
    /**
     * 取得校正參數
     * @return
     */
    public Coefficient getCoefficient() {
    	return coefficient;
    }
    
	public int getExpTime() {
		return expTime;
	}
	/**
	 * 設定曝光值
	 * @param expTime 曝光值設定(單位:us)
	 */
	public void setExpTime(int expTime) {
		this.expTime = expTime;
	}
	
	public String getImagePath() {
		return this.imagePath;
	}
	/**
	 * 設定相片儲存位置
	 * @param path
	 */
	public void setImagePath(String path) {
		this.imagePath = path;
	}
		
	public boolean isDeleteRawImage() {
		return deleteRawImage;
	}
	/**
	 * 是否儲存原始照片(RAW)
	 * @param deleteRawImage true:刪除原始照片,false:保留原始照片
	 */
	public void setDeleteRawImage(boolean deleteRawImage) {
		this.deleteRawImage = deleteRawImage;
	}
	
	/**
	 * 取得校正盤Lot編號
	 * @return
	 */
	public int getLotNo() {
		return lotNo;
	}
	/**
	 * 取得well索引及螢光值對照表
	 * @return
	 */
	public HashMap<Integer, Integer> getResult() {
		return this.allResult;
	}
	public void setCalibrationData(double[] value, double[] upper, double[] lower ) {
		this.standards = value;
		this.upperBounds = upper;
		this.lowerBounds = lower;
	}
	/**
	 * 取消校正操作
	 */
	public void cancel() {
		this.reqCancel = true;
	}
	
    public int getJpgQuality() {
		return jpgQuality;
	}
    /**
     * 設定jpg品質
     * @param jpgQuality
     */
	public void setJpgQuality(int jpgQuality) {
		this.jpgQuality = jpgQuality;
	}
	/**
	 * 執行校正操作，執行完成後馬達回到原點
	 * @return
	 */
	public Observable<CalibrationProgress> execute() {
		return execute(true);
	}
	/**
	 * 執行校正操作，執行完成後馬達是否回到原點
	 * @param bMotorGoHome 馬達是否回到原點, true:回原點, false:不回原點
	 * @return
	 */
	public Observable<CalibrationProgress> execute(boolean bMotorGoHome) {
    	return Observable.defer(()->{
    		
			// create root folder & set camera image storage path    		
			mm.execute(new RCCameraSetImagePathReq(imagePath+"\\")).blockingSubscribe();
			
			lotNo = 0;
			coefficient = null;			
			incorrectControlWells.clear();
			allResult.clear();
			results = null;
			standards = null;
			lowerBounds = null;
		    upperBounds = null;
			
		    this.reqCancel = false;
		    this.resultValid = false;
		    
    		List<Observable<?>> obList = new ArrayList<>();
    		obList.add(motorHoming());
    		obList.add(setCameraPixelFormat(PixelFormat.Mono12));
    		obList.add(setCondition(0,0,expTime));   //sync D1 behavior
    		obList.add(scanWells(lotWells));
    		obList.add(scanLotWellDone());
    		obList.add(scanWells(controlWells));
    		obList.add(scanControlWellDone());
    		obList.add(setCondition(0,0,expTime));
    		obList.add(calculateParam());
    		if (bMotorGoHome) obList.add(motorGoHome());
    		
    		return Observable.concat(obList)
    				.doOnNext(item->{
    					if (reqCancel) throw new ReaderException(ReaderException.ReasonType.USER_CANCEL); 
    				})
    				.filter(item->item instanceof CalibrationProgress)
    				.cast(CalibrationProgress.class)
    				.doFinally(()->{
    					setCondition(0,0,expTime).subscribe();
    				});
    	});
    }
	
	private Observable<ModuleResponse> setCameraPixelFormat(PixelFormat format) {
		return Observable.defer(()->{
			RCCameraSetFeatureReq req = new RCCameraSetFeatureReq();
			req.setFeature(Feature.PixelFormat, format.name());			
			return mm.execute(req);			
		});
	}

	private Observable<CalibrationProgress> scanControlWellDone() {
		return Observable.fromCallable(()->{
									
			CalibrationProgress progress = new CalibrationProgress();
			progress.setType(Type.ControlWell_Done);
			return progress;
		});
	}

	private Observable<CalibrationProgress> scanLotWellDone() {
		CalibrationProgress progress = new CalibrationProgress();
		progress.setType(Type.LotWell_Done);
		return Observable.just(progress);
	}

	private Observable<ModuleResponse> motorHoming() {
		return Observable.defer(()->mm.execute(new RBMotorHomingReq(true)));
	}
	
	private Observable<ModuleResponse> motorGoHome() {
		return Observable.defer(()->mm.execute(new RBMotorGoHomeReq()));
	}
	
	private Observable<ModuleResponse> setCondition(int fluorShutter, int brLed, int expTime) {
		return Observable.defer(()-> {
			logger.debug("fluor:{}, br:{}, expTime:{}", fluorShutter, brLed, expTime);
			List<Observable<ModuleResponse>> observables = new ArrayList<>();
			// close flour shutter
			observables.add(mm.execute(new RBSetFluorShutterReq(fluorShutter)));
			// turn on BrightLED
			observables.add(mm.execute(new RBSetBrightLedReq(brLed)));
			// set camera exposure
			observables.add(mm.execute(new RCCameraSetExposureReq(expTime)));			
			
			return Observable.concat(observables);
		});
	}
	
	private Observable<ModuleResponse> gotoWell(int index)  {
		return Observable.defer(()-> {
			LocationInPlate loc = plateInfo.getWell(index);
			logger.debug("goto well:{} loc(fromA1):({},{})", index, loc.getX(), loc.getY());
			return mm.execute(new RBMotorGotoUnitFromA1Req(loc.getX(), loc.getY(), 0));
		});
	}
	
	private Observable<String> takeImage() {
	
		return Observable.defer(()->{
			return mm.execute(new RCCameraTakeImageReq())
					.filter(resp->resp instanceof RCCameraTakeImageDone)
					.cast(RCCameraTakeImageDone.class)
					.map(resp->resp.getImagePath());			
		});		
	}
		
	private Observable<CalibrationProgress> preprocess(int wellId, String path) {
		return Observable.fromCallable(()->{
			logger.debug("preprocesss - well:{} path:{}", wellId, path);

			int count = 0;
			// rename 			
			File origFile = new File(path);		
			File newFile = new File(origFile.getParent(), Plate96Info.Index2Name(wellId)+".tiff");
			
			while (!origFile.renameTo(newFile)) {
				Thread.sleep(100);
				count++;
				logger.debug("image not ready, retry({})", count);
			}
			logger.debug("preprocesss - rename well:{} path:{}", wellId, newFile.getCanonicalPath());			
			
			Mat mat = Imgcodecs.imread(newFile.getCanonicalPath(), Imgcodecs.CV_LOAD_IMAGE_UNCHANGED);  //12bit 		
			short[] buffer= new short[mat.rows()*mat.cols()*mat.channels()];  //channels should be 1 
		    mat.get(0,0,buffer); //using short type has no overflow problem to take 12bit data.  
		    int mfi = RB_GetPixelFLResults(buffer); //12bit  
		    logger.debug("preprocess - well:{} raw mfi:{}", wellId, mfi);

			CalibrationProgress progress = new CalibrationProgress();
			progress.setWellIdx(wellId);
			progress.setRawValue(mfi);
			
		    if (lotWells.contains(wellId)) {
		    	int value = doScanLotIDbyFluorescence(wellId, mfi);
				progress.setType(CalibrationProgress.Type.LotWell);
		    	progress.setValue(value);
		    } else {
		    	int value = doScanMFI(wellId, mfi);
				progress.setType(CalibrationProgress.Type.ControlWell);
		    	progress.setValue(value);
		    }
		    
			// covert to jpg
			String jpgImgPath = ImageUtil.tiff2Jpg(newFile.getCanonicalPath(), deleteRawImage, this.jpgQuality);		
			logger.debug("preprocesss - convert raw to jpg:{}", jpgImgPath);
			progress.setImgPath(jpgImgPath);
			
			return progress;
		});
	}
	
	private int doScanLotIDbyFluorescence(int wellId, int mfi) {
		int pos;
		for (pos=0; pos<this.lotWellsDef.length; pos++) {
			if (wellId==lotWellsDef[pos]) break;
		}
		int value = (mfi < 500)?0:1;		
		logger.debug("set lot bit{}: {}", pos, value);		
		lotNo += (value<<pos);
		logger.debug("lotNo:{}", lotNo);
		return value;
	}
	
	private int doScanMFI(int wellId, int mfi) {
		mfi = fixResult(mfi);
		logger.debug("control well:{} fixed mfi:{}", wellId, mfi);
		allResult.put(wellId, mfi);
		return mfi;
	}
	
	private static int fixResult(int mfi) {
		mfi = (int) (mfi * factorMFI); //simulate exposure time (200000us) 
		return (int)(mfi*16); //12bit->16bit
	}

	private Observable<CalibrationProgress> takeWellImageAndPreprocess(int wellId) {
		return Observable.defer(()->{
			List<Observable<?>> obTakeWellImage = new ArrayList<>();
			obTakeWellImage.add(gotoWell(wellId));
			obTakeWellImage.add(setCondition(1,0,expTime)); //sync D1 behavior
			obTakeWellImage.add(takeImage());
			obTakeWellImage.add(setCondition(0,0,expTime)); //sync D1 behavior
			
			return Observable.concat(obTakeWellImage)
			.filter(item->item instanceof String)
			.cast(String.class)
			.flatMap(path->preprocess(wellId, path));			
		});
	}
	
	private Observable<CalibrationProgress> scanWells(List<Integer> wells) {
		return Observable.defer(()->{
			return Observable.fromIterable(wells)
			.flatMap(idx->{
				CalibrationProgress progress = new CalibrationProgress();
				progress.setType(Type.GotoWell);
				progress.setWellIdx(idx);
					
				List<Observable<CalibrationProgress>> obList = new ArrayList<>();
				obList.add(Observable.just(progress));  // trigger a goto event, let UI show animation
				obList.add(takeWellImageAndPreprocess(idx));					
				return Observable.concat(obList);
			}, 1);		
		});
	}
	
	private Observable<CalibrationProgress> calculateParam() {
		return Observable.fromCallable(()->{
			
			if (!checkCalibrationValidSp()) {
				throw new ReaderException(ReasonType.CALIB_RESULT_OUT_OF_RANGE);
			}
			
			prepareResult();			
			
			LinearRegression lr = new LinearRegression(results, standards, weightingMethodType.YSquare);
			Coefficient coef = lr.getCurve();
			
				
			logger.debug("LinearRegression slope:{} intercept:{}", coef.getSlope(), coef.getIntercept());
			
            if (coef.getSlope() < 1 / this.slopeLimit || coef.getSlope() > this.slopeLimit)
            {
                //throw new RuntimeException("Calibration slope is out of range.");
            	throw new ReaderException(ReasonType.CALIB_SLOPE_INCORRECT);
            }
			
            if (!CV_Check(this.results, this.standards, coef.getSlope(), coef.getIntercept())) {
            	//throw new RuntimeException("CV of all targets should be  <= 5%.");
            	//throw new ReaderException(ReasonType.CALIB_CV_INCORRECT);
            	this.resultValid = false;
            } else {
            	this.resultValid = true;
            }
			
			// intercept value fix, Tom said the intercept will multiply by 2. reason? 
			int intercept = (int)coef.getIntercept() * 2;
			coef.setIntercept(intercept);	
            
            this.coefficient = coef;            
            
			CalibrationProgress progress = new CalibrationProgress();
			progress.setType(CalibrationProgress.Type.Calculate_Done);
			progress.setCoefficient(coef);
			return progress;
		});
	}
	
	private void prepareResult() {
		int repeat = this.controlWellsDef.length;
		int numPoints  = this.controlWellsDef[0].length;
		
		results = new double[numPoints];
				
		for (int n=0; n<numPoints; n++) {
			int sum = 0;
			for (int r=0; r<repeat; r++) {
				int wid = controlWellsDef[r][n];
				sum += this.allResult.get(wid);
			}
			results[n] = sum / repeat;
		}
		
		logger.debug("result data:{}", results);			

		
	}
/*
	private String tiff2Jpg(String path, boolean delRawImage) {		
    	try {    		
    		Mat mat = Imgcodecs.imread(path, Imgcodecs.CV_LOAD_IMAGE_UNCHANGED);
    		mat.convertTo(mat, CvType.CV_16UC1, (double)1/16);
    		mat.convertTo(mat,  CvType.CV_8UC1);    		
    		String newPath = path.substring(0, path.lastIndexOf('.'))+".jpg";
    		
    		Imgcodecs.imwrite(newPath, mat);

    		if (delRawImage) {
    			File f = new File(path);
    			f.delete();
    		}
    		
        	return newPath;    		    		
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
		return null;
	}	
*/	
    private static int RB_GetPixelFLResults(short[] buffer) {

    	//sort
		Arrays.sort(buffer);
		
		//Median
		double rtn = 0;
		if (buffer.length % 2 == 0)
			rtn = (buffer[buffer.length / 2] + buffer[buffer.length / 2 - 1]) / 2;
		else
			rtn = buffer[buffer.length / 2];

		return (int)rtn;    	
    }
	
    private boolean CV_Check(double[] rawVals, double[] targetVals, double slope, double intercept)
    {    	
    	boolean result = true;
    	int length = targetVals.length;
        double[] caliVals = new double[length];

        //to get xValues
        for (int j = 0; j < length; ++j)
        {
            caliVals[j] = rawVals[j] * slope + intercept;
        }
        
        this.calibResults = caliVals;
        
        double[] cvVals = new double[length];
        for (int j = 0; j < length; j++)
        {
            double mean = (targetVals[j] + caliVals[j]) / 2;
            double variance = ((targetVals[j] - mean) * (targetVals[j] - mean) + (caliVals[j] - mean) * (caliVals[j] - mean)) / 2;
            double std = Math.sqrt(variance);
            cvVals[j] = std / mean;
        }
        
        this.cvResults = cvVals;
        
        logger.debug("raw data:{}", rawVals);
        logger.debug("target data:{}", targetVals);
        logger.debug("calib data:{}", caliVals);
        logger.debug("cv data: {}", cvVals);
        
        for(int j=0; j < length; j++)
        {
            if (cvVals[j] > 0.05) {
            	result = false;
            	//record error wells
            	for (int r=0; r<controlWellsDef.length; r++) {
            		this.incorrectControlWells.add(controlWellsDef[r][j]);
            	}
            }
        }
        return result;        
    }  
    
    /// 檢查校正初始資料是否合格
    private boolean checkCalibrationValidSp()
    { 
    	boolean result = true;
    	if (null==this.standards || null==this.lowerBounds || null==this.upperBounds) {
    		//throw new RuntimeException("Calibration failed: calibration definition not found");
        	ReaderException exception = new ReaderException(ReasonType.CALIB_DEF_DATA_NOT_FOUND);
        	throw exception;
    	}
    	
       	int numPoints = standards.length;
       	int repeat = controlWellsDef.length;
       	       	
       	//檢查repeate次數
        //檢查kit點數
        if (repeat < 1 || repeat > 12)
        {        	
            //throw new RuntimeException("Calibration failed: Invalid repeat number (repeat between 1 to 12)");
        	ReaderException exception = new ReaderException(ReasonType.CALIB_INVALID_REPEAT_NUMBER);
        	throw exception;
        }
        //檢查kit點數
        if (numPoints < 2)
        {
        	//throw new RuntimeException("Calibration failed: Insufficent control point definition in calibration kit. (< 2 point)");
        	ReaderException exception = new ReaderException(ReasonType.CALIB_DEF_DATA_NOT_ENOUGH);
        	throw exception;        	
        }

        //檢查校準原始值數量
        if (this.allResult.size() % repeat != 0)
        {
        	//throw new RuntimeException("Calibration failed: illegal control point number (not satisfy to repeat number).");
        	ReaderException exception = new ReaderException(ReasonType.CALIB_RESULT_NUM_MISMATCHED);
        	throw exception;        	

        }
        if (this.allResult.size()/repeat != numPoints)
        {
            //throw new RuntimeException("Calibration failed: Number of calibration points mismatched.");
        	ReaderException exception = new ReaderException(ReasonType.CALIB_RESULT_NUM_MISMATCHED);
        	throw exception;
        }
        for (int i = 0; i < numPoints; i++)
        {
            //各重複值都檢查
        	for (int r=0; r < repeat; r++) {
        		int wid = this.controlWellsDef[r][i];
        		if (!allResult.containsKey(wid)) throw new RuntimeException("Repeat number not matched");
        		int value = allResult.get(wid);
                //檢查上下限
                logger.debug("control point well = {}, MFI = {} should be > {} and < {}", wid, value, lowerBounds[i], upperBounds[i]);
                if (value < lowerBounds[i] || value > upperBounds[i])
                {
                	//String msg = String.format("Calibration failed due to un-matched control MFI at well[%d].",Plate96Info.Index2Name(wid));
                    //throw new RuntimeException(msg);
                	this.incorrectControlWells.add(wid);
                	result = false;
                }
        	}
        }   
        return result;
    }
    
	public boolean isResultValid() {
		return resultValid;
	}

    
	public static int getImageMfi(String path) {
		Mat mat = Imgcodecs.imread(path, Imgcodecs.CV_LOAD_IMAGE_UNCHANGED);  //12bit 	
		short[] buffer= new short[mat.rows()*mat.cols()*mat.channels()];  //channels should be 1 
	    mat.get(0,0,buffer); //using short type has no overflow problem to take 12bit data.  
	    int mfi = RB_GetPixelFLResults(buffer); //12bit
	    return mfi;
	}
	
	public static int getImageNormalizeMfi(String path, double factor) {
		int mfi = getImageMfi(path);
		return fixResult(mfi, factor);		
	}
		
	public static int fixResult(int mfi, double factor) {
		mfi = (int) (mfi * factor); //simulate exposure time (200000us) 
		return (int)(mfi*16); //12bit->16bit
	}
	
}
