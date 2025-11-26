
package com.lukasz.ui.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import io.github.bonigarcia.wdm.WebDriverManager;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;

public class DriverManager {
    private static DriverManager instance;
    private static final ThreadLocal<WebDriver> driverThreadLocal = new ThreadLocal<>();

    private DriverManager() {
    }

    public static DriverManager getInstance() {
        if (instance == null) {
            instance = new DriverManager();
        }
        return instance;
    }

    public void setDriver(String browser) {
        try {
            URL hubUrl = URI.create("http://100.84.220.184:4444").toURL();
            WebDriver driver = switch (browser.toLowerCase()) {
                case "chrome" -> {
                    WebDriverManager.chromedriver().setup();
                    yield new RemoteWebDriver(hubUrl, new ChromeOptions());
                }
                case "firefox" -> {
                    WebDriverManager.firefoxdriver().setup();
                    yield new RemoteWebDriver(hubUrl, new FirefoxOptions());
                }
                default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
            };
            driverThreadLocal.set(driver);
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Hub URL", e);
        }
    }

    public WebDriver getDriver() {
        return driverThreadLocal.get();
    }

    public void quitDriver() {
        if (driverThreadLocal.get() != null) {
            driverThreadLocal.get().quit();
            driverThreadLocal.remove();
        }
    }
}