package com.zuev.gpsgateway.consumer;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
import com.zuev.gpsgateway.model.lime.LimeSetDataIntervalCommand;
import com.zuev.gpsgateway.service.CommandService;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.listener.AcknowledgingConsumerAwareMessageListener;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.MessageListenerContainer;
import org.springframework.kafka.listener.ListenerExecutionFailedException;
import org.springframework.kafka.listener.adapter.RecordMessagingMessageListenerAdapter;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import static io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@TestPropertySource(properties = {
        "KAFKA_BOOTSTRAP_SERVERS=localhost:9092",
        "KAFKA_SCHEMA_REGISTRY_URL=mock://command-listener-test"
})
public final class CommandListenerTest extends AbstractSpringBootTest {

    @Autowired
    private KafkaListenerEndpointRegistry registry;

    @Autowired
    private ConcurrentKafkaListenerContainerFactory<Long, GenericRecord> commandKafkaListenerContainerFactory;

    @MockitoBean
    private CommandService commandService;

    @Test
    @SuppressWarnings("unchecked")
    public void commandShouldBeAcknowledgedAfterWriteCompletes() {
        MessageListenerContainer container = registry.getListenerContainer("commandConsumer");
        assertNotNull(container);
        assertFalse(container.isRunning());
        assertEquals("gps-gateway-commands-test", container.getGroupId());
        assertEquals(ContainerProperties.AckMode.MANUAL, container.getContainerProperties().getAckMode());
        assertTrue(container.getContainerProperties().isAsyncAcks());
        var listener = (AcknowledgingConsumerAwareMessageListener<Long, GenericRecord>)
                container.getContainerProperties().getMessageListener();
        Schema schema = new Schema.Parser().parse("""
                {"type":"record","name":"LimeSetDataIntervalCommand",
                 "namespace":"com.zuev.gpsgateway.model.lime",
                 "fields":[{"name":"seconds","type":"int"}]}
                """);
        GenericRecord value = new GenericData.Record(schema);
        value.put("seconds", 60);
        GenericRecord decoded = serializeAndDeserialize(value);
        ConsumerRecord<Long, GenericRecord> record = new ConsumerRecord<>("tracker.commands", 0, 0, 1L, decoded);
        CompletableFuture<Void> writeFuture = new CompletableFuture<>();
        when(commandService.sendAsync(1L, new LimeSetDataIntervalCommand(60))).thenReturn(writeFuture);
        Acknowledgment acknowledgment = mock(Acknowledgment.class);
        when(acknowledgment.isOutOfOrderCommit()).thenReturn(true);

        listener.onMessage(record, acknowledgment, null);

        verify(commandService).sendAsync(1L, new LimeSetDataIntervalCommand(60));
        verify(acknowledgment, never()).acknowledge();
        writeFuture.complete(null);
        verify(acknowledgment).acknowledge();
    }

    private GenericRecord serializeAndDeserialize(GenericRecord value) {
        var config = commandKafkaListenerContainerFactory.getConsumerFactory().getConfigurationProperties();
        try (KafkaAvroSerializer serializer = new KafkaAvroSerializer();
             KafkaAvroDeserializer deserializer = new KafkaAvroDeserializer()) {
            serializer.configure(java.util.Map.of(SCHEMA_REGISTRY_URL_CONFIG, config.get(SCHEMA_REGISTRY_URL_CONFIG)), false);
            deserializer.configure(config, false);
            return (GenericRecord) deserializer.deserialize("tracker.commands", serializer.serialize("tracker.commands", value));
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void failedWriteShouldBePassedToContainerErrorHandling() {
        MessageListenerContainer container = registry.getListenerContainer("commandConsumer");
        assertNotNull(container);
        var listener = (RecordMessagingMessageListenerAdapter<Long, GenericRecord>)
                container.getContainerProperties().getMessageListener();
        BiConsumer<ConsumerRecord<Long, GenericRecord>, RuntimeException> failureCallback = mock(BiConsumer.class);
        listener.setCallbackForAsyncFailure(failureCallback);
        Schema schema = new Schema.Parser().parse("""
                {"type":"record","name":"LimeSetDataIntervalCommand",
                 "namespace":"com.zuev.gpsgateway.model.lime",
                 "fields":[{"name":"seconds","type":"int"}]}
                """);
        GenericRecord value = new GenericData.Record(schema);
        value.put("seconds", 60);
        ConsumerRecord<Long, GenericRecord> record = new ConsumerRecord<>("tracker.commands", 0, 0, 1L, value);
        CompletableFuture<Void> writeFuture = new CompletableFuture<>();
        when(commandService.sendAsync(1L, new LimeSetDataIntervalCommand(60))).thenReturn(writeFuture);
        Acknowledgment acknowledgment = mock(Acknowledgment.class);
        when(acknowledgment.isOutOfOrderCommit()).thenReturn(true);
        RuntimeException givenException = new IllegalStateException("Write failed");

        listener.onMessage(record, acknowledgment, null);
        writeFuture.completeExceptionally(givenException);

        verify(failureCallback).accept(same(record), argThat(exception ->
                exception instanceof ListenerExecutionFailedException && exception.getCause() == givenException));
    }
}
