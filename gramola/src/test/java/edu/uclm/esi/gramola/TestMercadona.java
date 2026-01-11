package edu.uclm.esi.gramola;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.By;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@TestInstance(Lifecycle.PER_CLASS)
public class TestMercadona {

    private WebDriver driver;
    private JavascriptExecutor js;

    @BeforeEach
    public void setUp() {
        this.driver = new ChromeDriver();
        this.js = (JavascriptExecutor) driver;
        this.setScreen(driver);
        this.zoom(driver, 75);

        this.driver.get("https://mercadona.es/");
        this.addMercadonaCookies(driver);
        this.driver.navigate().refresh();

        WebElement cajaCodigoPostal = this.driver
                .findElement(By.xpath("/html/body/div[2]/header/div/div/form/div/input"));
        cajaCodigoPostal.sendKeys("13001");

        this.driver.findElement(By.xpath("/html/body/div[2]/header/div/div/form/input")).click();

        new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions
                .presenceOfElementLocated(By.xpath("/html/body/div[1]/div[2]/div[1]/section[1]/div[1]/a")));
    }

    @ParameterizedTest
    @CsvSource({
            "0,2,1,3",
            "2,1,3,4",
            "4,5,0,1"
    })
    public void testComprarNUnidadesDeMProductos(int index0, int cantidad0, int index1, int cantidad1) {
        List<WebElement> pcc = driver.findElements(By.className("product-cell-container"));

        this.agregarAlCarrito(pcc, index0, cantidad0);
        this.agregarAlCarrito(pcc, index1, cantidad1);

        // Desde aquí hasta el final del método, hecho por mí (puede estar mal)
        double precioEsperado = 0.0;
        WebElement cajaProducto0 = pcc.get(index0);
        String sPrecio0 = cajaProducto0.findElement(By.cssSelector("[data-testid=\"product-price\"]")).getText();
        sPrecio0 = sPrecio0.replace("€", "").replace(",", ".").trim();
        double precio0 = Double.parseDouble(sPrecio0);
        precioEsperado += precio0 * cantidad0;
        WebElement cajaProducto1 = pcc.get(index1);
        String sPrecio1 = cajaProducto1.findElement(By.cssSelector("[data-testid=\"product-price\"]")).getText();
        sPrecio1 = sPrecio1.replace("€", "").replace(",", ".").trim();
        double precio1 = Double.parseDouble(sPrecio1);
        precioEsperado += precio1 * cantidad1;
        WebElement botonCarrito = driver.findElement(By.xpath("/html/body/div[1]/header/div[2]/button"));
        botonCarrito.click();
        WebElement totalCarrito = driver
                .findElement(By.xpath("/html/body/div[1]/div[4]/div[2]/div/div[4]/div[2]/span"));
        String sTotal = totalCarrito.getText();
        sTotal = sTotal.replace("€", "").replace(",", ".").trim();
        double total = Double.parseDouble(sTotal);

        assertTrue(total == precioEsperado);
    }

    private void agregarAlCarrito(List<WebElement> pcc, int index, int cantidad) {
        WebElement cajaProducto = pcc.get(index);
        WebElement botonAgregar = cajaProducto.findElement(By.cssSelector("[data-testid=\"product-quantity-button\"]"));
        this.js.executeScript("arguments[0].scrollIntoView(true);", botonAgregar);

        botonAgregar.click();
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();

        WebElement botonMas = cajaProducto.findElement(By.id("button-picker-increase"));
        for (int i = 1; i < cantidad; i++)
            botonMas.click();

    }

    @Test
    public void testCompraDeDosUnidadesDelPrimerProducto() {
        List<WebElement> pcc = driver.findElements(By.className("product-cell-container"));
        WebElement primerProducto = pcc.get(0);

        WebElement botonAgregar = primerProducto
                .findElement(By.cssSelector("[data-testid=\"product-quantity-button\"]"));
        this.js.executeScript("arguments[0].scrollIntoView(true);", botonAgregar);

        botonAgregar.click();

        WebElement body = driver.findElement(By.tagName("body"));
        body.sendKeys(Keys.ESCAPE);

        new Actions(driver).sendKeys(Keys.ESCAPE).perform();

        WebElement botonMas = primerProducto.findElement(By.id("button-picker-increase"));
        System.out.println(botonMas.getText());
        botonMas.click();

        String sPrecio = primerProducto.findElement(By.cssSelector("[data-testid=\"product-price\"]")).getText();
        sPrecio = sPrecio.replace("€", "").replace(",", ".").trim();
        double precio = Double.parseDouble(sPrecio);

        WebElement botonCarrito = driver.findElement(By.xpath("/html/body/div[1]/header/div[2]/button"));
        botonCarrito.click();

        WebElement totalCarrito = driver
                .findElement(By.xpath("/html/body/div[1]/div[4]/div[2]/div/div[4]/div[2]/span"));
        String sTotal = totalCarrito.getText();
        sTotal = sTotal.replace("€", "").replace(",", ".").trim();
        double total = Double.parseDouble(sTotal);

        assertTrue(total == 2 * precio);
    }

    @AfterEach
    public void tearDown() {
        this.driver.quit();
    }

    private void setScreen(WebDriver driver) {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        GraphicsDevice[] screens = ge.getScreenDevices();

        Rectangle leftmost = null;
        for (GraphicsDevice screen : screens) {
            Rectangle bounds = screen.getDefaultConfiguration().getBounds();
            if (leftmost == null || bounds.x < leftmost.x) {
                leftmost = bounds;
            }
        }

        if (leftmost != null) {
            int width = leftmost.width / 2; // mitad izquierda
            int height = leftmost.height;

            // coordenadas absolutas de la mitad izquierda
            int x = leftmost.x;
            int y = leftmost.y;

            driver.manage().window().setPosition(new Point(x, y));
            driver.manage().window().setSize(new Dimension(width, height));
        } else {
            System.out.println("No se encontraron pantallas.");
        }
    }

    private void zoom(WebDriver driver, int percentage) {
        this.js.executeScript("document.body.style.zoom='" + percentage + "%'");
    }

    private void addMercadonaCookies(WebDriver driver) {
        Cookie __mo_ca = new Cookie.Builder("__mo_ca", "{\"thirdParty\":true,\"necessary\":true,\"version\":1}")
                .domain(".mercadona.es")
                .path("/").build();

        Cookie _ga = new Cookie.Builder("_ga", "GA1.2.1849065561.1763050861")
                .domain(".mercadona.es")
                .path("/").build();

        Cookie _ga_WFHT3VKN9K = new Cookie.Builder("_ga_WFHT3VKN9K", "GS2.2.s1763050860$o1$g0$t1763050860$j60$l0$h0")
                .domain(".mercadona.es")
                .path("/").build();

        Cookie _gat_gtag_UA_119340431_1 = new Cookie.Builder("_gat_gtag_UA_119340431_1", "1")
                .domain(".mercadona.es")
                .path("/").build();

        Cookie _gid = new Cookie.Builder("_gid", "GA1.2.792157364.1763050861")
                .domain(".mercadona.es")
                .path("/").build();

        driver.manage().addCookie(__mo_ca);
        driver.manage().addCookie(_ga);
        driver.manage().addCookie(_ga_WFHT3VKN9K);
        driver.manage().addCookie(_gat_gtag_UA_119340431_1);
        driver.manage().addCookie(_gid);
    }

}
