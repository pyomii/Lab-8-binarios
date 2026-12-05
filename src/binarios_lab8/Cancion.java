package binarios_lab8;

import java.awt.Image;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Header;

public class Cancion {

    private final File archivo;
    private String titulo;
    private String artista;
    private String genero;
    private long duracionMs;
    private Image imagen;

    private Cancion(File archivo) {
        this.archivo = archivo;
        this.titulo = sinExtension(archivo.getName());
        this.artista = "Artista desconocido";
        this.genero = "Sin género";
    }

    public static Cancion cargar(File archivo) throws Exception {
        if (archivo == null || !archivo.isFile()) {
            throw new IOException("El archivo no existe.");
        }
        if (!archivo.getName().toLowerCase().endsWith(".mp3")) {
            throw new IOException("Solo se admiten archivos MP3.");
        }

        Cancion cancion = new Cancion(archivo);
        cancion.usarNombreDeArchivo();
        cancion.leerEtiquetasId3();
        cancion.calcularDuracion();
        if (cancion.duracionMs <= 0) {
            throw new IOException("No parece ser un archivo MP3 válido.");
        }
        return cancion;
    }

    private void usarNombreDeArchivo() {
        String nombre = sinExtension(archivo.getName());
        int guion = nombre.indexOf(" - ");
        if (guion > 0) {
            artista = nombre.substring(0, guion).trim();
            titulo = nombre.substring(guion + 3).trim();
        } else {
            titulo = nombre.trim();
        }
    }

    private static String sinExtension(String nombre) {
        int punto = nombre.lastIndexOf('.');
        return punto > 0 ? nombre.substring(0, punto) : nombre;
    }

    private void leerEtiquetasId3() {
        try (RandomAccessFile raf = new RandomAccessFile(archivo, "r")) {
            if (raf.length() < 10) {
                return;
            }
            byte[] cabecera = new byte[10];
            raf.readFully(cabecera);
            if (cabecera[0] != 'I' || cabecera[1] != 'D' || cabecera[2] != '3') {
                return;
            }

            int version = cabecera[3] & 0xFF;
            int banderas = cabecera[5] & 0xFF;
            int tamano = leerSincronizado(cabecera, 6);
            if (tamano <= 0 || tamano > 30_000_000 || tamano > raf.length()) {
                return;
            }

            byte[] etiqueta = new byte[tamano];
            raf.readFully(etiqueta);

            int inicio = 0;
            if ((banderas & 0x40) != 0) {
                if (version == 3) {
                    inicio = Math.min(etiqueta.length, 4 + leerEntero(etiqueta, 0));
                } else if (version == 4) {
                    inicio = Math.min(etiqueta.length, leerSincronizado(etiqueta, 0));
                }
            }

            if (version == 2) {
                leerFramesV22(etiqueta, inicio);
            } else {
                leerFrames(etiqueta, inicio, version);
            }
        } catch (Exception e) {
        }
    }

    private void leerFrames(byte[] datos, int inicio, int version) {
        int pos = inicio;
        while (pos + 10 <= datos.length) {
            if (datos[pos] == 0) {
                break;
            }
            String id = new String(datos, pos, 4, StandardCharsets.ISO_8859_1);
            if (!id.matches("[A-Z0-9]{4}")) {
                break;
            }
            int tamano = (version == 4)
                    ? leerSincronizado(datos, pos + 4)
                    : leerEntero(datos, pos + 4);
            if (tamano <= 0 || pos + 10 + tamano > datos.length) {
                break;
            }
            procesarFrame(id, datos, pos + 10, tamano);
            pos += 10 + tamano;
        }
    }

