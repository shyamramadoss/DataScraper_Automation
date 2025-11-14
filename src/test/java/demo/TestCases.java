package demo;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.By;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.fasterxml.jackson.databind.ObjectMapper; // For ObjectMapper
import org.testng.Assert;

import java.io.File; 
import java.nio.file.Path; 
import java.nio.file.Files; 

import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

import java.io.File;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
// import io.github.bonigarcia.wdm.WebDriverManager;
import demo.wrappers.Wrappers;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TestCases {
    ChromeDriver driver;

    /*
     * TODO: Write your tests here with testng @Test annotation. 
     * Follow `testCase01` `testCase02`... format or what is provided in instructions
     */

     
    /*
     * Do not change the provided methods unless necessary, they will help in automation and assessment
     */
    @BeforeTest
    public void startBrowser()
    {
        System.setProperty("java.util.logging.config.file", "logging.properties");

        // NOT NEEDED FOR SELENIUM MANAGER
        // WebDriverManager.chromedriver().timeout(30).setup();

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();

        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);
        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY, "build/chromedriver.log"); 

        driver = new ChromeDriver(options);

        driver.manage().window().maximize();
    }

    @Test(description="Hockey Teams: Forms, Searching and Pagination")
    public void testCase01()throws IOException{
        driver.get("https://www.scrapethissite.com/pages/");
        System.out.println("First Case");
        WebElement hockeyElement = driver.findElement(By.xpath("//a[text()='Hockey Teams: Forms, Searching and Pagination']"));
        hockeyElement.click();

        //Full Array List of Data 
        List<Map<String, Object>> allTeamData = new ArrayList<>();
        
        long epochTime = Instant.now().getEpochSecond();
        System.out.println("Scrape Epoch Time: " + epochTime);

    
       for(int i=1; i<=4; i++){
        if (i > 1) {
            // Pagination element using concatenation
            WebElement paginationElement = driver.findElement(By.xpath("//a[normalize-space(text())='"+i+"']"));
            paginationElement.click();
        }

        List<WebElement> listOfteamsElements = driver.findElements(By.xpath("//tr[@class='team' and number(normalize-space(./td[@class='pct text-danger' or @class='pct text-success'])) < 0.40]"));

        for(WebElement list :listOfteamsElements ){
        
        String teamName = list.findElement(By.xpath("./td[@class='name']")).getText().trim();
        String year = list.findElement(By.xpath("./td[@class='year']")).getText().trim();
        String winPercentage = list.findElement(By.xpath("./td[@class='pct text-danger']")).getText().trim();
        System.out.println("Team Name is :"+teamName);
        System.out.println("The Year :"+year);
        System.out.println("Win Percentage is :"+winPercentage);

        Map<String, Object> teamRecord = new HashMap<>();
        teamRecord.put("Epoch Time of Scrape", epochTime);
        teamRecord.put("Team Name", teamName);
        teamRecord.put("Year", year);
        teamRecord.put("Win %", Double.parseDouble(winPercentage));

        // Adding the HashMap to the ArrayList 
            allTeamData.add(teamRecord);
        }
       }
       ObjectMapper mapper = new ObjectMapper();
       File jsonFile = new File("hockey-team-data.json");
       mapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, allTeamData);
    
}

/**
 * @throws IOException
 */
@Test(description="Oscar Winning Films")
public void testCase02()throws IOException{
        driver.get("https://www.scrapethissite.com/pages/");
        System.out.println("First Case");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        

        WebElement oscarElement = driver.findElement(By.xpath("//a[text()='Oscar Winning Films: AJAX and Javascript']"));
        oscarElement.click();
       

        By locatorYears = By.xpath("//a[@href='#']");
        wait.until(ExpectedConditions.elementToBeClickable(locatorYears));
        List<WebElement> listedYearElements = driver.findElements(locatorYears);

        //Full Array List of Data 
        List<Map<String, Object>> allMovieData = new ArrayList<>();

        //Epoch Data
        long epochTime = Instant.now().getEpochSecond();
        System.out.println("Scrape Epoch Time: " + epochTime);

        
        int sizeOfElements = listedYearElements.size();

        for(int i =1; i<=sizeOfElements; i++){

            WebElement listedYearElement = driver.findElement(By.xpath("//a[@href='#']["+i+"]"));

            while(listedYearElement.isDisplayed()){
                String year = listedYearElement.getText();
                listedYearElement.click();
                for(int j=1; j<=5; j++){ 
                By parentRowLocator=By.xpath("//tbody//tr[@class='film']["+j+"]");
                WebElement parentRowElement = wait.until(ExpectedConditions.elementToBeClickable(parentRowLocator));
                
                Boolean isWinner = false; 

                // Setting isWinner to true ONLY for the first iteration (j=1)
                if (j == 1) {
                    isWinner = true;
                }

                String movieName= parentRowElement.findElement(By.xpath("./td[@class='film-title']")).getText();
                String nomineeCount = parentRowElement.findElement(By.xpath("./td[@class='film-nominations']")).getText();
                String awardCount = parentRowElement.findElement(By.xpath("./td[@class='film-awards']")).getText();
                System.out.println("The year is " +year+ " stated below ");
                System.out.println("The Winner Flag is Displayed :"+isWinner);
                System.out.println("Movie Title Is :"+movieName);
                System.out.println("Nominee is :"+nomineeCount); 
                System.out.println("Award Count :"+awardCount);

                Map<String, Object> filmRecord = new LinkedHashMap<>(); // LinkedHashMap ensures order
            
           
            filmRecord.put("Epoch Time of Scrape", epochTime);
            filmRecord.put("Year", year); 
            filmRecord.put("Title", movieName); 
            filmRecord.put("Nomination", nomineeCount); 
            filmRecord.put("Awards", awardCount); 
            filmRecord.put("isWinner", isWinner); 
            
            allMovieData.add(filmRecord);
                }
                driver.navigate().back();
                break;
            }


            //paste the object maper here
        ObjectMapper mapper = new ObjectMapper();
        String fileName = "oscar-winner-data.json";
        Path outputDirPath = Paths.get(System.getProperty("user.dir"), "output");
        Path outputFilePath = outputDirPath.resolve(fileName);

        // Ensure the 'output' directory exists
        Files.createDirectories(outputDirPath); 
        
        // Create the File object for writing
        File jsonFile = outputFilePath.toFile();
        
        // Write the data to the file
        mapper.writerWithDefaultPrettyPrinter().writeValue(jsonFile, allMovieData);
        System.out.println("\nJSON file saved to: " + jsonFile.getAbsolutePath());

        Assert.assertTrue(jsonFile.exists(), "Assertion Failed: The JSON file is NOT present at: " + jsonFile.getAbsolutePath());
        Assert.assertTrue(jsonFile.length() > 50,  "Assertion Failed: The JSON file is either empty or contains minimal data.");
        
        System.out.println("Test Case 02 completed successfully. File assertions passed.");

        
        }
        
}

    @AfterTest
    public void endTest(){
    if (driver != null) {
    driver.close(); 
    driver.quit(); 
}
}
}
        
