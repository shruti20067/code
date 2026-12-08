package lab_exam_one_bit_ARQ;
import java.net.*;
import java.util.Scanner;

public class Sender {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket();

        // Timeout of 2 seconds
        socket.setSoTimeout(2000);

        InetAddress ip = InetAddress.getByName("127.0.0.1");

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of frames: ");
        int n = sc.nextInt();

        int seq = 0;

        for (int i = 1; i <= n; i++) {

            String frame = seq + ":Frame " + i;

            byte[] data = frame.getBytes();

            DatagramPacket packet = new DatagramPacket(
                data, data.length, ip, 8080
            );

            while (true) {

                socket.send(packet);

                System.out.println("Sent: " + frame);

                try {
                    byte[] buffer = new byte[1024];

                    DatagramPacket ack = new DatagramPacket(
                        buffer, buffer.length
                    );

                    socket.receive(ack);

                    String reply = new String(
                        ack.getData(), 0, ack.getLength()
                    );

                    if (reply.equals("ACK" + seq)) {

                        System.out.println("Received: " + reply);

                        seq = 1 - seq;
                        break;
                    }

                } catch (SocketTimeoutException e) {

                    System.out.println("Timeout! Retransmitting...");
                }
            }
        }

        socket.close();
        sc.close();
    }
}