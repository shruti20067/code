package lab_exam_one_bit_ARQ;
import java.net.*;

public class Receiver {
    public static void main(String[] args) throws Exception {

        DatagramSocket socket = new DatagramSocket(8080);

        int expected = 0;

        boolean dropAck = true;

        System.out.println("Receiver started...");

        while (true) {

            byte[] buffer = new byte[1024];

            DatagramPacket packet = new DatagramPacket(
                buffer, buffer.length
            );

            socket.receive(packet);

            String frame = new String(
                packet.getData(), 0, packet.getLength()
            );

            int seq = frame.charAt(0) - '0';

            if (seq == expected) {

                System.out.println("Received: " + frame);

                expected = 1 - expected;

            } else {

                System.out.println("Duplicate frame discarded");
            }

            // Simulate ACK loss once
            if (dropAck) {
                System.out.println("ACK intentionally lost");
                dropAck = false;
                continue;
            }

            String ack = "ACK" + seq;

            byte[] data = ack.getBytes();

            DatagramPacket reply = new DatagramPacket(
                data, data.length,
                packet.getAddress(),
                packet.getPort()
            );

            socket.send(reply);

            System.out.println("Sent: " + ack);
           
        }
    }
}