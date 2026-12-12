package com.webShop.tests;

import com.webShop.pages.HomePage;
import com.webShop.pages.registrationlogin.LoginPage;
import data.TestData;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import utils.ConfigReader;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Arrays;

public class TestBase {
    WebDriver driver;
    public Logger logger = LoggerFactory.getLogger(TestBase.class);

    @BeforeMethod
    public void init(){
        logger.info("Environment: " + ConfigReader.getEnv() + ", browser: " + ConfigReader.getBrowser()
                + ", base URL: " + ConfigReader.getBaseUrl());
        driver = createDriver(ConfigReader.getBrowser(), ConfigReader.getBoolean("headless"));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getInt("implicit.wait")));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("page.load.timeout")));
        driver.get(ConfigReader.getBaseUrl());
        driver.manage().window().maximize();

    }

    private WebDriver createDriver(String browser, boolean headless) {
        switch (browser) {
            case "firefox": {
                FirefoxOptions options = new FirefoxOptions();
                if (headless) options.addArguments("-headless");
                return new FirefoxDriver(options);
            }
            case "edge": {
                EdgeOptions options = new EdgeOptions();
                if (headless) options.addArguments("--headless=new");
                return new EdgeDriver(options);
            }
            case "chrome": {
                ChromeOptions options = new ChromeOptions();
                if (headless) options.addArguments("--headless=new", "--window-size=1920,1080");
                return new ChromeDriver(options);
            }
            default:
                throw new IllegalArgumentException("Unsupported browser: " + browser + " (use chrome, firefox or edge)");
        }
    }
    public void loginAsRegisteredUser() {
        HomePage homePage = new HomePage(driver);

        if (!homePage.isLoginLinkPresent()) {
            homePage.clickOnLogOutLinkIfPresent();
        }

        homePage.selectLoginLink();

        new LoginPage(driver)
                .login(TestData.EMAIL, TestData.PASSWORD);
    }

    @BeforeMethod
    public void startTest(Method method, Object[]p){
        logger.info("Start test" + method.getName() + Arrays.asList(p));
    }
    @AfterMethod
    public void stopTest(ITestResult result) {
        if (result.isSuccess()) {
            logger.info("PASSED" + result.getMethod().getMethodName());
        } else {
            logger.error("FAILED" + result.getMethod().getMethodName() + "Screenshot path: " + takeScreenShot() );
        }
        logger.info("Stop test");
        logger.info("********************************************************");

    }

public String takeScreenShot() {
    File tmp = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
    File screenshot = new File("screenshots/screen-" + System.currentTimeMillis() + ".png");


    try {
        screenshot.getParentFile().mkdirs();
        Files.copy(tmp.toPath(), screenshot.toPath());
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
    return screenshot.getAbsolutePath();

 }
    @AfterMethod(enabled = false)
    public void stop(){
        driver.quit();



    }
}

