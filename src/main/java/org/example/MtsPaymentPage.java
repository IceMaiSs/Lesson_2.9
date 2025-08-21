package org.example;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class MtsPaymentPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    private By cookieAccept = By.xpath("//button[contains(., 'Принять') or contains(., 'Согласен')]");

    private By menuButton = By.xpath("//button[contains(@class, 'menu') or contains(@class, 'burger')]");
    private By servicesMenu = By.xpath("//a[contains(., 'Услуги') or contains(., 'Сервисы')]");
    private By paymentMenu = By.xpath("//a[contains(., 'Оплата') or contains(., 'Пополнение')]");

    private By paymentLinks = By.xpath("//a[contains(@href, 'pay') or contains(@href, 'payment') or contains(@href, 'oplata')]");

    private By phoneInput = By.xpath("//input[@type='tel' or @name='phone' or contains(@id, 'phone')]");
    private By amountInput = By.xpath("//input[@type='number' or @name='amount' or contains(@id, 'amount')]");
    private By continueButton = By.xpath("//button[contains(., 'Продолжить') or contains(., 'Оплатить') or contains(., 'Далее')]");

    public MtsPaymentPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.js = (JavascriptExecutor) driver;
    }

    public void acceptCookies() {
        try {
            WebElement acceptButton = wait.until(ExpectedConditions.elementToBeClickable(cookieAccept));
            js.executeScript("arguments[0].click();", acceptButton);
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println("Cookie banner not found: " + e.getMessage());
        }
    }

    public void closeOverlays() {
        try {
            List<WebElement> overlays = driver.findElements(By.xpath("//div[contains(@class, 'overlay') or contains(@class, 'modal')]"));
            if (!overlays.isEmpty()) {
                js.executeScript("arguments[0].style.display = 'none';", overlays.get(0));
            }
        } catch (Exception e) {
            System.out.println("No overlays found: " + e.getMessage());
        }
    }

    private void clickWithJS(By locator) {
        try {
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
            js.executeScript("arguments[0].click();", element);
            Thread.sleep(2000);
        } catch (Exception e) {
            System.out.println("Element not clickable: " + e.getMessage());
        }
    }

    public void navigateToPaymentViaMenu() {
        try {
            clickWithJS(menuButton);
            Thread.sleep(1000);

            clickWithJS(servicesMenu);
            Thread.sleep(1000);

            clickWithJS(paymentMenu);
            Thread.sleep(3000);

        } catch (Exception e) {
            System.out.println("Menu navigation failed: " + e.getMessage());
            directNavigationToPayment();
        }
    }

    public void directNavigationToPayment() {
        try {
            driver.get("https://pay.mts.by");
            Thread.sleep(3000);
        } catch (Exception e) {
            System.out.println("Direct navigation failed: " + e.getMessage());
        }
    }

    public boolean isOnPaymentPage() {
        String currentUrl = driver.getCurrentUrl().toLowerCase();
        String pageTitle = driver.getTitle().toLowerCase();
        String pageSource = driver.getPageSource().toLowerCase();

        return currentUrl.contains("pay") ||
                currentUrl.contains("oplata") ||
                currentUrl.contains("payment") ||
                pageTitle.contains("оплат") ||
                pageTitle.contains("пополнен") ||
                pageSource.contains("телефон") ||
                pageSource.contains("номер");
    }

    public boolean fillPaymentForm(String phone, String amount) {
        try {
            if (!isOnPaymentPage()) {
                directNavigationToPayment();
            }

            Thread.sleep(3000);

            List<WebElement> phoneFields = driver.findElements(phoneInput);
            if (!phoneFields.isEmpty()) {
                WebElement phoneField = phoneFields.get(0);
                phoneField.clear();
                phoneField.sendKeys(phone);
                Thread.sleep(1000);
            }

            List<WebElement> amountFields = driver.findElements(amountInput);
            if (!amountFields.isEmpty()) {
                WebElement amountField = amountFields.get(0);
                amountField.clear();
                amountField.sendKeys(amount);
                return true;
            }

            return false;

        } catch (Exception e) {
            System.out.println("Error filling form: " + e.getMessage());
            return false;
        }
    }

    public void submitForm() {
        try {
            List<WebElement> buttons = driver.findElements(continueButton);
            if (!buttons.isEmpty()) {
                js.executeScript("arguments[0].click();", buttons.get(0));
                Thread.sleep(3000);
            }
        } catch (Exception e) {
            System.out.println("Submit button not found: " + e.getMessage());
        }
    }

    public boolean isPaymentProcessStarted() {
        try {
            Thread.sleep(2000);
            String currentUrl = driver.getCurrentUrl().toLowerCase();
            String pageSource = driver.getPageSource().toLowerCase();

            return currentUrl.contains("bank") ||
                    currentUrl.contains("card") ||
                    currentUrl.contains("process") ||
                    pageSource.contains("карт") ||
                    pageSource.contains("банк") ||
                    pageSource.contains("платеж");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public boolean hasPaymentElementsOnHomepage() {
        try {
            List<WebElement> elements = driver.findElements(
                    By.xpath("//*[contains(., 'Оплат') or contains(., 'Пополнен') or contains(., 'Pay')]"));
            return !elements.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public List<WebElement> findLogos() {
        return driver.findElements(By.xpath("//img[contains(@src, 'visa') or contains(@src, 'mastercard') or contains(@src, 'belkart')]"));
    }
}