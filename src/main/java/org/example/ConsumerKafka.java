package org.example;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.time.Duration;
import java.util.List;
import java.util.Map;

public class ConsumerKafka {
    public static void main(String[] args) {
        Map<String, Object> properties = new java.util.HashMap<>(Map.of());

        //todo Aponta para a porta 9092 para consumir
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,"kafka:9092");

        //todo cria descerialização da chave e do valor
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());

        //todo atribui um id do grupo
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "grupo1");

        try(KafkaConsumer<String, String> consumer = new KafkaConsumer<>(properties)){
            //todo indica qual o tópico será consumido
            consumer.subscribe(List.of("topicTesteSegunda"));

            //todo cria um tempo para aguardar pelas mensagens publicadas no tópico apontado
            ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(2));

            for (ConsumerRecord<String, String> record: records){
                System.out.println(record.value());
            }
            System.out.println("Fim!");

        }

    }
}
