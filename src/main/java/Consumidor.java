import com.rabbitmq.client.*;
import com.google.gson.Gson;
import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class Consumidor {
    private static final String EXCHANGE_NAME = "componentes_exchange";
    private static final String ROUTING_KEY = "componentes_routing_key";
    private static final String HOST = "localhost";
    private static final int PORT = 5672;
    private static final String USERNAME = "guest";
    private static final String PASSWORD = "guest";
    private static final Gson gson = new Gson();

    public static void main(String[] args) {
        ConnectionFactory factory = new ConnectionFactory();
        
        try {
            // Configurar conexión
            factory.setHost(HOST);
            factory.setPort(PORT);
            factory.setUsername(USERNAME);
            factory.setPassword(PASSWORD);
            factory.setConnectionTimeout(30000);
            factory.setAutomaticRecoveryEnabled(true);

            System.out.println("Intentando conectar a RabbitMQ en: " + HOST + ":" + PORT);
            
            Connection connection = factory.newConnection();
            Channel channel = connection.createChannel();
            
            // Configurar exchange y cola
            channel.exchangeDeclare(EXCHANGE_NAME, "direct", true);
            String queueName = channel.queueDeclare().getQueue();
            channel.queueBind(queueName, EXCHANGE_NAME, ROUTING_KEY);
            
            System.out.println("Conectado exitosamente a RabbitMQ");
            System.out.println("Esperando componentes. Presiona CTRL+C para salir");

            // Configurar consumidor
            DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                String jsonComponente = new String(delivery.getBody(), "UTF-8");
                System.out.println("JSON recibido: " + jsonComponente);
                
                // Convertir JSON a objeto Componente
                Componente componente = gson.fromJson(jsonComponente, Componente.class);
                
                System.out.println("Componente convertido:");
                System.out.println("  ID: " + componente.getIdComponente());
                System.out.println("  Descripción: " + componente.getDescripcion());
                System.out.println("  Marca: " + componente.getMarca());
                System.out.println("  Modelo: " + componente.getModelo());
                System.out.println("  Costo: " + componente.getCosto());
                System.out.println("  Precio base: " + componente.getPrecio_base());
                System.out.println("  Tipo: " + componente.getTipo());
                System.out.println("----------------------------------------");
            };
            
            channel.basicConsume(queueName, true, deliverCallback, consumerTag -> {});
            
            // Mantener el programa en ejecución
            while (true) {
                Thread.sleep(1000);
            }
            
        } catch (IOException e) {
            System.err.println("Error de E/S: " + e.getMessage());
            System.err.println("Verifica:");
            System.err.println("1. Que RabbitMQ esté ejecutándose");
            System.err.println("2. Que las credenciales sean correctas");
            System.err.println("3. Que el firewall no bloquee el puerto 5672");
        } catch (TimeoutException e) {
            System.err.println("Timeout de conexión: " + e.getMessage());
            System.err.println("El servidor no respondió en el tiempo esperado");
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}