package tirc.ma.dexipher_server;


import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.security.KeyStore;

import javax.net.ssl.HandshakeCompletedEvent;
import javax.net.ssl.HandshakeCompletedListener;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;

public class SSLTest {
	
	private static boolean bExit = false;
	private static String keystoreFilePath = "d:/kclient.keystore";
	private static String keystroePassworld = "123456";
	private static String tkeystoreFilePath = "d:/tclient.keystore";
	private static String tkeystroePassworld = "123456";
	
	public static void test() throws Exception{
		KeyStore ks = KeyStore.getInstance("JKS");
		ks.load(new FileInputStream(keystoreFilePath), keystroePassworld.toCharArray());
		
		KeyStore tks = KeyStore.getInstance("JKS");
		tks.load(new FileInputStream(tkeystoreFilePath), tkeystroePassworld.toCharArray());

		KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
		kmf.init(ks, keystroePassworld.toCharArray());

		TrustManagerFactory tmf = TrustManagerFactory.getInstance("SunX509"); 
		tmf.init(tks);

		SSLContext sc = SSLContext.getInstance("TLS"); 
		TrustManager[] trustManagers = tmf.getTrustManagers(); 
		sc.init(kmf.getKeyManagers(), trustManagers, null); 

		SSLSocketFactory ssf = sc.getSocketFactory(); 
		SSLSocket socket = (SSLSocket) ssf.createSocket("localhost", 443);
		socket.addHandshakeCompletedListener(new HandshakeCompletedListener() {

            @Override
            public void handshakeCompleted(HandshakeCompletedEvent event) {
                System.out.println("completed");
                bExit = true;

            }
        });
		socket.startHandshake();
		
		System.out.println("after startHandshake");
		
		PrintWriter out = new PrintWriter(
                new BufferedWriter(
                new OutputStreamWriter(
                socket.getOutputStream())));
		
		out.println("GET / HTTP/1.0");
		out.println();
		out.flush();
		
		System.out.println("=============================");
		/*
		* Make sure there were no surprises
		*/
		if (out.checkError())
			System.out.println("SSLSocketClient:  java.io.PrintWriter error");
		
		/* read response */
		BufferedReader in = new BufferedReader(
		                  new InputStreamReader(
		                  socket.getInputStream()));
		
		String inputLine;
		while ((inputLine = in.readLine()) != null)
			System.out.println(inputLine);
		
		in.close();
		out.close();
		socket.close();
		
		System.out.println("end of test");
	}
	
	
//	public static void main(String[] args) {
//		//顯示ssl相關debug資訊
//		System.setProperty("javax.net.debug", "ssl:record");
//		//System.setProperty("javax.net.debug", "ssl:handshake");
//		//System.setProperty("javax.net.debug", "all");
//		try{
//			test();
//		}catch(Exception e){
//			e.printStackTrace();
//		}
//		
//		while(!bExit){
//			try {
//				Thread.sleep(1000);
//			} catch (InterruptedException e) {
//				e.printStackTrace();
//			}
//		}
//    }
}
