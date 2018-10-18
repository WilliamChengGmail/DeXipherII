package tirc.ma.dexipher_model.test_data;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

import javax.annotation.Resource;
import org.springframework.stereotype.Component;
import tirc.authority.Session;
import tirc.ma.dexipher_model.AccountModel;
import tirc.ma.dexipher_model.PiMask;
import tirc.ma.dexipher_model.PiMaskModel;

@Component
public class PiMaskImport implements TestDataCreator {
	@Resource private PiMaskModel piMaskModel ;
	@Resource private AccountModel accountModel ;

	public void create( Session session, String id ) {
	    StringBuilder contentBuilder = new StringBuilder();
	    URI uri = null ;
		try {
			uri = PiMaskModel.class.getClassLoader().getResource(id).toURI();
		} catch (URISyntaxException e1) {
			e1.printStackTrace();
		}
	    try (Stream<String> stream = Files.lines( Paths.get(uri), StandardCharsets.UTF_8))
	    {
	        stream.forEach(s -> contentBuilder.append(s).append("\n"));
	    }
	    catch (IOException e)
	    {
	        e.printStackTrace();
	    }
		String[] lines = contentBuilder.toString().split("[\\n\\r]") ;
		for( String line : lines ) {
			String[] fields = line.split(",") ;
			if ( fields.length != 3 )
				throw new IllegalArgumentException("csv format error");
			PiMask pm = new PiMask() ;
			pm.setMaskGroup( fields[0] );
			pm.setId( fields[1] ) ;
			pm.setBeadCode( fields[2] );
			System.out.println(line + " " + pm.toString() ) ;
			try {
				piMaskModel.create(session,pm);
			} catch (org.springframework.dao.DuplicateKeyException ex) {}
		}
	}

}
