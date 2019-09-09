package tirc.ma.dexipher2.tools;

public class FormulaEvaluator {
	
    private ScriptChecker sc = new ScriptChecker();
    private FormulaDesc fd = null;
    
    public FormulaEvaluator() {    	
    }
    
    public void setVariable(String name, double value) {
    	sc.setVariable(name, value);
    }
    
    public void setFormulaDesc(FormulaDesc fd) {
    	this.fd = fd;
    }    
    public void check() throws Exception{
		sc.check(fd.getCompleteFormula());
    }
    public boolean evaluate() throws Exception{
    	if (fd.isNonnegativeComparison()) {
    		boolean leftNegativeCheck = sc.check(fd.getLeftExpr() + "< 0");
    		boolean rightNegativeCheck = sc.check(fd.getRightExpr() + "< 0"); 
    		
    		String leftExpress = leftNegativeCheck?"0":fd.getLeftExpr();
    		String rightExpress = rightNegativeCheck?"0":fd.getRightExpr();

    		return sc.check(leftExpress+fd.getCmp()+rightExpress);    		
    	} else {
    		return sc.check(fd.getCompleteFormula());
    	}    	
    }
}
