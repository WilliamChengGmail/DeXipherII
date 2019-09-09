package tirc.ma.dexipher2;

import java.io.InputStream;
import java.util.Set;

import com.jfoenix.svg.SVGGlyph;
import com.jfoenix.svg.SVGGlyphLoader;

import afester.javafx.svg.SvgLoader;
import javafx.scene.Group;

public class SVGIcons {
	public enum Type {
		Close ("icomoon.svg.close, remove, times"),
		AngleDoubleLeft ("icomoon.svg.angle-double-left"),
		AngleDoubleRight ("icomoon.svg.angle-double-right"),
		ArrowsV ("icomoon.svg.arrow-circle-down"),
		ArrowsH ("icomoon.svg.arrow-circle-right"),
		Circle ("icomoon.svg.circle-o"),
		ArrowRight ("icomoon.svg.caret-right"),
		ArrowLeft ("icomoon.svg.caret-left"),
		ArrowTop ("icomoon.svg.caret-up"),
		ArrowDown ("icomoon.svg.caret-down"),
		Preview ("icomoon.svg.camera"),
		Image   ("icomoon.svg.image"),
		AssayCompleted ("icomoon.svg.circle-o"),
		AssayFinished ("icomoon.svg.check-circle-o"),
		Calculator("icomoon.svg.calculator"),
		Info("icomoon.svg.info-circle"),
		Question("icomoon.svg.question-circle");
		
		String value;
		
		Type(String value) {
			this.value = value;
		}
		public String getValue() {
			return value;
		}
	};
	
	public enum FileSource {
		CAMERA_OFFLINE ("/images/statusbar/camera_offline.svg"),
		CAMERA_ONLINE ("/images/statusbar/camera_online.svg"),
		CAMERA_ERROR ("/images/statusbar/camera_error.svg"),
		
		READER_OFFLINE ("/images/statusbar/reader_offline.svg"),
		READER_ONLINE ("/images/statusbar/reader_online.svg"),
		READER_ERROR ("/images/statusbar/reader_error.svg"),
		
		BR_LED_OFF ("/images/statusbar/brled_offline.svg"),
		BR_LED_ON ("/images/statusbar/brled_online.svg"),
		BR_LED_ERROR ("/images/statusbar/brled_error.svg"),
		
		FLU_LED_OFF ("/images/statusbar/fluled_offline.svg"),
		FLU_LED_ON ("/images/statusbar/fluled_online.svg"),
		FLU_LED_ERROR ("/images/statusbar/fluled_error.svg"),
		
		WELL_DIR_H ("/images/platebar/dir_h.svg"),
		WELL_DIR_H_ENABLE ("/images/platebar/dir_h_enable.svg"),
		
		WELL_DIR_V ("/images/platebar/dir_v.svg"),
		WELL_DIR_V_ENABLE ("/images/platebar/dir_v_enable.svg"),
				
		MENU_NEW_ASSAY ("/images/menu/new_assay.svg"),
		MENU_NEW_ASSAY_ENABLE ("/images/menu/new_assay_enable.svg"),

		MENU_NEW_KIT_ASSAY ("/images/menu/new_kit.svg"),
		MENU_NEW_KIT_ASSAY_ENABLE ("/images/menu/new_kit_enable.svg"),
		
		MENU_ANALYZE ("/images/menu/analyze.svg"),
		MENU_ANALYZE_ENABLE ("/images/menu/analyze_enable.svg"),

		MENU_REPORT ("/images/menu/report.svg"),
		MENU_REPORT_ENABLE ("/images/menu/report_enable.svg"),

		MENU_MODULE ("/images/menu/module.svg"),
		MENU_MODULE_ENABLE ("/images/menu/module_enable.svg"),

		MENU_CALIB ("/images/menu/calib.svg"),
		MENU_CALIB_ENABLE ("/images/menu/calib_enable.svg"),
		
		MENU_SETTING ("/images/menu/setting.svg"),
		MENU_SETTING_ENABLE ("/images/menu/setting_enable.svg"),
		
		MENU_INFO ("/images/menu/info.svg"),
		MENU_INFO_ENABLE ("/images/menu/info_enable.svg"),
		
		MENU_SERVICE ("/images/menu/service.svg"),
		MENU_SERVICE_ENABLE ("/images/menu/service_enable.svg"),
		
		COMMON_ERROR ("/images/common/error.svg");
		
		
				
		String value;
		
		FileSource(String value) {
			this.value = value;
		}
		public String getValue() {
			return value;
		}
	}
	
	private static SVGIcons instance = null; 
	
	private SvgLoader svgLoader = new SvgLoader();
	
	public static SVGIcons getInstance() {
		if (null==instance) {
			instance = new SVGIcons();
		}
		return instance;
	}
	
	private SVGIcons() {
		try {
			SVGGlyphLoader.loadGlyphsFont(
					getClass().getClassLoader().getResourceAsStream("fonts/icomoon.svg"),
					"icomoon.svg");			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public int size() {
		Set<String> glyphs = SVGGlyphLoader.getAllGlyphsIDs();
		return glyphs.size();
	}
	
	public SVGGlyph get(Type type) { 
		try {
			SVGGlyph icon = SVGGlyphLoader.getIcoMoonGlyph(type.getValue());
			return icon;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public SVGGlyph get(String name) { 
		try {
			SVGGlyph icon = SVGGlyphLoader.getIcoMoonGlyph(name);
			return icon;
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public Group get(FileSource type) {
        InputStream is = getClass().getResourceAsStream(type.getValue());
        Group svgImage = svgLoader.loadSvg(is);
        return svgImage;
	}
	
}
