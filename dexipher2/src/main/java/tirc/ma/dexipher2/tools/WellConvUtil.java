package tirc.ma.dexipher2.tools;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import tirc.ma.dexipher_model.AssayWell;
import tirc.ma.dexipher_model.Bead;
import tirc.ma.dexipher_model.EAssayWellStatus;
import tirc.ma.dexipher_model.ERecognitionVersion;
import tirc.ma.modules.reader.camera.intf.BeadInfo;
import tirc.ma.modules.reader.camera.intf.BeadVersionEnum;
import tirc.ma.reader.FramePattern;
import tirc.ma.reader.FrameScanResult;
import tirc.ma.reader.WellScanResult;
import tirc.ma.reader.WellScanResult.Status;

public class WellConvUtil {
	
	public static WellScanResult convert(AssayWell well, FramePattern pattern) {
		return convert(well, pattern, null);
	}
	
	public static WellScanResult convert(AssayWell well, FramePattern pattern, List<Bead> beads) {
		WellScanResult wellResult = new WellScanResult();
		wellResult.setWellIdx(well.getWellIdx());
		wellResult.setRowNum(pattern.getRowNum());
		wellResult.setColNum(pattern.getColNum());
		EAssayWellStatus status = well.getStatus();
		
		if (EAssayWellStatus.PREPARE==status) return null;
		
		if (status.getHasPic()) {
			wellResult.setStatus(Status.NORMAL);
		} else {
			wellResult.setStatus(Status.NO_FOCUS);
		}
		
		ERecognitionVersion recogVersion = well.getVersion();
		switch (recogVersion) {
		case V6:
			wellResult.setBeadVersion(BeadVersionEnum.V6);
			break;
		case V7:
			wellResult.setBeadVersion(BeadVersionEnum.V7);
			break;
		default:
			wellResult.setBeadVersion(BeadVersionEnum.UNKNOWN);
			break;			
		}
		
		Map<Integer, FrameScanResult> frames = new HashMap<>();
		for (int frameIdx:pattern.getSequence() ) {
			FrameScanResult frameResult = new FrameScanResult();
			frameResult.setWellIdx(well.getWellIdx());
			frameResult.setIdx(frameIdx);
			frames.put(frameIdx, frameResult);
			wellResult.addFrame(frameResult);
		}
		
		if (null!=beads) { 
			//僅加入指定的beads
			beads.forEach(bead->{
				int frameIdx = bead.getFrameIdx();
				FrameScanResult frameResult = frames.get(frameIdx);
				BeadInfo rawBead = BeadConvUtil.convert(bead);
				frameResult.getResult().add(rawBead);
			});
		} else {
			//加入所有的beads
			Map<String, List<Bead>> beadData = well.getBeads();
			if (null != beadData) {			
				beadData.entrySet().stream()
				.forEach(item->{
					for (Bead bead:item.getValue()) {
						int frameIdx = bead.getFrameIdx();				
						FrameScanResult frameResult = frames.get(frameIdx);					
						BeadInfo rawBead = BeadConvUtil.convert(bead);
						frameResult.getResult().add(rawBead);	
					}
				});
			}
		}

		return wellResult;
	}
}
