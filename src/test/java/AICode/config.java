package AICode;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;


public class config {

	public static String getApiKey() {
		
		try
		{
		Properties prop = new Properties();
		prop.load(new FileInputStream(System.getProperty("user.dir") + "\\src\\main\\java\\config.Properties"));
		return prop.getProperty("OPENAI_API_KEY");
		}
		catch (IOException e)
		{
			throw new RuntimeException("Failed to read API Key from config file", e);
		}
	}

}
