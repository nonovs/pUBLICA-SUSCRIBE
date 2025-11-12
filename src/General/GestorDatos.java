package General;
 import java.io.Serializable;
 import java.time.LocalDate;
 import java.time.LocalDateTime;

public class GestorDatos implements Serializable {
    private static final long serialVersionUID= 1L;

    private String simbolo;
    private String nombre;
    private double precio;
    private double porcentajeCambio;
    private LocalDateTime marcaTiempo;


    public GestorDatos(String simbolo, String nombre, double precio, double porcentajeCambio, LocalDateTime marcaTiempo) {
        this.simbolo = simbolo;
        this.nombre = nombre;
        this.precio = precio;
        this.porcentajeCambio = porcentajeCambio;
        this.marcaTiempo = marcaTiempo;


    }
    public LocalDateTime getMarcaTiempo() {
        return marcaTiempo;
    }

    public void setMarcaTiempo(LocalDateTime marcaTiempo) {
        this.marcaTiempo = marcaTiempo;
    }

    public double getPorcentajeCambio() {
        return porcentajeCambio;
    }

    public void setPorcentajeCambio(double porcentajeCambio) {
        this.porcentajeCambio = porcentajeCambio;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public void setSimbolo(String simbolo) {
        this.simbolo = simbolo;
    }

    @Override
    public String toString() {
        return String.format("%s (%s): %.2f€ [%+.2f%%]", nombre, simbolo, precio, porcentajeCambio);
    }

}
//COmpleta