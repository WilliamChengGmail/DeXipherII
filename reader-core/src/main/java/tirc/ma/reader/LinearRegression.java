package tirc.ma.reader;

/**
 * 線性回歸工具，參考DeXipher一代實作 
 *
 */
public class LinearRegression { 
	/**
	 * 線性回歸結果
	 */
	 public class Coefficient {
		 private double slope;
		 public double getSlope() {
			return slope;
		}
		public void setSlope(double slope) {
			this.slope = slope;
		}
		public double getIntercept() {
			return intercept;
		}
		public void setIntercept(double intercept) {
			this.intercept = intercept;
		}
		private double intercept;
		 
		 public Coefficient() {			 
		 }
		 public Coefficient(double slope, double intercept) {
			 this.slope = slope;
			 this.intercept = intercept;
		 }
		 
		 
		 
	 }
	/* fomula
     * y=a xi+bi
    */

    //public double RSquare { get; protected set; }
    //public double error { get; protected set; }
	
	/**
	 * 權重類別
	 */
    public enum weightingMethodType
    {
    	/**
    	 * Customized
    	 */
        customize(-1),  //Customized 
        /**
         * None Weighting
         */
        None(0),   		// none Weighting
        /**
         * 1/Y
         */
        Y(1),      		// 1/Y
        /**
         * 1/Y^2
         */
        YSquare(2);    	// 1/Y^2
        
        private int value;
        
        private weightingMethodType(int value) {
            this.value = value;
        }
     
        public int getValue() {
            return this.value;
        }
    };

    //public double[] does { get; protected set; }
    //public double[] respons { get; protected set; }    
    //public double[] weights { get; protected set; }
    //public weightingMethodType weightingMethod { get; protected set; }
    private double[] does;
    private double[] respons;
    private double[] weights;
    private weightingMethodType weightingMethod;

    /// <summary>
    /// 初始化linear regression物件
    /// </summary>
    /// <param name="does">The does.</param>
    /// <param name="respons">The respons.</param>
    /// <exception cref="System.ArgumentException">Number of respons is mismatched to respons;does, respons</exception>
    /**
     * 初始化linear regression物件
     * @param does
     * @param respons
     */
    private void initial(double[] does, double[] respons)
    {
        if (does.length != respons.length) { throw new RuntimeException("data length not equal(does/respons)."); }
        if (does.length < 2) throw new RuntimeException("Not enough points");
        this.does = does;
        this.respons = respons;
    }
    /// <summary>
    /// 依權重陣列初始化linear regression物件
    /// </summary>
    /// <param name="does">The does.</param>
    /// <param name="respons">The respons.</param>
    /// <param name="weights">The weights.</param>
    /// <exception cref="System.ArgumentException">
    /// Number of weights is mismatched to does/respons;weights
    /// </exception>
    /**
     *  依權重陣列初始化linear regression物件
     * @param does
     * @param respons
     * @param weights
     */
    public LinearRegression(double[] does, double[] respons, double[] weights)
    {
        this.initial(does, respons);
        if (does.length != weights.length) { throw new RuntimeException("data length not equal(does/weights)."); }
        this.weights = weights;
        this.weightingMethod = weightingMethodType.customize;
    }

    /// <summary>
    /// 依指定權重方式初始化linear regression物件
    /// </summary>
    /// <param name="does">The does.</param>
    /// <param name="respons">The respons.</param>
    /// <param name="method">The method.</param>
    /// <exception cref="System.InvalidProgramException"></exception>
    /**
     * 依指定權重方式初始化linear regression物件
     * @param does
     * @param respons
     * @param method
     */
    public LinearRegression(double[] does, double[] respons, LinearRegression.weightingMethodType method)
    {
        this.initial(does, respons);
        if (method.getValue() < 0)
        {
            throw new RuntimeException(method.name() + " is not supported");
        }
        else
        {
            this.weights = new double[this.does.length];
            for (int i = 0; i < this.weights.length; ++i)
            {
                switch (method)
                {
                    case None:
                        this.weights[i] = 1;
                        break;
                    case Y:
                        this.weights[i] = 1 / this.respons[i];
                        break;
                    case YSquare:
                        this.weights[i] = 1 / Math.pow(this.respons[i], 2);
                        break;
                }
            }
            this.weightingMethod = method;
        }
    }
    
