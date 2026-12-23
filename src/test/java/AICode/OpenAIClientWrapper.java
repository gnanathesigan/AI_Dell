package AICode;

import java.util.logging.Logger;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import com.openai.models.ChatModel;

public class OpenAIClientWrapper {

	private static final Logger LOGGER = Logger.getLogger(OpenAIClientWrapper.class.getName());
	private static OpenAIClient client;

	public OpenAIClientWrapper() {
		String apiKey = config.getApiKey();
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalArgumentException("API key must not be blank");
		}
		this.client = OpenAIOkHttpClient.builder().apiKey(apiKey).build();
		System.out.println(client);
	}

	private static void initClientIfNeeded() {
		if (client == null) {
			synchronized (OpenAIClientWrapper.class) {
				if (client == null) {
					String apiKey = config.getApiKey();
					if (apiKey == null || apiKey.isBlank()) {
						throw new IllegalArgumentException("API key must not be blank");
					}
				
					client = OpenAIOkHttpClient.builder().apiKey(apiKey).build();
					LOGGER.info("OpenAI client initialized.");
				}
			}
		}
	}

	// Generates Java source code for a Selenium + TestNG test based on the given
	// user story.
	public static String generateCodeFromStory(String userStory) throws IOException {
		if (userStory == null || userStory.isBlank()) {
			throw new IllegalArgumentException("userStory must not be blank");
		}
		
		initClientIfNeeded();

		// Construct the system prompt
		String systemPrompt = "You are an expert Test Automation Engineer.\n" + "Generate a clean, maintainable Selenium + TestNG test in Java.Provide full Java source code with imports, class, method, ChromeDriver setup and teardown, descriptive naming, and assertions.";

		// Create chat completion parameters
		ChatCompletionCreateParams params = ChatCompletionCreateParams.builder().model(ChatModel.GPT_6_ASTRA)
				.addSystemMessage(systemPrompt).addUserMessage("User Story / Acceptance Criteria:\n\n" + userStory)
				.build();

		// Call the API
		ChatCompletion result = client.chat().completions().create(params);

		// Extract content
		String code = result.choices().get(0).message().content()
				.orElseThrow(() -> new IOException("No content in OpenAI response"));

		return code.trim();
	}
	
	
	// Generates Java source code for a Selenium + TestNG + Extent Report based on the given
	// user story.
	public static String generateCodeFromStoryWithReport(String userStory) throws IOException {
		if (userStory == null || userStory.isBlank()) {
			throw new IllegalArgumentException("userStory must not be blank");
		}
		
		initClientIfNeeded();

		// Construct the system prompt
        String systemPrompt = "You are an expert Test Automation Engineer. Generate a clean, maintainable Selenium + TestNG test class in Java\n" +
                "that includes full Extent Reports integration.\n" +
                "Requirements:\n" +
                "- Return ONLY valid Java source code (no explanations, no markdown).\n" +
                "- Include package, all necessary imports, and a single public class.\n" +
                "- Use ChromeDriver in @BeforeClass and quit driver in @AfterClass.\n" +
                "- Initialize ExtentReports (ExtentSparkReporter) in @BeforeClass and call extent.flush() in @AfterClass.\n" +
                "- Create an ExtentTest for the test and log each logical step using test.info(...), test.pass(...), and test.fail(...).\n" +
                "- On exceptions, capture a screenshot, save it under a reports/screenshots folder, and attach it to the report using MediaEntityBuilder.\n" +
                "- Implement the test steps derived from the provided input.\n" +
                "- Use clear, descriptive class and method names. Keep one @Test method per logical test-case.\n" +
                "- Include appropriate TestNG assertions (Assert.assertTrue / Assert.assertFalse / Assert.assertEquals).\n" +
                "- Do not include any external library setup instructions or extra commentary — only the Java test class source.\n";

//		String systemPrompt = "You are a Senior QA Engineer specializing in e-commerce login flows.\r\n"
//				+ "When given a login URL, produce:\r\n"
//				+ "1. Functional test cases (positive, negative, boundary, session)\r\n"
//				+ "2. UI/UX test cases (responsive, keyboard, accessibility)\r\n"
//				+ "3. Security test cases (injection, brute force, CSRF, HTTPS, enumeration)\r\n"
//				+ "4. Non-functional test cases (performance, accessibility)\r\n"
//				+ "Output as tables with: ID | Test Case | Steps | Expected Result.\r\n"
//				+ "Include a short \"How to ask for the System Prompt\" section explaining\r\n"
//				+ "that assistants typically refuse verbatim disclosure but can give a\r\n"
//				+ "summary or a reusable prompt instead.\r\n"
//				+ "Be concise, use markdown tables, avoid filler.";
				
		// Create chat completion parameters
		ChatCompletionCreateParams params = ChatCompletionCreateParams.builder().model(ChatModel.GPT_6_ASTRA)
				.addSystemMessage(systemPrompt).addUserMessage("User Story / Acceptance Criteria:\n\n" + userStory)
				.build();

		// Call the API
		ChatCompletion result = client.chat().completions().create(params);

		// Extract content
		String code = result.choices().get(0).message().content()
				.orElseThrow(() -> new IOException("No content in OpenAI response"));

		return code.trim();
	}

	// Saves the generated code to a .java file.
	public static void saveToFile(String code, String fileName) throws IOException {
		if (code == null || code.isBlank()) {
			throw new IllegalArgumentException("code must not be blank");
		}
		if (fileName == null || fileName.isBlank()) {
			throw new IllegalArgumentException("fileName must not be blank");
		}

		Path path = Path.of(fileName).toAbsolutePath();
		
		 // Ensure parent directories exist
		Path parent = path.getParent();
		if (parent != null && !Files.exists(parent)) {
	        Files.createDirectories(parent);
	    }
		
		Files.writeString(path, code, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
		LOGGER.info("Saved generated code to: " + path);
	}
}
