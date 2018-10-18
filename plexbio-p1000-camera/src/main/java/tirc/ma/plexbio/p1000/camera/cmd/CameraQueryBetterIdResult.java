package tirc.ma.plexbio.p1000.camera.cmd;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import tirc.lib.comm.codec.Command;
import tirc.lib.comm.codec.ResponseCommand;
import tirc.ma.modules.reader.camera.intf.BeadInfo;

@ResponseCommand( cmdID = "CAMERA.queryBetterIdResult" )
public class CameraQueryBetterIdResult extends Command{

	int errorCode;
	List<BeadInfo> beadInfoList = new ArrayList<BeadInfo>();
	
	public List<BeadInfo> getBeadInfoList() {
		return beadInfoList;
	}

	public void setBeadInfoList(List<BeadInfo> beadInfoList) {
		this.beadInfoList = beadInfoList;
	}

	public int getErrorCode(){
		return errorCode;
	}
	
	@Override
	public byte[] encode() {
		return  (" ").getBytes();
	}

	@Override
	public void decode(byte[] buf, int offset, int size) {
		if(offset != 0 || size != buf.length)
			buf = Arrays.copyOfRange(buf, offset, offset + size);
		String data = new String(buf);
		String dataArray[] = data.split(",");
		this.errorCode = Integer.parseInt(dataArray[0]);
		if((dataArray.length-1) % 8 == 0 ){
			for(int i = 1;i<dataArray.length;i+=8){
				BeadInfo beadInfo = new BeadInfo();
				beadInfo.setId(Long.parseLong(dataArray[i]));
				beadInfo.setCx(Long.parseLong(dataArray[i+1]));
				beadInfo.setCy(Long.parseLong(dataArray[i+2]));
				beadInfo.setAng(Long.parseLong(dataArray[i+3]));
				beadInfo.setSumFluorescence(0, Long.parseLong(dataArray[i+4]));
				beadInfo.setSumFluorescence(1, Long.parseLong(dataArray[i+5]));
				beadInfo.setSumFluorescence(2, Long.parseLong(dataArray[i+6]));
				beadInfo.setSumFluorescence(3, Long.parseLong(dataArray[i+7]));
				beadInfo.setPos(beadInfoList.size());
				this.beadInfoList.add(beadInfo);
			}
		} else {
			System.out.println("data count err! dataArray.length:" + dataArray.length + ", residual is" + ((dataArray.length-1) % 8));
		}
	}

	@Override
	public String attributeDump() {
		String dumpStr = getClass().getSimpleName() + ", err:" + this.getErrorCode() + ", result size:" + beadInfoList.size();
		return dumpStr;
	}

	@Override
	public int getPriority() {
		return 0;
	}
	
	@Override
	public boolean allowPacketLoss() {
		return false;
	}

}
