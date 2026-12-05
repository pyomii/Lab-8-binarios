package binarios_lab8;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;
import javazoom.jl.player.JavaSoundAudioDevice;

public class Reproductor {

    private final Object candado = new Object();

    private volatile boolean pausado;
    private volatile boolean detener;
    private volatile double posicionMs;
    private volatile String error;

    private File archivo;
    private volatile Thread hilo;

    public void reproducir(File archivo) {
        synchronized (candado) {
            if (hilo != null) {
                if (this.archivo != null && this.archivo.equals(archivo)) {
                    pausado = false;
                }
                return;
            }

            this.archivo = archivo;
            posicionMs = 0;
            pausado = false;
            detener = false;
            error = null;

            hilo = new Thread(this::bucle, "hilo-reproduccion");
            hilo.setDaemon(true);
            hilo.start();
        }
    }

    public void pausar() {
        synchronized (candado) {
            if (hilo != null) {
                pausado = true;
            }
        }
    }

    public void detener() {
        Thread hiloActual;
        synchronized (candado) {
            detener = true;
            pausado = false;
            hiloActual = hilo;
        }

        if (hiloActual != null) {
            try {
                hiloActual.join(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        synchronized (candado) {
            hilo = null;
            detener = false;
            posicionMs = 0;
        }
    }

    private void bucle() {
        Bitstream bitstream = null;
        JavaSoundAudioDevice dispositivo = null;
        boolean terminoNatural = false;

        try {
            bitstream = new Bitstream(new BufferedInputStream(new FileInputStream(archivo)));
            Decoder decodificador = new Decoder();
            dispositivo = new JavaSoundAudioDevice();
            dispositivo.open(decodificador);

            while (!detener) {
                if (pausado) {
                    try {
                        Thread.sleep(40);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    continue;
                }

                Header cabecera;
                try {
                    cabecera = bitstream.readFrame();
                } catch (Exception e) {
                    break;
                }
                if (cabecera == null) {
                    terminoNatural = true;
                    break;
                }

                SampleBuffer muestra = (SampleBuffer) decodificador.decodeFrame(cabecera, bitstream);
                short[] pcm = muestra.getBuffer();
                int cantidad = muestra.getBufferLength();

                dispositivo.write(pcm, 0, cantidad);
                posicionMs += cabecera.ms_per_frame();

                bitstream.closeFrame();
            }
        } catch (Exception e) {
            if (!detener) {
                error = "No se pudo reproducir la canción.\n" + e.getMessage();
            }
        } finally {
            if (dispositivo != null) {
                dispositivo.close();
            }
            if (bitstream != null) {
                try {
                    bitstream.close();
                } catch (Exception ignored) {
                }
            }
            synchronized (candado) {
                hilo = null;
                if (terminoNatural && !detener) {
                    posicionMs = 0;
                }
            }
        }
    }

    public double getPosicionMs() {
        return posicionMs;
    }

    public boolean estaActivo() {
        return hilo != null;
    }

    public boolean estaPausado() {
        return hilo != null && pausado;
    }

    public String consumirError() {
        String mensaje = error;
        error = null;
        return mensaje;
    }
}