    /**
     * 計算參數值
     */
    public Coefficient getCurve() {
    	    	
        double[] wYs = weightMFIs(this.respons, this.weights);
        double[] wXs = weightMFIs(this.does, this.weights);

        double wSum = arraySum(this.weights);
        double xAvg = arraySum(wXs) / wSum;
        double yAvg = arraySum(wYs) / wSum;


        double xySum = 0;
        double xxSum = 0;

        for (int i = 0; i < this.does.length; ++i)
        {
            //xySum += (wXs[i] - xAvg) * (wYs[i] - yAvg);
            //xxSum += Math.Pow(wXs[i]- xAvg, 2);
            xySum += this.weights[i] * (this.does[i] - xAvg) * (this.respons[i] - yAvg);
            xxSum += this.weights[i] * Math.pow(this.does[i] - xAvg, 2);
        }

        if (xxSum==0) { throw new RuntimeException("Devied by Zero,(xxSum)"); } 

        double slope = xySum / xxSum;
        double intercept = yAvg - (xAvg*slope);
        
        return new Coefficient(slope, intercept);
    }

    /// <summary>
    /// 建立weighted的array值
    /// </summary>
    /// <param name="MFIs">The mf is.</param>
    /// <param name="weights">The weights.</param>
    /// <returns></returns>
    private double[] weightMFIs(double[] MFIs, double[] weights)
    {
        if (MFIs.length < 1) throw new RuntimeException("Empty array");
        if (MFIs.length != weights.length) throw new RuntimeException("Length of MFIs and weights mismatch");

        double[] rtn = new double[MFIs.length];
        for (int i = 0; i < MFIs.length; ++i)
        {
            rtn[i] = MFIs[i] * weights[i];
        }
        return rtn;
    }

    /// <summary>
    /// Arrays the sum.
    /// </summary>
    /// <param name="arr">The arr.</param>
    /// <returns></returns>
    private double arraySum(double[] arr)
    {
        if (arr.length < 1) throw new RuntimeException("Empty array");
        double sum = 0;
        //foreach (double a in arr) sum += a;
        for (double a:arr) sum += a;
        return sum;
    }

    public double RSS()
    {
        double s, i;
        Coefficient coefficient = getCurve();
        s = coefficient.getSlope();
        i = coefficient.getIntercept();

        double RSS = 0;

        for (int j = 0; j < this.does.length; ++j)
        {
            RSS+=Math.pow(this.respons[j]-(this.does[j]*s+i),2);
        }

        return RSS;
    }

    public double SSE()
    {
        double yAvg = average(this.respons, this.weights);
        double s, i;
        Coefficient coefficient = getCurve();
        s = coefficient.getSlope();
        i = coefficient.getIntercept();

        double SSE = 0;
        for (int j = 0; j < this.does.length; ++j) SSE += Math.pow(this.respons[j] - (this.does[j] * s - yAvg), 2);
        return SSE;
        
    }

    /// <summary>
    /// 計算weighted後之array 平均值
    /// </summary>
    /// <param name="arr">數值陣列.</param>
    /// <param name="weight">權值陣列(選項), 長度需與數值陣列一致, 若不指定, 預設為全部為1</param>
    /// <returns></returns>
    /// <exception cref="System.NotFiniteNumberException">數值陣列為空陣列</exception>
    /// <exception cref="System.Exception">權值陣列與數值陣列長度不一致</exception>
    public double average(double[] arr,double[] weight)
    {
        if ( arr==null || arr.length < 1) { throw new RuntimeException("Empty array"); }

        double aSum = 0;
        if (weight == null)
        {
            //foreach (double d in arr) aSum += d;
        	for (double d: arr) aSum += d;
            return aSum / arr.length;
        }
        
        if (weight.length != arr.length) { throw new RuntimeException("Lenght of array and weight mismatch"); }

        double wSum = 0;
        //foreach (double d in weight) wSum += d;
        for (double d:weight) wSum += d;

        for (int i = 0; i < arr.length; ++i) { aSum += arr[i] * weight[i]; }
        return aSum / wSum;
    }
    
}
