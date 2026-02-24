package org.example;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;

import java.util.Properties;

public class EnvioKafka {
    public static void main(String[] args) {
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, "kafka:9092");
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());


        //todo Se conecta ao Kafka e produz eventos enviando valores
        try (KafkaProducer<String, String> producer = new KafkaProducer<>(properties);) {
            //todo esse é um dos registros que será enviado ao kafka
            ProducerRecord<String, String> record = new ProducerRecord<String, String>("topicTesteSegunda", "Valor de teste");
           //todo realiza o envio
            producer.send(record);
        }
    }
}
