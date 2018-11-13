package tirc.ma.dexipher2;

/**
 * Copyright (c) 2016 sothawo
 *
 * http://www.sothawo.com
 */
import javafx.beans.binding.Bindings;
import javafx.beans.binding.StringBinding;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import tirc.ma.dexipher_config.AbstractSettings;
import tirc.ma.dexipher_crypto.CryptoEnabled;
import tirc.ma.dexipher_crypto.CryptoUtil;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.net.URLConnection;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;
import java.util.concurrent.Callable;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
/**
 * I18N utility class..
 *
 * @author P.J. Meisch (pj.meisch@sothawo.com).
 */
@CryptoEnabled(false)
public final class I18N {
	private static boolean ENCRYPT_ENABLE = false;
	private static String ENCRYPT_EXT_NAME = "d2x";
	
	private static final Logger logger = LoggerFactory.getLogger(I18N.class);
	
    /** the current selected Locale. */
    private static final ObjectProperty<Locale> locale;
    
    private static String bundleBaseName = "lang";
    private static File bundleDir = new File(System.getProperty("user.dir"), "locale");
    private static ClassLoader bundleLoader;
    private static Properties langDisplayNameProp = new Properties();
    private static List<Locale> supportedLocales = null;  
    
    static {
    	
    	CryptoEnabled cryptoEnabled = I18N.class.getAnnotation(CryptoEnabled.class);
    	if (null!=cryptoEnabled) {
    		ENCRYPT_ENABLE = cryptoEnabled.value();
    	} else {
    		ENCRYPT_ENABLE = false;
    	}
    	
    	try { 
    		File file = new File(bundleDir, "language.properties");
    		langDisplayNameProp.load(new FileInputStream(file));
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    	
        locale = new SimpleObjectProperty<>(getDefaultLocale());
        locale.addListener((observable, oldValue, newValue) -> {
        	Locale.setDefault(newValue);
        });

        try {    	
    		URL[] urls = { bundleDir.toURI().toURL() };
    		bundleLoader = new URLClassLoader(urls);
    	} catch (Exception e) {
    		e.printStackTrace();
    	}
    }
     
    /**
     * get the supported Locales.
     *
     * @return List of Locale objects.
     */
    public static List<Locale> getSupportedLocales() {
    	if (null != supportedLocales) return supportedLocales;
    	
    	supportedLocales = new ArrayList<>();

    	logger.debug("search installed LangPacks in {}", bundleDir);
    	logger.info("langpack encrypt:{}", ENCRYPT_ENABLE);

    	for (File file: bundleDir.listFiles()) {
    		
    		String ext_name = ".properties";
    		if (ENCRYPT_ENABLE) ext_name = "." + ENCRYPT_EXT_NAME; 
    		
    		String filename = file.getName();
    		if (filename.startsWith("lang_") && filename.endsWith(ext_name)) {
	    		int beginIndex = "lang_".length();
	    		int endIndex = filename.indexOf(ext_name);
	    		String langName = filename.substring(beginIndex, endIndex);
	    		String[] localeParam = langName.split("_");
	    		Locale supportedLocale = null ;
	    		switch(localeParam.length){
	    		case 1:
	    			supportedLocale = new Locale(localeParam[0]);
	    			break;
	    		case 2:
	    			supportedLocale = new Locale(localeParam[0],localeParam[1]);
	    			break;
	    		case 3:
	    			supportedLocale = new Locale(localeParam[0],localeParam[1],localeParam[2]);
	    			break;
	    		}
	    		
	    		if (null != supportedLocale) {
	    			logger.info("find LangPack :"+supportedLocale.toString()+", "+getDisplayLaguage(supportedLocale));
	    			supportedLocales.add(supportedLocale);
	    		}
	    	}
    	}
    	return supportedLocales;
    }
    
    public static String getDisplayLaguage(Locale locale) {
    	String displayName = locale.getDisplayLanguage(Locale.ENGLISH);	
    	String preferName = langDisplayNameProp.getProperty(locale.toString());
    	if (null!=preferName) displayName = preferName;
    	return displayName;
    }

    public static Locale findSupportedLocaleFromTag(String langTag) {
	    if (null != langTag) {
	    	for (int i=0; i<supportedLocales.size(); i++) {
		    	Locale locale = supportedLocales.get(i);
		    	if (0==locale.toString().compareTo(langTag)) return locale;
		    }
	    }
    	return null;
    }

    
    /**
     * get the default locale. This is the systems default if contained in the supported locales, english otherwise.
     *
     * @return
     */
    public static Locale getDefaultLocale() {
        Locale sysDefault = Locale.getDefault();
        return getSupportedLocales().contains(sysDefault) ? sysDefault : Locale.ENGLISH;
    }
    public static Locale getLocale() {
        return locale.get();
    }
    public static void setLocale(Locale locale) {
        localeProperty().set(locale);
        //Locale.setDefault(locale);
    }
    public static ObjectProperty<Locale> localeProperty() {
        return locale;
    }
    /**
     * gets the string with the given key from the resource bundle for the current locale and uses it as first argument
     * to MessageFormat.format, passing in the optional args and returning the result.
     *
     * @param key
     *         message key
     * @param args
     *         optional arguments for the message
     * @return localized formatted string
     */
    public static String get(final String key, final Object... args) {
        //ResourceBundle bundle = ResourceBundle.getBundle(bundleBaseName, getLocale());
    	
    	ResourceBundle bundle = null;
    	if (!ENCRYPT_ENABLE) {
    		bundle = ResourceBundle.getBundle(bundleBaseName, getLocale(), bundleLoader);
    	} else {    		
    		bundle = ResourceBundle.getBundle(bundleBaseName, getLocale(), bundleLoader, getEncryptBundleControl());
    	}
    	String result = "";
    	try {
    		result = MessageFormat.format(bundle.getString(key), args);
    	} catch (Exception e) { 
    		logger.error("lang({}) key({}) is empty", getLocale().toString(), key);    		
    		bundle = ResourceBundle.getBundle(bundleBaseName, Locale.ENGLISH, bundleLoader);
    		result = MessageFormat.format(bundle.getString(key), args);
    	}
        return result;
    }
    
    private static ResourceBundle.Control getEncryptBundleControl() {
    	return new ResourceBundle.Control() {
	         public List<String> getFormats(String baseName) {
	             if (baseName == null)
	                 throw new NullPointerException();
	             return Arrays.asList(ENCRYPT_EXT_NAME);
	         }
	         public ResourceBundle newBundle(String baseName,
	                                         Locale locale,
	                                         String format,
	                                         ClassLoader loader,
	                                         boolean reload)
	                          throws IllegalAccessException,
	                                 InstantiationException,
	                                 IOException {
	             if (baseName == null || locale == null || format == null || loader == null)
	                 throw new NullPointerException();
	             
	             ResourceBundle bundle = null;
	             
	             if (format.equals(ENCRYPT_EXT_NAME)) {
	                 String bundleName = toBundleName(baseName, locale);
	                 String resourceName = toResourceName(bundleName, format);
	                 
	                 InputStream stream = null;
	                 if (reload) {
	                     URL url = loader.getResource(resourceName);
	                     if (url != null) {
	                         URLConnection connection = url.openConnection();
	                         if (connection != null) {
	                             // Disable caches to get fresh data for
	                             // reloading.
	                             connection.setUseCaches(false);
	                             stream = connection.getInputStream();
	                         }
	                     }
	                 } else {
	                     stream = loader.getResourceAsStream(resourceName);
	                 }
	                 if (stream != null) {
	         			String enc_msg = IOUtils.toString(stream);
	        			String msg = CryptoUtil.decrypt(enc_msg);
	        			InputStream is = IOUtils.toInputStream(msg);	        			
	                    BufferedInputStream bis = new BufferedInputStream(is);
	                    bundle = new PropertyResourceBundle(bis);	                     
	                    bis.close();
	                 }
	             }
	             return bundle;	   
	         }
    	};
    }
    
    /**
     * creates a String binding to a localized String for the given message bundle key
     *
     * @param key
     *         key
     * @return String binding
     */
    public static StringBinding createStringBinding(final String key, Object... args) {
        return Bindings.createStringBinding(() -> get(key, args), locale);
    }
    /**
     * creates a String Binding to a localized String that is computed by calling the given func
     *
     * @param func
     *         function called on every change
     * @return StringBinding
     */
    public static StringBinding createStringBinding(Callable<String> func) {
        return Bindings.createStringBinding(func, locale);
    }
    /**
     * creates a bound Label whose value is computed on language change.
     *
     * @param func
     *         the function to compute the value
     * @return Label
     */
    public static Label labelForValue(Callable<String> func) {
        Label label = new Label();
        label.textProperty().bind(createStringBinding(func));
        return label;
    }
    /**
     * creates a bound Button for the given resourcebundle key
     *
     * @param key
     *         ResourceBundle key
     * @param args
     *         optional arguments for the message
     * @return Button
     */
    public static Button buttonForKey(final String key, final Object... args) {
        Button button = new Button();
        button.textProperty().bind(createStringBinding(key, args));
        return button;
    }
    /**
     * creates a bound Tooltip for the given resourcebundle key
     *
     * @param key
     *         ResourceBundle key
     * @param args
     *         optional arguments for the message
     * @return Label
     */
    public static Tooltip tooltipForKey(final String key, final Object... args) {
        Tooltip tooltip = new Tooltip();
        tooltip.textProperty().bind(createStringBinding(key, args));
        return tooltip;
    }
    
}