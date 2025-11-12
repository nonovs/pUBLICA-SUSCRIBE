package General;

import java.io.Serializable;
import java.util.UUID;

public class Avisos implements Serializable {
    private static final long serialVersionUID= 1L;

    public enum TipoAviso{
        COMPRAR,//Precio baja por debajo del umbral
        VENDER//Precio supera el umbral
    }

    private String id;
    private String simbolo;
    private TipoAviso tipo;
    private double umbral;
    private String idCliente;

    public Avisos(String simbolo, TipoAviso tipo, double umbral, String idCliente) {
        this.id = UUID.randomUUID().toString();
        this.simbolo = simbolo;
        this.tipo = tipo;
        this.umbral = umbral;
        this.idCliente = idCliente;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public void setSimbolo(String simbolo) {
        this.simbolo = simbolo;
    }

    public TipoAviso getTipo() {
        return tipo;
    }

    public void setTipo(TipoAviso tipo) {
        this.tipo = tipo;
    }

    public double getUmbral() {
        return umbral;
    }

    public void setUmbral(double umbral) {
        this.umbral = umbral;
    }

    public String getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(String idCliente) {
        this.idCliente = idCliente;
    }


    public boolean AvisoActivo(double precioActual){
        if (tipo== TipoAviso.COMPRAR){
            return precioActual<=umbral;

        }else{
            return precioActual>=umbral;
        }
    }

    @Override
    public String toString() {

        String accion= (tipo==TipoAviso.COMPRAR)?"Compra":"Vende";
        String condicion = (tipo == TipoAviso.COMPRAR) ? "≤" : "≥";
        return String.format("%s: %s %s %.2f€ (cliente: %s)", accion, simbolo, condicion, umbral, idCliente);
    }

}
//Completa