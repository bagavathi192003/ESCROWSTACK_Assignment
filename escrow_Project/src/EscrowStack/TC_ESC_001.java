package EscrowStack;

import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TC_ESC_001 {

    public static void main(String[] args) throws Exception {

        WebDriver driver = new ChromeDriver();
        driver.manage().window().maximize();

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        TakesScreenshot ts = (TakesScreenshot) driver;

        driver.get("https://www.flipkart.com/");
        Thread.sleep(2000);

        // Close Login PoPup if exists
        try {
            WebElement closeLogin = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//button[contains(text(),'✕')]")));
            closeLogin.click();
        } catch (Exception e) {
            System.out.println("No login popup displayed.");
        }

        // Search
        WebElement searchBar = wait.until(ExpectedConditions.elementToBeClickable(By.name("q")));
        searchBar.sendKeys("Bluetooth Speakers");
        WebElement searchBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@title='Search for Products, Brands and More']")));
        searchBtn.click();
        Thread.sleep(2000);

        // Scroll to Brand → boAt
        WebElement brand = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[text()='Brand']")));
        js.executeScript("arguments[0].scrollIntoView(true);", brand);
        Thread.sleep(500);
        js.executeScript("arguments[0].click();", brand);

        WebElement boAt = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[text()='boAt']")));
        js.executeScript("arguments[0].click();", boAt);
        Thread.sleep(1000);

        // Filter 4★ & above
        WebElement ratingFilter = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[text()='Customer Ratings']/following::div[contains(text(),'4★ & above')]")));
        js.executeScript("arguments[0].click();", ratingFilter);
        Thread.sleep(1000);

        // Sort Price: Low to High
        WebElement sortLow = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(text(),'Price -- Low to High')]")));
        js.executeScript("arguments[0].scrollIntoView(true);", sortLow);
        Thread.sleep(500);
        js.executeScript("arguments[0].click();", sortLow);
        Thread.sleep(2000);

        // Click first product
        WebElement firstProduct = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.xpath("(//img[@loading='eager'])[1]")));
        js.executeScript("arguments[0].scrollIntoView(true);", firstProduct);
        Thread.sleep(500);
        js.executeScript("arguments[0].click();", firstProduct);

        // Switch to new tab
        String parent = driver.getWindowHandle();
        Set<String> windows = driver.getWindowHandles();
        for (String w : windows) {
            if (!w.equals(parent)) {
                driver.switchTo().window(w);
                break;
            }
        }

        // Check available offers
        try {
            WebElement availability = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//div[text()='Available offers']")));
            List<WebElement> offerList = driver.findElements(
                    By.xpath("//div[text()='Available offers']/following::li"));
            System.out.println("Available Offers:");
            for (WebElement offer : offerList) {
                System.out.println("- " + offer.getText());
            }
        } catch (Exception e) {
            System.out.println("No Available Offers section found.");
        }

        // Ensure screenshots folder exists
        File folder = new File("./screenshots");
        if (!folder.exists()) folder.mkdir();

        // Check Add to Cart
        try {
            WebElement addToCartBtn = wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//button[contains(text(),'Add to cart') or contains(text(),'ADD TO CART')]")));
            if (addToCartBtn.isEnabled()) {
                js.executeScript("arguments[0].click();", addToCartBtn);
                System.out.println("Product added to cart.");
                Thread.sleep(2000);

                // Navigate to cart page
                driver.get("https://www.flipkart.com/viewcart?otracker=cart");

                // Take screenshot
                File temp = ts.getScreenshotAs(OutputType.FILE);
                File src = new File("./screenshot/cart_result1.png");
                FileHandler.copy(temp, src);
                System.out.println("Screenshot saved as cart_result.png");

            } else {
                System.out.println("Add to Cart button is disabled. Product unavailable.");
                File temp = ts.getScreenshotAs(OutputType.FILE);
                File src = new File("./screenshot/result1.png");
                FileHandler.copy(temp, src);
            }
        } catch (Exception e) {
            System.out.println("Add to Cart button not found. Product unavailable.");
            File temp = ts.getScreenshotAs(OutputType.FILE);
            File src = new File("./screenshot/result1.png");
            FileHandler.copy(temp, src);
        }

        Thread.sleep(2000);
        driver.quit();
    }


}


