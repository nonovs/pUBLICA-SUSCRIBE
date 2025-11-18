package Server;

import General.GestorDatos;
//import io.github.bonigarcia.wdm.WebDriverManager;
//Librerias Selenium
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

/**
 *En esta clase actualizo los datos de la bosla de madrid
 */
public class ActualizadorDatos {

    private final Server servidor;//ref del servidor
    private final Map<String, GestorDatos> datosActuales;//guardo los datos actuales de las acciones
    private final ScheduledExecutorService scheduler;//Para programar tareas periodicas
    private WebDriver driver;//Driver de selenium
    //URL de la bolsa de madrid
    private static final String URL_BOLSA_MADRID = "https://www.bolsasymercados.es/bme-exchange/es/Mercados-y-Cotizaciones/Acciones/Mercado-Continuo/Precios/ibex-35-ES0SI0000005";//Url de la pagina que scrapeo

    private static final int INTERVALO_ACTUALIZACION = 60;//Establezco 1 minuto entre cada actualizacion
    private int contadorActualizaciones = 0;//Contador de actualizaciones realizadas

    public ActualizadorDatos(Server servidor) {
        this.servidor = servidor;
        this.datosActuales = new ConcurrentHashMap<>();
        this.scheduler = Executors.newScheduledThreadPool(1);//1 hilo para la actualizacion

        System.out.println(" Inicializando SCRAPING con Selenium...");
        inicializarSelenium();//inicio selenium para scrapear
    }

