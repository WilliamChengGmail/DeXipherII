package tirc.ma.dexipher2.views.protocol;

import javafx.beans.binding.StringBinding;
import tirc.ma.dexipher2.I18N;
import tirc.ma.dexipher2.ServerManager;
import tirc.ma.dexipher2.views.protocol.ProtocolController.ProtocolItem;
import tirc.ma.dexipher2.views.wm.IEventListener;
import tirc.ma.dexipher2.views.wm.Workspace;
import tirc.ma.dexipher_model.EProtocolType;
import tirc.ma.dexipher_model.Panel;
import tirc.ma.dexipher_model.Protocol;

//#456 - [CR20190417-2.1.1]	新增 RUO Qualitative and Quantitative Tab中Add Protocol 按鍵
public class ProtocolEditorFactory {

	public enum Result{
		SAVED
	}
	
	public static void show(Workspace ws, EProtocolType type, ProtocolExtData data, boolean editable, IEventListener listener) {
		Protocol protocol = data.getProtocol();
		Panel refPanel = data.getPanel();
		String owner = data.getOwner();

		ProtocolDetailController controller = ProtocolDetailController.create();
		controller.loadProtocol(type, owner, protocol, refPanel, editable);
		
		//notify listener 
		controller.getSaveSubject()
		.subscribe(result->{
			if (null!=listener) listener.onNotify(Result.SAVED, result);
		});

		StringBinding sb;
		if (null==protocol) { //new protocol
			if (EProtocolType.QUALITATIVE==type) {
				sb = I18N.createStringBinding("protocol_detail.title.new_qualitative");
			} else {
				sb = I18N.createStringBinding("protocol_detail.title.new_quantitative");
			}
		} else {
			if (editable) {
				sb = I18N.createStringBinding("protocol_detail.title.modify", protocol.getProtocolName());
			} else {
				sb = I18N.createStringBinding("protocol_detail.title.view", protocol.getProtocolName());
			}
		}
		ws.showChildWindowEx(sb, controller);	
	}
		
	public static ProtocolExtData getProtocolExtData(ProtocolItem item, ServerManager server) {
		String owner = server.getLoginUser().getAccount();

		Protocol protocol = null;
		Panel refPanel = null;

		if (null != item ) {
			String protocolId = item.getProtocol().getId();
			if (null != protocolId && !protocolId.isEmpty()) {
				protocol = server.findProtocolByID(protocolId);
				String panelId = protocol.getPanelId();
				if (null != panelId && !panelId.isEmpty()) {
					refPanel = server.findPanelByID(panelId);
				}
				owner = item.getProtocol().getOwner();
			}
		}
		
		ProtocolExtData detail = new ProtocolExtData(protocol, refPanel, owner);

		return detail;
	}
	
	
	public static class ProtocolExtData {
		private Protocol protocol;
		private Panel panel;
		private String owner;
		
		public ProtocolExtData(Protocol protocol, Panel panel, String owner) {
			this.protocol = protocol;
			this.panel = panel;
			this.owner = owner;
		}
		
		public Protocol getProtocol() {
			return protocol;
		}
		public void setProtocol(Protocol protocol) {
			this.protocol = protocol;
		}
		public Panel getPanel() {
			return panel;
		}
		public void setPanel(Panel panel) {
			this.panel = panel;
		}
		public String getOwner() {
			return owner;
		}
		public void setOwner(String owner) {
			this.owner = owner;
		}
		
	}
}
