package org.example;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteMetricasUDP {

    static final String HOST = "127.0.0.1";
    static final int PUERTO = 7070;

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket();
             Scanner teclado = new Scanner(System.in)) {

            socket.setSoTimeout(3000);
            InetAddress direccion = InetAddress.getByName(HOST);

            System.out.println("Cliente UDP de métricas. Servidor: " + HOST + ":" + PUERTO);
            System.out.println("Comandos: TIME, RAM, PING, SALIR");

            while (true) {
                System.out.print("Comando> ");
                if (!teclado.hasNextLine()) {
                    break;
                }
                String comando = teclado.nextLine().trim();

                if (comando.equalsIgnoreCase("SALIR")) {
                    break;
                }
                if (comando.isEmpty()) {
                    continue;
                }

                try {
                    byte[] datos = comando.getBytes(StandardCharsets.UTF_8);
                    socket.send(new DatagramPacket(datos, datos.length, direccion, PUERTO));

                    byte[] buffer = new byte[1024];
                    DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
                    socket.receive(respuesta);

                    String texto = new String(respuesta.getData(), 0, respuesta.getLength(),
                            StandardCharsets.UTF_8);
                    System.out.println("Respuesta: " + texto);

                } catch (SocketTimeoutException e) {
                    System.out.println("Error: Paquete UDP perdido o servidor inalcanzable");
                }
            }

        } catch (IOException e) {
            System.out.println("Error en el cliente: " + e.getMessage());
        }
    }
}
