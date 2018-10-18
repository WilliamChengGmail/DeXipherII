package tirc.ma.dexipher_model;

import tirc.tool.rdbasst.EnumCode;

public enum EFrameFormat {
	RAW("jpg")
	,JPEG_80("jpg")
	;

	private String fileExtName ;
	private EFrameFormat( String fileExtName ) {
		this.fileExtName = fileExtName ;
	}

	public String getFileExtName() {
		return fileExtName ;
	}
}