    private void inicializarSelenium() {
        try {

            System.out.println(" Configurando ChromeDriver ...");
            //Ruta local a donde tengo instalado chrome driver
            String chromeDriverPath = "/home/antonio/chromedriver/chromedriver-linux64/chromedriver";
            System.setProperty("webdriver.chrome.driver", chromeDriverPath);
            //Opciones necesarias para iniciar chrome driver
            ChromeOptions options = new ChromeOptions();
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            options.addArguments("--window-size=1920,1080");
            options.addArguments("--user-agent=Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36");
            //creo el chromedriver con esas opciones
            driver = new ChromeDriver(options);
            //establezco ciertos tiempos de espera
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));//Si no se carga la pagina en 30 segundos lanzo excepcion
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));//SI carga la pagina pero no encuentra un elemento antes de 10 segundos lanza excepcion

            System.out.println("Selenium iniciado");

        } catch (Exception e) {
            System.err.println("ERROR :");
            e.printStackTrace();
            System.exit(1);//Si no se puede iniciar selenium cierro el programa con error
        }
    }

    public void iniciar() {//Inicio el servidor que ira actualizando los datos
        System.out.println("\n");
        System.out.println("   IIIINIIIICIANDOOO");
        System.out.println("");
        System.out.println("URL: " + URL_BOLSA_MADRID);
        System.out.println(" Motor: Selenium + ChromeDriver");
        System.out.println("Intervalo: " + INTERVALO_ACTUALIZACION + " segundos\n");
        //Programo para que la actualizacion de datos se actualice cada INTERVALO_ACTUALIZACION (1 minuto)
        scheduler.scheduleAtFixedRate(
                this::actualizarDatos,//método que se ejecutara
                0,
                INTERVALO_ACTUALIZACION,
                TimeUnit.SECONDS
        );
    }

    private void actualizarDatos() {
        try {
            contadorActualizaciones++;

            System.out.println("\n");
            System.out.println(" ACTUALIZACIÓN #" + contadorActualizaciones + " - " + LocalDateTime.now() + " ");
            System.out.println("");
            System.out.println("Accediendo a Bolsa de Madrid...");

            driver.get(URL_BOLSA_MADRID);//abro la pagina

            System.out.println("Esperando que JavaScript cargue los datos...");
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            wait.until(ExpectedConditions.presenceOfElementLocated(By.tagName("table")));

            Thread.sleep(3000); // Espera adicional por "seguridad"

            System.out.println("Página cargada, extrayendo datos...");
            //Obtengo todas las tablas
            List<WebElement> tables = driver.findElements(By.tagName("table"));
            System.out.println(" Tablas encontradas: " + tables.size());

            if (tables.isEmpty()) {
                System.err.println(" NO HAY TABLAS EN LA PÁGINA");
                return;
            }
            //Busco la tabla donde se almacenan todas las empresas de IBEX-35
            WebElement tablaDatos = null;
            for (WebElement table : tables) {
                String texto = table.getText();
                if (texto.contains("SANTANDER") || texto.contains("BBVA")) {//Compruebo si la tabla tiene o santander o bbva (son empresas calqueras pero que se que estan fijo)
                    tablaDatos = table;
                    break;
                }
            }

            if (tablaDatos == null) {//SI no encuentro la tabla con esas empresas
                System.err.println(" Tabla del IBEX no identificada");
                /*//Muestro texto de la tabla que encontro para saber que puede estar cogiendome
                System.err.println("Primera tabla contiene:\n" +
                        tables.get(0).getText().substring(0, Math.min(300, tables.get(0).getText().length())));
                */
                return;

            }

            System.out.println("Tabla del IBEX-35 identificada");

            // Obtiene todas las filas de la tabla de empresas
            List<WebElement> filas = tablaDatos.findElements(By.tagName("tr"));
            System.out.println("Procesando " + (filas.size() - 1) + " empresas...\n");

            // Contador de empresas correctamente scrapeadas
            int scrapeados = 0;

            // Recorre cada fila de la tabla (empezando desde 1 para evitar el encabezado)
            for (int i = 1; i < filas.size(); i++) {
                try {
                    // Extrae todas las celdas de la fila actual
                    List<WebElement> celdas = filas.get(i).findElements(By.tagName("td"));
                    if (celdas.size() < 4) continue; // Salta la fila si no contiene suficientes datos

                    //Obtiene el nombre de la empresa y realiza limpieza de texto
                    String nombre = celdas.get(0).getText().trim();
                    // Obtiene el precio, normalizando el formato decimal
                    String precioTxt = celdas.get(1).getText().trim()
                            .replace(".", "").replace(",", ".");
                    //Obtiene la variación porcentual, normalizando el formato decimal y eliminando símbolos
                    String varTxt = celdas.get(3).getText().trim()
                            .replace("%", "").replace(",", ".");

                    //Si falta nombre o precio, salta la fila
                    if (nombre.isEmpty() || precioTxt.isEmpty()) continue;

                    // Convierte los valores de precio y variación a tipo double
                    double precio = Double.parseDouble(precioTxt);
                    double variacion = Double.parseDouble(varTxt);
                    //Extrae el símbolo único de la empresa según el nombre
                    String simbolo = celdas.get(0).getText().trim();   // Ticker real de la empresa

                    //String simbolo = extraerSimbolo(nombre);

                    //Busca si ya existe un objeto GestorDatos para la empresa
                    GestorDatos datos = datosActuales.get(simbolo);
                    if (datos == null) {
                        //Si no existe, crea uno nuevo y lo añade al sistema
                        datos = new GestorDatos(simbolo, nombre, precio, variacion, LocalDateTime.now());
                        datosActuales.put(simbolo, datos);
                    } else {
                        // Si ya existe, actualiza sus valores.
                        datos.setPrecio(precio);
                        datos.setPorcentajeCambio(variacion);
                        datos.setMarcaTiempo(LocalDateTime.now());
                    }
                    System.out.println("Fila " + i + ": " + filas.get(i).getText());

                    // ELIGE si sube, baja o si no hay cambios
                    String cambios = variacion > 0 ? "Sube" : variacion < 0 ? "Baja" : "estable";
                    // Muestra por consola las primeras 10 empresas para depurar que toma bien las empresas
                    if (scrapeados < 10) {
                        System.out.printf("%s %-6s %-30s %8.2f€ (%+6.2f%%)\n",
                                cambios, simbolo, truncar(nombre, 30), precio, variacion);
                    }
                    scrapeados++;

                } catch (Exception e) {
                    //Ignora la fila si ocurre un error para evitar que falle todo
                }
            }


// Muestra resumen del scraping y el estado actual del sistema
            System.out.println("\nSCRAPING COMPLETADO:");
            System.out.println("  ├─ Empresas scrapeadas: " + scrapeados);
            System.out.println("  ├─ Total en sistema: " + datosActuales.size());
            System.out.println("  └─ Próxima actualización: " + INTERVALO_ACTUALIZACION + "s");

            System.out.println("\n Verificando alertas...");
            //Invoca la verificación de alertas en el sistema usando los datos actualizados
            servidor.gestorAvisos.verificarAlertas(datosActuales);

        } catch (Exception e) {
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }

    }

    // Devuelve el símbolo de la empresa según su nombre
    // Si el nombre no está en el mapa, genera un identificador a partir de las letras mayúsculas del nombre
    /*private String extraerSimbolo(String nombre) {
        Map<String, String> mapa = new HashMap<>();
        mapa.put("SANTANDER", "SAN");
        mapa.put("BBVA", "BBVA");
        mapa.put("TELEFONICA", "TEF");
        mapa.put("TELEFÓNICA", "TEF");
        mapa.put("IBERDROLA", "IBE");
        mapa.put("INDITEX", "ITX");
        mapa.put("REPSOL", "REP");
        mapa.put("CAIXABANK", "CABK");
        mapa.put("FERROVIAL", "FER");
        mapa.put("ACS", "ACS");
        mapa.put("AENA", "AENA");

        // Convierte el nombre a mayúsculas y busca coincidencia en el mapa
        String upper = nombre.toUpperCase();
        for (Map.Entry<String, String> entry : mapa.entrySet()) {
            if (upper.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        //Si no encuentra coincidencia, genera un símbolo a partir de las letras
        String letras = nombre.replaceAll("[^A-ZÁÉÍÓÚÑ]", "");
        return letras.length() >= 2 ? letras.substring(0, Math.min(4, letras.length())) : "UNK";
    }
*/
    // Recorto el nombre para evitar líneas demasiado largas en consola
    private String truncar(String txt, int max) {
        return txt.length() <= max ? txt : txt.substring(0, max - 3) + "...";
    }

    // Devuelve copia de los datos actuales del sistema
    public Map<String, GestorDatos> obtenerDatosActuales() {
        return new HashMap<>(datosActuales);
    }

    // Devuelve los datos actuales de una empresa por su símbolo
    public GestorDatos obtenerDatosAccion(String simbolo) {
        return datosActuales.get(simbolo);
    }

    // Detiene el navegador y el scheduler de actualizaciones de scraping
    public void detener() {
        System.out.println("\nCerrando navegador...");
        if (driver != null) {
            try {
                driver.quit();
                System.out.println("Cerrado navegador exitosamente");
            } catch (Exception e) {
                System.err.println("ERROR al cerrar navegador: " + e.getMessage());
            }
        }
        scheduler.shutdown();
    }
}

