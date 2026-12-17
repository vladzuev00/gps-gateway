package com.zuev.gpsgateway.converter;

import com.zuev.gpsgateway.model.lime.LimeSetDataIntervalCommand;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.support.converter.MessagingMessageConverter;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.stereotype.Component;

import java.lang.reflect.Type;

@Component
public final class CommandMessageConverter extends MessagingMessageConverter {

    @Override
    protected Object extractAndConvertValue(ConsumerRecord<?, ?> record, Type type) {
        if (type != LimeSetDataIntervalCommand.class
                || !(record.value() instanceof GenericRecord source)
                || !LimeSetDataIntervalCommand.class.getName().equals(source.getSchema().getFullName())) {
            throw new MessageConversionException("Unsupported command schema or target type");
        }
        if (source.getSchema().getField("seconds") == null || !(source.get("seconds") instanceof Integer seconds)) {
            throw new MessageConversionException("Command must contain an integer seconds field");
        }
        return new LimeSetDataIntervalCommand(seconds);
    }
}
