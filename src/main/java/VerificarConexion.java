import com.rabbitmq.client.ConnectionFactory;
import java.net.Socket;

public class VerificarConexion {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5672;
        
        System.out.println("Verificando conexión a " + host + ":" + port);
        
        // Verificar si el puerto está accesible
        try (Socket socket = new Socket(host, port)) {
            System.out.println("✓ Conexión TCP exitosa al puerto " + port);
        } catch (Exception e) {
            System.err.println("✗ No se puede conectar al puerto " + port);
            System.err.println("Asegúrate de que RabbitMQ esté ejecutándose");
            return;
        }
        
        // Verificar credenciales de RabbitMQ
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername("guest");
        factory.setPassword("guest");
        
        try {
            factory.newConnection();
            System.out.println("✓ Autenticación con RabbitMQ exitosa");
        } catch (Exception e) {
            System.err.println("✗ Error de autenticación con RabbitMQ");
            System.err.println("Mensaje: " + e.getMessage());
        }
    }
}