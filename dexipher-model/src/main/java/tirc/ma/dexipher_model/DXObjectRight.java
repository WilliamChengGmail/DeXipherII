package tirc.ma.dexipher_model;

import tirc.authority.ObjectRight;

public class DXObjectRight extends ObjectRight {

	public void setRight( EObjectRight right, boolean enabled ) {
		this.setRight( right.ordinal(), enabled );
	}
}
