package com.zuev.gpsgateway.converter;

import com.zuev.gpsgateway.model.lime.LimeSetDataIntervalCommand;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.messaging.converter.MessageConversionException;

import java.lang.reflect.Type;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class CommandMessageConverterTest {
    private final CommandMessageConverter converter = new CommandMessageConverter();

    @Test
    public void commandShouldBeConverted() {
        GenericData.Record givenValue = record("LimeSetDataIntervalCommand", "int", 60);

        Object actual = converter.toMessage(new ConsumerRecord<>("commands", 0, 0, 1L, givenValue),
                null, null, LimeSetDataIntervalCommand.class).getPayload();

        assertEquals(new LimeSetDataIntervalCommand(60), actual);
    }

    @ParameterizedTest
    @MethodSource("invalidCommandShouldBeRejectedMethodSource")
    public void invalidCommandShouldBeRejected(Object givenValue, Type givenType) {
        ConsumerRecord<Long, Object> givenRecord = new ConsumerRecord<>("commands", 0, 0, 1L, givenValue);

        assertThrows(MessageConversionException.class,
                () -> converter.toMessage(givenRecord, null, null, givenType));
    }

    private static Stream<Arguments> invalidCommandShouldBeRejectedMethodSource() {
        return Stream.of(
                Arguments.of(null, LimeSetDataIntervalCommand.class),
                Arguments.of("not an Avro record", LimeSetDataIntervalCommand.class),
                Arguments.of(record("OtherCommand", "int", 60), LimeSetDataIntervalCommand.class),
                Arguments.of(record("LimeSetDataIntervalCommand", "string", "60"), LimeSetDataIntervalCommand.class),
                Arguments.of(record("LimeSetDataIntervalCommand", "int", 60), String.class)
        );
    }

    private static GenericData.Record record(String name, String secondsType, Object seconds) {
        Schema schema = new Schema.Parser().parse("""
                {"type":"record","name":"%s","namespace":"com.zuev.gpsgateway.model.lime",
                 "fields":[{"name":"seconds","type":"%s"}]}
                """.formatted(name, secondsType));
        GenericData.Record value = new GenericData.Record(schema);
        value.put("seconds", seconds);
        return value;
    }
}
