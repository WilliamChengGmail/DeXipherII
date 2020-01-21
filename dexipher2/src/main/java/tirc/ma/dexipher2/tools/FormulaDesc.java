package tirc.ma.dexipher2.tools;

public class FormulaDesc {	
	
	private String leftExpr = "";
	private String rightExpr = "";
	private String cmp = "";
	private String yesMappingMsg = "T";
	private String noMappingMsg = "F";
	private boolean nonnegativeComparision = true;
		
	public FormulaDesc() {		
	}
	
	public String getLeftExpr() {
		return leftExpr;
	}
	public void setLeftExpr(String leftExpr) {
		this.leftExpr = leftExpr;
	}
	public String getRightExpr() {
		return rightExpr;
	}
	public void setRightExpr(String rightExpr) {
		this.rightExpr = rightExpr;
	}
	public String getCmp() {
		return cmp;
	}
	public void setCmp(String cmp) {
		this.cmp = cmp;
	}	
	public String getYesMappingMsg() {
		return yesMappingMsg;
	}
	public void setYesMappingMsg(String yesMappingMsg) {
		this.yesMappingMsg = yesMappingMsg;
	}
	public String getNoMappingMsg() {
		return noMappingMsg;
	}
	public void setNoMappingMsg(String noMappingMsg) {
		this.noMappingMsg = noMappingMsg;
	}
	
	public boolean isNonnegativeComparison() {
		return nonnegativeComparision;
	}

	public void setNonnegativeComparison(boolean nonnegativeComparision) {
		this.nonnegativeComparision = nonnegativeComparision;
	}

	public String getCompleteFormula() {
		return leftExpr + cmp + rightExpr;
	}	
	
	//#585 - 公式比較符號，== 改成 =
	public String getCompleteComputableFormula() {
		return leftExpr + ("=".equals(cmp)?"==":cmp) + rightExpr;
	}
	
	public String getMappingMessage(boolean result) {
		return result?yesMappingMsg:noMappingMsg;
	}

}
