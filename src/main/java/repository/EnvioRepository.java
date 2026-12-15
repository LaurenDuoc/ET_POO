package repository;

import dao.EnvioDAO;
import dao.RemitenteDAO;
import model.Carga;
import model.Envio;
import model.Paquete;
import model.Pesable;
import model.Remitente;
import model.Sobre;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnvioRepository {
    private final EnvioDAO envioDAO;
    private final RemitenteDAO remitenteDAO;
    private final List<Envio> enviosCache;
    private final List<Remitente> remitentesCache;

    public EnvioRepository() throws SQLException {
        this.envioDAO = new EnvioDAO();
        this.remitenteDAO = new RemitenteDAO();
        this.enviosCache = new ArrayList<>();
        this.remitentesCache = new ArrayList<>();
        recargarDatos();
    }

    public final void recargarDatos() throws SQLException {
        remitentesCache.clear();
        remitentesCache.addAll(remitenteDAO.listarTodos());

        enviosCache.clear();
        enviosCache.addAll(envioDAO.listarTodos());
    }


    public List<Envio> obtenerTodosLosEnvios() {
        return new ArrayList<>(enviosCache);
    }

    public List<Remitente> obtenerTodosLosRemitentes() {
        return new ArrayList<>(remitentesCache);
    }

    public boolean esClienteFrecuente(String rutRemitente) {
        long cantidad = enviosCache.stream()
                .filter(e -> e.getRemitente().getRut().equalsIgnoreCase(rutRemitente))
                .count();
        return cantidad >= 3;
    }

    public int calcularCostoFinal(Envio envio) {
        boolean frecuente = esClienteFrecuente(envio.getRemitente().getRut());
        return envio.calcularCostoEnvio(frecuente);
    }


    public void registrarEnvio(Envio nuevoEnvio) throws SQLException {
        boolean existeCodigo = enviosCache.stream()
                .anyMatch(e -> e.getCodigoSeguimiento().equalsIgnoreCase(nuevoEnvio.getCodigoSeguimiento()));
        if (existeCodigo) {
            throw new IllegalArgumentException("Ya existe un envío con el código " + nuevoEnvio.getCodigoSeguimiento());
        }

        // RN2: Máximo 5 envíos activos (no entregados) por remitente
        long activosRemitente = enviosCache.stream()
                .filter(e -> e.getRemitente().getRut().equalsIgnoreCase(nuevoEnvio.getRemitente().getRut()))
                .filter(e -> !"Entregado".equalsIgnoreCase(e.getEstado()))
                .count();
        if (activosRemitente >= 5) {
            throw new IllegalStateException("RN2: El remitente ya alcanzó el máximo permitido de 5 envíos activos.");
        }

        validarCapacidadBodega(nuevoEnvio);

        if (envioDAO.insertar(nuevoEnvio)) {
            enviosCache.add(nuevoEnvio);
        }
    }

    public void actualizarEnvio(Envio envioModificado) throws SQLException {
        Envio original = enviosCache.stream()
                .filter(e -> e.getCodigoSeguimiento().equalsIgnoreCase(envioModificado.getCodigoSeguimiento()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el envío a actualizar."));

        // RN1: Un envío en estado Entregado no puede modificarse
        if ("Entregado".equalsIgnoreCase(original.getEstado())) {
            throw new IllegalStateException("RN1: Un envío en estado 'Entregado' no puede ser modificado.");
        }

        validarTransicionEstado(original.getEstado(), envioModificado.getEstado());

        if (envioDAO.actualizar(envioModificado)) {
            recargarDatos();
        }
    }

    public void eliminarEnvio(String codigoSeguimiento) throws SQLException {
        Envio target = enviosCache.stream()
                .filter(e -> e.getCodigoSeguimiento().equalsIgnoreCase(codigoSeguimiento))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el envío a eliminar."));

        if ("Entregado".equalsIgnoreCase(target.getEstado())) {
            throw new IllegalStateException("No se permite eliminar un envío ya entregado.");
        }

        if (envioDAO.eliminar(codigoSeguimiento)) {
            enviosCache.remove(target);
        }
    }

    private void validarCapacidadBodega(Envio nuevo) {
        if ("Entregado".equalsIgnoreCase(nuevo.getEstado())) return;

        long activosMismoTipo = enviosCache.stream()
                .filter(e -> !"Entregado".equalsIgnoreCase(e.getEstado()))
                .filter(e -> e.getTipoEnvio().equalsIgnoreCase(nuevo.getTipoEnvio()))
                .count();

        if (nuevo instanceof Sobre && activosMismoTipo >= 10) {
            throw new IllegalStateException("RN3: Capacidad máxima alcanzada en bodega (10 Sobres activos).");
        } else if (nuevo instanceof Paquete && activosMismoTipo >= 6) {
            throw new IllegalStateException("RN3: Capacidad máxima alcanzada en bodega (6 Paquetes activos).");
        } else if (nuevo instanceof Carga && activosMismoTipo >= 3) {
            throw new IllegalStateException("RN3: Capacidad máxima alcanzada en bodega (3 Cargas activas).");
        }
    }

    private void validarTransicionEstado(String estadoActual, String estadoNuevo) {
        if (estadoActual.equals(estadoNuevo)) return;

        int nivelActual = obtenerOrdenEstado(estadoActual);
        int nivelNuevo = obtenerOrdenEstado(estadoNuevo);

        if (nivelNuevo != nivelActual + 1) {
            throw new IllegalStateException(
                    "RN1: Transición inválida (" + estadoActual + " -> " + estadoNuevo + "). Debe avanzar paso a paso."
            );
        }
    }

    private int obtenerOrdenEstado(String estado) {
        return switch (estado) {
            case "Admitido" -> 1;
            case "En bodega" -> 2;
            case "En ruta" -> 3;
            case "Entregado" -> 4;
            default -> throw new IllegalArgumentException("Estado desconocido: " + estado);
        };
    }


    public int obtenerTotalEnvios() {
        return enviosCache.size();
    }

    public long obtenerCantidadActivos() {
        return enviosCache.stream()
                .filter(e -> !"Entregado".equalsIgnoreCase(e.getEstado()))
                .count();
    }

    public int obtenerRecaudacionTotal() {
        int total = 0;
        for (Envio e : enviosCache) {
            total += calcularCostoFinal(e);
        }
        return total;
    }

    public int obtenerPesoTotalActivo() {
        int total = 0;
        for (Envio e : enviosCache) {
            if (e instanceof Pesable pesable && !"Entregado".equalsIgnoreCase(e.getEstado())) {
                total += pesable.getPesoKg();
            }
        }
        return total;
    }

    public void registrarRemitente(Remitente remitente) throws SQLException {
        boolean existe = remitentesCache.stream()
                .anyMatch(r -> r.getRut().equalsIgnoreCase(remitente.getRut()));
        if (existe) {
            throw new IllegalArgumentException("Ya existe un remitente registrado con el RUT " + remitente.getRut());
        }
        if (remitenteDAO.insertar(remitente)) {
            remitentesCache.add(remitente);
        }
    }
}