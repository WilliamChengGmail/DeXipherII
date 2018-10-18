package tirc.ma.dexipher_crypto;

import java.io.IOException;

public class CryptoTool 
{

	public static void main( String[] args ) throws IOException
    {
    	String method;
    	String src;
    	String dest;
    	
    	if (3 != args.length) {
    		System.out.println("CryptoTool [method] [src_file] [dest_file]");
    		System.out.println("[method]: e or d (e for encrypt,  d for decrypt)");
    		return;
    	}
    	
    	method = args[0];
    	src = args[1];
    	dest = args[2];
    	    	
    	//System.out.println(method+","+src+","+dest);
    	
    	switch (method.toUpperCase()) {
    	case "E":
    		CryptoUtil.encryptFile(src, dest);
    		break;
    	case "D":
    		CryptoUtil.decryptFile(src, dest);
    		break;
    	default:
    		System.out.println("Unsupported method: "+method);
    		break;
    	}
    	
    }

}
