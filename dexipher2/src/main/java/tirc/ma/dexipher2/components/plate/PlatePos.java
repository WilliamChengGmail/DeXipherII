package tirc.ma.dexipher2.components.plate;

public class PlatePos {
	int row;
	int col;
	public PlatePos(int row, int col){
		this.row = row;
		this.col = col;
	}
	
	public String toString(){
		return this.row+","+this.col;
	}
	
	@Override
	public boolean equals(Object o){
		if(o instanceof PlatePos){
			PlatePos pos = (PlatePos)o;
			if(row == pos.row && col == pos.col)
				return true;
			else
				return false;
		}else
			return false;
	}
}
