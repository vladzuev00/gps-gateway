package com.zuev.gpsgateway.service;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
import com.zuev.gpsgateway.model.Message;
import com.zuev.gpsgateway.properties.KafkaProperties;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.avro.generic.GenericRecord;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.context.TestPropertySource;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SuppressWarnings("SpringBootApplicationProperties")
@TestPropertySource(
        properties = {
                "KAFKA_BOOTSTRAP_SERVERS=localhost:9092",
                "KAFKA_SCHEMA_REGISTRY_URL=mock://gps-gateway-test"
        }
)
public final class MessageSerializationTest extends AbstractSpringBootTest {

    @Autowired
    @Qualifier("messageKafkaTemplate")
    private KafkaTemplate<Long, Message> kafkaTemplate;

    @Autowired
    private KafkaProperties kafkaProperties;

    @ParameterizedTest
    @MethodSource("messageShouldBeSerializedMethodSource")
    public void messageShouldBeSerialized(Message givenMessage) {
        Map<String, Object> givenConfig = kafkaTemplate.getProducerFactory().getConfigurationProperties();
        String givenTopic = kafkaProperties.topics().messages();
        try (KafkaAvroSerializer serializer = new KafkaAvroSerializer();
             KafkaAvroDeserializer deserializer = new KafkaAvroDeserializer()) {
            serializer.configure(givenConfig, false);
            Map<String, Object> readerConfig = new HashMap<>(givenConfig);
            readerConfig.put("schema.reflection", false);
            deserializer.configure(readerConfig, false);

            byte[] encoded = serializer.serialize(givenTopic, givenMessage);
            GenericRecord actual = (GenericRecord) deserializer.deserialize(givenTopic, encoded);

            assertEquals("tracker.messages.raw", givenTopic);
            assertEquals("com.zuev.gpsgateway.model.Message", actual.getSchema().getFullName());
            assertEquals(givenMessage.longitude(), actual.get("longitude"));
            assertEquals(givenMessage.latitude(), actual.get("latitude"));
            assertEquals(givenMessage.epochMillis(), actual.get("epochMillis"));
            assertEquals(givenMessage.speed(), actual.get("speed"));
            assertEquals(givenMessage.course(), actual.get("course"));
            assertEquals(givenMessage.altitude(), actual.get("altitude"));
            assertEquals(givenMessage.satelliteCount(), actual.get("satelliteCount"));
            assertEquals(givenMessage.hdop(), actual.get("hdop"));
            assertEquals(givenMessage.trackerId(), actual.get("trackerId"));
            Map<?, ?> actualParameters = (Map<?, ?>) actual.get("additionalParametersByNames");
            assertEquals(givenMessage.additionalParametersByNames(), actualParameters.entrySet().stream()
                    .collect(toMap(entry -> entry.getKey().toString(), entry -> entry.getValue().toString())));
        }
    }

    private static Stream<Arguments> messageShouldBeSerializedMethodSource() {
        return Stream.of(
                Arguments.of(new Message(27.5, 53.9, 1000, null, null, null, null, null, Map.of(), 1L)),
                Arguments.of(new Message(27.6, 54.0, 2000, 60.0, 90.0, 150.0, 8, 1.2,
                        Map.of("ignition", "1"), 2L))
        );
    }
}
