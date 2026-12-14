package model;

public class Paquete extends Envio implements Pesable {
    private int pesoKg;
    private String tamano;

    public Paquete(String codigoSeguimiento, String descripcion, String destinatario,
                   String ciudadDestino, String zonaDestino, String estado, Remitente remitente,
                   int pesoKg, String tamano) {
        super(codigoSeguimiento, descripcion, destinatario, ciudadDestino, zonaDestino, remitente, estado);
        setPesoKg(pesoKg);
        setTamano(tamano);
    }

    @Override
    public int calcularCostoBase() {
        int costo = 4500 + (pesoKg * 600);
        if ("Mediano".equals(tamano)) {
            costo += 1500;
        } else if ("Grande".equals(tamano)) {
            costo += 3000;
        }
        return costo;
    }

    @Override
    public String getTipoEnvio() {
        return "Paquete";
    }

    @Override
    public int getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(int pesoKg) {
        if (pesoKg < 1 || pesoKg > 30) {
            throw new IllegalArgumentException("El peso de un Paquete debe ser un número entero entre 1 y 30 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        if (tamano == null ||
                (!tamano.equals("Pequeño") && !tamano.equals("Mediano") && !tamano.equals("Grande"))) {
            throw new IllegalArgumentException("El tamaño del Paquete debe ser Pequeño, Mediano o Grande.");
        }
        this.tamano = tamano;
    }
}
