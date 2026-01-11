package edu.uclm.esi.gramola;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Scrapping {

    public static void main(String[] args) throws InterruptedException {
        // driver y js son instancias del mismo navegador
        WebDriver driver = new ChromeDriver();
        JavascriptExecutor js = (JavascriptExecutor) driver;

        driver.get("https://mercadona.es/");
        driver.manage().window().maximize();

        WebElement btnCookies = driver.findElement(By.xpath("/html/body/div[2]/div/div/div/button[3]"));
        btnCookies.click();

        WebElement cajaCodigoPostal = driver.findElement(By.xpath("/html/body/div[2]/header/div/div/form/div/input"));
        cajaCodigoPostal.sendKeys("13001");

        driver.findElement(By.xpath("/html/body/div[2]/header/div/div/form/input")).click();

        js.executeScript("window.scrollBy(0,250)", "");

        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.elementToBeClickable(By.className("product-cell-container")));

        List<WebElement> pcc = driver.findElements(By.className("product-cell-container"));

        for (WebElement pc : pcc) {
            WebElement h4 = pc.findElement(By.tagName("h4"));
            System.out.println(h4.getText());

            System.out.println(pc.findElement(By.cssSelector("[data-testid=\"product-price\"]")).getText());
        }
    }

}
