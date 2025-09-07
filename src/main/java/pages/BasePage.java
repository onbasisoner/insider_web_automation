package pages;

import org.json.JSONArray;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class BasePage {

    protected WebDriver driver;
    protected String pageJsonFileName;
    protected WebDriverWait wait;
    private JSONArray elements;
    private static final Logger logger = LoggerFactory.getLogger(BasePage.class);

    public BasePage(WebDriver driver, String pageJsonFileName) {
        this.driver = driver;
        this.pageJsonFileName = pageJsonFileName;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        loadElements(pageJsonFileName);
    }


    private void loadElements(String jsonFileName) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(jsonFileName))
        {
            if (is == null) {
                throw new RuntimeException("Resource file not found: " + jsonFileName);
            }
            String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            elements = new JSONArray(content);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load element JSON from resource: " + jsonFileName);
        }
    }


    private By getBy(String key) {
        for (int i = 0; i < elements.length(); i++) {
            JSONObject elem = elements.getJSONObject(i);
            if (elem.getString("key").equals(key)) {
                String type = elem.getString("type");
                String value = elem.getString("value");
                switch (type.toLowerCase()) {
                    case "id":
                        return By.id(value);
                    case "classname":
                        return By.className(value);
                    case "xpath":
                        return By.xpath(value);
                    case "css":
                        return By.cssSelector(value);
                    default:
                        throw new RuntimeException("Locator type not supported: " + type);
                }
            }
        }
        throw new RuntimeException("Element key not found in JSON: " + key);
    }



    public void click(String elementKey) {
        try {
            WebElement element = driver.findElement(getBy(elementKey));
            element.click();
            logger.info("Clicked on element: {}", elementKey);
        } catch (Exception e) {
            logger.error("Failed to click on element '{}': {}", elementKey, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public void hoverElement(String elementKey){
        try {
            WebElement element = driver.findElement(getBy(elementKey));
            Actions actions = new Actions(driver);
            actions.moveToElement(element).perform();
        } catch (Exception e)
        {
            logger.error("Failed to find an element '{}': {}", elementKey, e.getMessage());
            throw new RuntimeException(e);
        }
    }


    public void fill(String elementKey, String text) {
        try {
            WebElement element = driver.findElement(getBy(elementKey));
            element.clear();
            element.sendKeys(text);
            logger.info("Filled element '{}' with text: {}", elementKey, text);
        } catch (Exception e) {
            logger.error("Failed to fill element '{}': {}", elementKey, e.getMessage());
            throw new RuntimeException(e);
        }
    }



    public void waitForElementVisible(String key, int timeoutSeconds) {
        try {
            WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            By locator = getBy(key);
            customWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            logger.info("Element '{}' is visible within {} seconds", key, timeoutSeconds);
        } catch (Exception e) {
            logger.error("Element '{}' not visible within {} seconds: {}", key, timeoutSeconds, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public void selectFromComboBox(String key, String option, int timeoutSeconds){

       try {
           WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));

           WebElement comboBox = wait.until(ExpectedConditions.elementToBeClickable(getBy(key)));
           comboBox.click();
           logger.info("Clicked on combobox '{}'", key);

           By optionLocator = By.xpath("//li[contains(@class,'select2-results__option') and normalize-space(text())='" + option + "']");
           WebElement optionElement = wait.until(ExpectedConditions.elementToBeClickable(optionLocator));
           optionElement.click();
           logger.info("Selected option '{}' from combobox '{}'", option, key);
       }catch (Exception e)
       {
           logger.error("Failed to select option '{}' from combobox '{}': {}", option, key, e.getMessage());
           throw new RuntimeException(e);
       }

    }

    public String getLocatorValue(String key) {
        try {
            for (int i = 0; i < elements.length(); i++) {
                JSONObject elem = elements.getJSONObject(i);
                if (elem.getString("key").equals(key)) {
                    return elem.getString("value");
                }
            }
            throw new RuntimeException("Element key not found in JSON: " + key);
        } catch (Exception e) {
            logger.error("Error while getting locator value for '{}': {}", key, e.getMessage());
            throw new RuntimeException(e);
        }
    }


    public void clickByXPath(String xpath) {
        try {
            By locator = By.xpath(xpath);
            wait.until(ExpectedConditions.elementToBeClickable(locator));
            driver.findElement(locator).click();
            logger.info("Clicked on element by XPath: {}", xpath);
        } catch (Exception e) {
            logger.error("Failed to click on XPath '{}': {}", xpath, e.getMessage());
            throw new RuntimeException(e);
        }
    }


    public void waitForSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
            logger.info("Waited for {} seconds", seconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Interrupted while waiting for {} seconds: {}", seconds, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public void clearAndFill(String key, String text) {
        try {
            By locator = getBy(key);
            WebElement element = driver.findElement(locator);
            element.clear();
            element.sendKeys(text);
            logger.info("Cleared and filled '{}' with '{}'", key, text);
        } catch (Exception e) {
            logger.error("Failed to clear and fill '{}': {}", key, e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public String getAttribute(String key, String attributeName) {
        try {
            By locator = getBy(key);
            WebElement element = driver.findElement(locator);
            String value = element.getAttribute(attributeName);
            logger.info("Attribute '{}' of element '{}' is '{}'", attributeName, key, value);
            return value;
        } catch (Exception e) {
            logger.error("Failed to get attribute '{}' from '{}': {}", attributeName, key, e.getMessage());
            throw new RuntimeException(e);
        }
    }



}
