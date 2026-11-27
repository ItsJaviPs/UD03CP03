package org.example;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;

public class ServidorMetricasUDP {

    static final int PUERTO = 7070;
    static final int MB = 1024 * 1024;

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket(PUERTO)) {
            System.out.println("Servidor UDP de métricas escuchando en el puerto " + PUERTO);

            byte[] buffer = new byte[1024];

            while (true) {
                DatagramPacket peticion = new DatagramPacket(buffer, buffer.length);
                socket.receive(peticion);

                String comando = new String(peticion.getData(), 0, peticion.getLength(),
                        StandardCharsets.UTF_8).trim().toUpperCase();

                System.out.println("Petición de " + peticion.getAddress() + ":"
                        + peticion.getPort() + " -> " + comando);

                String respuesta = procesar(comando);

                byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);
                DatagramPacket paqueteRespuesta = new DatagramPacket(
                        datos, datos.length, peticion.getAddress(), peticion.getPort());
                socket.send(paqueteRespuesta);
            }

        } catch (IOException e) {
            System.out.println("Error en el servidor: " + e.getMessage());
        }
    }

    static String procesar(String comando) {
        switch (comando) {
            case "TIME":
                return OffsetDateTime.now().toString();
            case "RAM":
                Runtime rt = Runtime.getRuntime();
                long libre = rt.freeMemory();
                long instalada = rt.totalMemory();
                long maxima = rt.maxMemory();
                return "RAM libre=" + libre / MB + " MB (" + libre + " bytes); "
                        + "instalada=" + instalada / MB + " MB (" + instalada + " bytes); "
                        + "maxima=" + maxima / MB + " MB (" + maxima + " bytes)";
            case "PING":
                return "PONG";
            default:
                return "ERROR: COMANDO_DESCONOCIDO";
        }
    }
}
