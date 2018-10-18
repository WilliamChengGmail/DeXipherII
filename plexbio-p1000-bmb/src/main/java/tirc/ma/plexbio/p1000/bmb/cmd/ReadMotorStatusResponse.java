package tirc.ma.plexbio.p1000.bmb.cmd;

import tirc.lib.comm.codec.ByteArrayConverter;
import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;

@ResponseCommand( cmdID="0A" )
public class ReadMotorStatusResponse extends Command{

	private boolean MotorStatus_X;
	private boolean MotorStatus_Y;
	private boolean MotorStatus_Z;
	private boolean MotorStatus_S;
	private boolean MotorStatus_DC;
	
	// Motor X
	private void setMotorStatusX(int val) {
		if(val>0)
			MotorStatus_X = true;
		else
			MotorStatus_X = false;
	} 
	public boolean getMotorStatusX() {
		return MotorStatus_X;
	}
	
	// Motor Y
	private void setMotorStatusY(int val) {
		if(val>0)
			MotorStatus_Y = true;
		else
			MotorStatus_Y = false;
	} 
	public boolean getMotorStatusY() {
		return MotorStatus_Y;
	}
	
	// Motor Z
	private void setMotorStatusZ(int val) {
		if(val>0)
			MotorStatus_Z = true;
		else
			MotorStatus_Z = false;
	} 
	public boolean getMotorStatusZ() {
		return MotorStatus_Z;
	}
	
	// Motor S
	private void setMotorStatusS(int val) {
		if(val>0)
			MotorStatus_S = true;
		else
			MotorStatus_S = false;
	} 
	public boolean getMotorStatusS() {
		return MotorStatus_S;
	}
	
	// Motor DC
	private void setMotorStatusDC(int val) {
		if(val>0)
			MotorStatus_DC = true;
		else
			MotorStatus_DC = false;
	} 
	public boolean getMotorStatusDC() {
		return MotorStatus_DC;
	}
	
	@Override
	public byte[] encode() {
		return null;
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		ByteArrayConverter payload = new ByteArrayConverter( buf, offset, size );
		
		setMotorStatusX(payload.get1ByteUnsigned(0));
		setMotorStatusY(payload.get1ByteUnsigned(1));
		setMotorStatusZ(payload.get1ByteUnsigned(2));
		setMotorStatusS(payload.get1ByteUnsigned(3));
		setMotorStatusDC(payload.get1ByteUnsigned(4));
	}

	@Override
	public String attributeDump() {
		StringBuilder sb = new StringBuilder(256) ;
		sb.append( "MotorStatus_X=" + MotorStatus_X );
		sb.append( " ,MotorStatus_Y=" + MotorStatus_Y );
		sb.append( " ,MotorStatus_Z=" + MotorStatus_Z );
		sb.append( " ,MotorStatus_S=" + MotorStatus_S );
		sb.append( " ,MotorStatus_DC=" + MotorStatus_DC );
		return sb.toString();
	}
}