    private void leerFramesV22(byte[] datos, int inicio) {
        int pos = inicio;
        while (pos + 6 <= datos.length) {
            if (datos[pos] == 0) {
                break;
            }
            String id = new String(datos, pos, 3, StandardCharsets.ISO_8859_1);
            if (!id.matches("[A-Z0-9]{3}")) {
                break;
            }
            int tamano = ((datos[pos + 3] & 0xFF) << 16)
                    | ((datos[pos + 4] & 0xFF) << 8)
                    | (datos[pos + 5] & 0xFF);
            if (tamano <= 0 || pos + 6 + tamano > datos.length) {
                break;
            }
            procesarFrame(id, datos, pos + 6, tamano);
            pos += 6 + tamano;
        }
    }

    private void procesarFrame(String id, byte[] datos, int inicio, int tamano) {
        switch (id) {
            case "TIT2":
            case "TT2":
                titulo = textoValido(leerTexto(datos, inicio, tamano), titulo);
                break;
            case "TPE1":
            case "TP1":
                artista = textoValido(leerTexto(datos, inicio, tamano), artista);
                break;
            default:
                break;
        }
    }

    private static String textoValido(String nuevo, String anterior) {
        String limpio = nuevo == null ? "" : nuevo.trim();
        return limpio.isEmpty() ? anterior : limpio;
    }

    private static String leerTexto(byte[] datos, int inicio, int tamano) {
        if (tamano <= 1) {
            return "";
        }
        int codificacion = datos[inicio] & 0xFF;
        String texto;
        try {
            switch (codificacion) {
                case 1:
                    texto = new String(datos, inicio + 1, tamano - 1, StandardCharsets.UTF_16);
                    break;
                case 2:
                    texto = new String(datos, inicio + 1, tamano - 1, StandardCharsets.UTF_16BE);
                    break;
                case 3:
                    texto = new String(datos, inicio + 1, tamano - 1, StandardCharsets.UTF_8);
                    break;
                default:
                    texto = new String(datos, inicio + 1, tamano - 1, StandardCharsets.ISO_8859_1);
                    break;
            }
        } catch (Exception e) {
            return "";
        }
        return texto.replace('\0', ' ').replaceAll("\\s+", " ").trim();
    }

    private void calcularDuracion() {
        long milisegundos = 0;
        Bitstream bitstream = null;
        try {
            bitstream = new Bitstream(new BufferedInputStream(new FileInputStream(archivo)));
            Header cabecera;
            while ((cabecera = bitstream.readFrame()) != null) {
                milisegundos += (long) cabecera.ms_per_frame();
                bitstream.closeFrame();
                if (milisegundos > 24L * 60 * 60 * 1000) {
                    break;
                }
            }
        } catch (Exception e) {
        } finally {
            if (bitstream != null) {
                try {
                    bitstream.close();
                } catch (Exception ignored) {
                }
            }
        }
        duracionMs = milisegundos;
    }

    private static int leerEntero(byte[] datos, int pos) {
        if (pos + 4 > datos.length) {
            return 0;
        }
        return ((datos[pos] & 0xFF) << 24)
                | ((datos[pos + 1] & 0xFF) << 16)
                | ((datos[pos + 2] & 0xFF) << 8)
                | (datos[pos + 3] & 0xFF);
    }

    private static int leerSincronizado(byte[] datos, int pos) {
        if (pos + 4 > datos.length) {
            return 0;
        }
        return ((datos[pos] & 0x7F) << 21)
                | ((datos[pos + 1] & 0x7F) << 14)
                | ((datos[pos + 2] & 0x7F) << 7)
                | (datos[pos + 3] & 0x7F);
    }

    public static String formatearDuracion(long milisegundos) {
        long totalSegundos = Math.max(0, milisegundos) / 1000;
        return String.format("%d:%02d", totalSegundos / 60, totalSegundos % 60);
    }

    public File getArchivo() {
        return archivo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getArtista() {
        return artista;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        String valor = genero == null ? "" : genero.trim();
        this.genero = valor.isEmpty() ? "Sin género" : valor;
    }

    public long getDuracionMs() {
        return duracionMs;
    }

    public Image getImagen() {
        return imagen;
    }

    public void setImagen(Image imagen) {
        this.imagen = imagen;
    }
}
