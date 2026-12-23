package AICode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GenerateTestFromStory {

	public static void main(String[] args) {

		String userStory = "As a registered user, I want to log in to the website with valid credentials so that I can access my dashboard"
				        + " Acceptance Criteria:\n" +
				        "- Navigate to https://www.dell.com/en-au/outlet/customer/account/login/\n" +
				        "- Verify the Page Title\n" +
				        "- Enter valid username and password\n" +
				        "- Verify successful login by checking dashboard visibility or Page Title\n";
		
				           
		
		try {
			System.out.println("Sending user story to AI...");
			String generatedCode = OpenAIClientWrapper.generateCodeFromStory(userStory);
			System.out.println("\nAI Generated Test Code:\n");
			// System.out.println(generatedCode);

			// build timestamped filename and save
			String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
     		String fileName = "generated-tests/AI_GeneratedTest_" + ts + ".java";
			OpenAIClientWrapper.saveToFile(generatedCode, fileName);
			System.out.println("\nSaved generated File: " + fileName);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
