package com.shopsphere.order;

import com.amazonaws.services.schemaregistry.utils.AWSSchemaRegistryConstants;
import java.util.Properties;
import org.apache.avro.Schema;
import org.apache.avro.generic.GenericData;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import com.amazonaws.services.schemaregistry.serializers.avro.AWSKafkaAvroSerializer;

@Component
@ConditionalOnProperty(name = "shopsphere.kafka.enabled", havingValue = "true")
class MskOrderEvents implements OrderEvents {
    private static final String SCHEMA = """
            {"type":"record","name":"OrderEvent","namespace":"com.shopsphere.order.avro","fields":[
              {"name":"orderId","type":"string"},{"name":"userId","type":"string"},
              {"name":"amount","type":"string"},{"name":"status","type":"string"}]}
            """;
    private final KafkaProducer<String, GenericRecord> producer;
    private final String topic;
    private final Schema schema = new Schema.Parser().parse(SCHEMA);

    MskOrderEvents(@Value("${shopsphere.kafka.bootstrap}") String bootstrap,
                   @Value("${shopsphere.kafka.registry}") String registry,
                   @Value("${shopsphere.kafka.region}") String region,
                   @Value("${shopsphere.kafka.topic}") String topic) {
        this.topic = topic;
        Properties properties = new Properties();
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, AWSKafkaAvroSerializer.class.getName());
        properties.put("security.protocol", "SASL_SSL");
        properties.put("sasl.mechanism", "AWS_MSK_IAM");
        properties.put("sasl.jaas.config", "software.amazon.msk.auth.iam.IAMLoginModule required;");
        properties.put("sasl.client.callback.handler.class", "software.amazon.msk.auth.iam.IAMClientCallbackHandler");
        properties.put(AWSSchemaRegistryConstants.AWS_REGION, region);
        properties.put(AWSSchemaRegistryConstants.REGISTRY_NAME, registry);
        properties.put(AWSSchemaRegistryConstants.DATA_FORMAT, "AVRO");
        properties.put(AWSSchemaRegistryConstants.SCHEMA_AUTO_REGISTRATION_SETTING, "false");
        this.producer = new KafkaProducer<>(properties);
    }

    @Override
    public void publish(CustomerOrder order) {
        GenericRecord record = new GenericData.Record(schema);
        record.put("orderId", order.getId());
        record.put("userId", order.getUserId());
        record.put("amount", order.getAmount().toPlainString());
        record.put("status", order.getStatus());
        producer.send(new ProducerRecord<>(topic, order.getId(), record));
    }
}
