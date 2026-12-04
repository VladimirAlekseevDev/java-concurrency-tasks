package dev.interview;

interface KafkaProducer {

    void send(String topic, String key, String payloadJson);
}
