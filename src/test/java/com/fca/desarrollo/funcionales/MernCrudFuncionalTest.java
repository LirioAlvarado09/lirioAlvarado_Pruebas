package com.fca.desarrollo.funcionales;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Pruebas funcionales con Selenium 4.54 en MERN CRUD")
public class MernCrudFuncionalTest {

    private static final String URL = "https://mern-crud-mpfr.onrender.com/";
    private static final Duration TIMEOUT = Duration.ofSeconds(45);

    private WebDriver driver;
    private WebDriverWait wait;
    private String emailUnico;
    private String nombreInicial;
    private String nombreActualizado;

    @BeforeAll
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
        wait = new WebDriverWait(driver, TIMEOUT);

        String sufijo = String.valueOf(System.currentTimeMillis() % 1_000_000L);
        emailUnico = "ana" + sufijo + "@test.com";
        nombreInicial = "Ana Prueba";
        nombreActualizado = "Ana Editada";

        driver.get(URL);
        wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(normalize-space(),'Add New')]")));
    }

    @AfterEach
    void limpiarEstadoModal() {
        cerrarModalSiEstaAbierto();
    }

    @AfterAll
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @Order(1)
    @DisplayName("1. Crear un usuario - camino feliz")
    void crearUsuarioCaminoFeliz() {
        abrirModalAgregarUsuario();
        llenarFormularioUsuario(nombreInicial, emailUnico, "25", "Female");
        enviarFormularioModal("Add");

        WebElement mensaje = esperarMensajeVisibleDelFormulario();
        String texto = mensaje.getText();
        assertTrue(mensaje.isDisplayed(), "El mensaje de respuesta deberia ser visible");
        assertTrue(
                texto.toLowerCase().contains("successfully added"),
                "Se esperaba confirmacion 'Successfully added!', pero la app respondio: " + texto);

        cerrarModal();

        WebElement celdaEmail = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table//td[normalize-space()='" + emailUnico + "']")));
        assertTrue(celdaEmail.isDisplayed(), "El correo registrado deberia aparecer en la tabla");
    }

    @Test
    @Order(2)
    @DisplayName("2. Crear usuario - no feliz con correo repetido")
    void crearUsuarioCorreoRepetidoNoFeliz() {
        abrirModalAgregarUsuario();
        llenarFormularioUsuario("Usuario Duplicado", emailUnico, "30", "Male");
        enviarFormularioModal("Add");

        WebElement mensajeError = esperarMensajeVisibleDelFormulario();
        String textoError = mensajeError.getText();
        assertTrue(mensajeError.isDisplayed(), "El mensaje de error deberia ser visible");
        assertTrue(
                textoError.toLowerCase().contains("already taken"),
                "Se esperaba 'already taken', pero la app respondio: " + textoError);

        cerrarModal();
    }

    @Test
    @Order(3)
    @DisplayName("3. Actualizar usuario - camino feliz")
    void actualizarUsuarioCaminoFeliz() {
        abrirModalEditarUsuario(emailUnico);
        llenarFormularioUsuario(nombreActualizado, emailUnico, "28", "Female");
        enviarFormularioModal("Save");

        WebElement mensaje = esperarMensajeVisibleDelFormulario();
        String texto = mensaje.getText();
        assertTrue(mensaje.isDisplayed(), "El mensaje de actualizacion deberia ser visible");
        assertTrue(
                texto.toLowerCase().contains("successfully updated"),
                "Se esperaba 'Successfully updated!', pero la app respondio: " + texto);

        cerrarModal();

        WebElement filaActualizada = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + emailUnico + "']]")));
        String contenidoFila = filaActualizada.getText();
        assertTrue(
                contenidoFila.toLowerCase().contains(nombreActualizado.toLowerCase()),
                "La tabla deberia mostrar el nombre actualizado: " + nombreActualizado
                        + ", pero mostro: " + contenidoFila);
    }

    @Test
    @Order(4)
    @DisplayName("4. Actualizar usuario - camino no feliz - correo invalido")
    void actualizarUsuarioCorreoInvalidoNoFeliz() {
        abrirModalEditarUsuario(emailUnico);
        llenarFormularioUsuario(nombreActualizado, "correo_invalido_sin_arroba", "28", "Female");
        enviarFormularioModal("Save");

        WebElement mensajeError = esperarMensajeVisibleDelFormulario();
        String textoError = mensajeError.getText().toLowerCase();
        assertTrue(mensajeError.isDisplayed(), "El mensaje de error por correo invalido deberia ser visible");
        assertTrue(
                textoError.contains("email") || textoError.contains("valid") || textoError.contains("woah"),
                "Se esperaba un mensaje de error de correo invalido, pero la app respondio: " + textoError);

        cerrarModal();
    }

    @Test
    @Order(5)
    @DisplayName("5. Buscar usuario en la tabla")
    void buscarUsuarioEnTabla() {
        WebElement filaUsuario = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + emailUnico + "']]")));

        String contenidoFila = filaUsuario.getText();
        assertTrue(filaUsuario.isDisplayed(), "La fila del usuario deberia estar visible en la tabla");
        assertTrue(contenidoFila.contains(emailUnico), "La fila deberia contener el email del usuario");
        assertTrue(
                contenidoFila.toLowerCase().contains(nombreActualizado.toLowerCase()),
                "La fila deberia contener el nombre del usuario: " + nombreActualizado
                        + ", pero mostro: " + contenidoFila);
    }

    @Test
    @Order(6)
    @DisplayName("6. Borrar usuario")
    void borrarUsuario() {
        WebElement botonEliminar = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + emailUnico
                        + "']]//button[contains(normalize-space(),'Delete')]")));
        botonEliminar.click();

        WebElement botonConfirmar = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'modal')]//button[normalize-space()='Yes']")));
        botonConfirmar.click();

        boolean eliminado = wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//table//td[normalize-space()='" + emailUnico + "']")));
        assertTrue(eliminado, "El usuario deberia desaparecer de la tabla tras ser eliminado");
    }

    private void abrirModalAgregarUsuario() {
        WebElement btnAddNew = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(normalize-space(),'Add New')]")));
        btnAddNew.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
    }

    private void abrirModalEditarUsuario(String email) {
        WebElement btnEdit = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//table//tbody//tr[td[normalize-space()='" + email
                        + "']]//button[contains(normalize-space(),'Edit')]")));
        btnEdit.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        wait.until(ExpectedConditions.attributeToBe(By.name("email"), "value", email));
    }

    private void llenarFormularioUsuario(String nombre, String email, String edad, String genero) {
        WebElement inputName = wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        limpiarYEscribir(inputName, nombre);

        WebElement inputEmail = driver.findElement(By.name("email"));
        limpiarYEscribir(inputEmail, email);

        WebElement inputAge = driver.findElement(By.name("age"));
        limpiarYEscribir(inputAge, edad);

        WebElement dropdownGenero = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("div.ui.modal div[role='listbox']")));
        dropdownGenero.click();

        WebElement opcionGenero = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'visible') and contains(@class,'menu')]//div[@role='option'][.//span[normalize-space()='"
                        + genero + "'] or normalize-space()='" + genero + "']")));
        opcionGenero.click();
    }

    private void enviarFormularioModal(String textoBoton) {
        WebElement boton = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//div[contains(@class,'modal')]//button[normalize-space()='" + textoBoton + "']")));
        boton.click();
    }

    private WebElement esperarMensajeVisibleDelFormulario() {
        return wait.until(d -> {
            for (WebElement msg : d.findElements(By.cssSelector("form.ui.form .ui.message"))) {
                if (msg.isDisplayed() && !msg.getText().trim().isEmpty()) {
                    return msg;
                }
            }
            return null;
        });
    }

    private void limpiarYEscribir(WebElement input, String valor) {
        input.click();
        input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        input.sendKeys(Keys.BACK_SPACE);
        input.clear();
        input.sendKeys(valor);
    }

    private void cerrarModal() {
        WebElement btnCerrar = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("i.close.icon")));
        btnCerrar.click();

        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("div.ui.modal.visible.active")));
    }

    private void cerrarModalSiEstaAbierto() {
        List<WebElement> botonesCerrar = driver.findElements(By.cssSelector("i.close.icon"));
        for (WebElement btn : botonesCerrar) {
            if (btn.isDisplayed()) {
                btn.click();
                wait.until(ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector("div.ui.modal.visible.active")));
                break;
            }
        }
    }
}
