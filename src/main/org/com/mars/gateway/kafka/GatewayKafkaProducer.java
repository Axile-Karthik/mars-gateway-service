package main.org.com.mars.gateway.kafka;

import org.apache.kafka.clients.producer.*;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Properties;

public class GatewayKafkaProducer {

    private static KafkaProducer<String, String> producer;

    public static void init() {

        if (producer != null) return;

        Properties props = new Properties();

        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "localhost:9092");
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        props.put(ProducerConfig.ACKS_CONFIG, "1");
        props.put(ProducerConfig.LINGER_MS_CONFIG, "5");
        props.put(ProducerConfig.BATCH_SIZE_CONFIG, "32768");

        producer = new KafkaProducer<>(props);

        System.out.println("✅ Kafka Producer Initialized");
    }

    public static void send(String topic, String key, String value) {

        producer.send(new ProducerRecord<>(topic, key, value), (metadata, exception) -> {

            if (exception != null) {
                System.err.println("Kafka send failed: " + exception.getMessage());
            }

        });
    }

    public static void close() {

        if (producer != null) {
            producer.flush();
            producer.close();
            System.out.println("🛑 Kafka Producer Closed");
        }
    }
}
