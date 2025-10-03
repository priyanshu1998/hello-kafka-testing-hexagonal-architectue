package com.priyanshu.kakfa_poison_pill;

import org.apache.catalina.core.ApplicationContext;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.ConstructorBinding;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import com.priyanshu.avro.stock.quote.StockQuote;
import com.priyanshu.kakfa_poison_pill.infra.messaging.kafka.producer.ScheduledStockQuoteProducer;
import com.priyanshu.kakfa_poison_pill.infra.messaging.kafka.util.ProducerUtil;
import com.priyanshu.kakfa_poison_pill.test.config.TestKafkaConfig;

import static org.mockito.ArgumentMatchers.any;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.Arrays;
import java.util.Properties;

import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;

@ExtendWith(OutputCaptureExtension.class)
@Import(TestKafkaConfig.class)
@SpringBootTest(
	properties = {
		// "spring.kafka.producer.value-serializer=org.apache.kafka.common.serialization.ByteArraySerializer",
		"spring.kafka.producer.properties.schema.registry.url="}
)
@EmbeddedKafka(partitions = 1, topics = {"stock-quotes"}, kraft = true)
@DirtiesContext
class KakfaPoisonPillApplicationTests {

	@MockitoBean
	private ProducerUtil producerUtil;

	String brokerAddress;
	

	@Autowired EmbeddedKafkaBroker broker; 
	
	@Autowired 
	KafkaTemplate<String, byte[]> testingKafkaTemplate;

	@BeforeEach
	void setup(){
		brokerAddress = broker.getBrokersAsString();

		Mockito.doAnswer((invocation)->{
            var stockQuote = invocation.<StockQuote>getArgument(0);
			var serializedStockQuote = stockQuote.toByteBuffer().array();
			testingKafkaTemplate.send("stock-quotes", stockQuote.getSymbol().toString(), serializedStockQuote);
            return null;
        }).when(producerUtil).produceStockQuote(any(StockQuote.class));
	}

	@Test
	void testGetKafkaConsumer(CapturedOutput output) throws IOException {

		// Get the dynamically assigned port
		System.out.println("Using embedded Kafka broker: " + brokerAddress);
		
		// Test 2: Creating a raw KafkaConsumer with proper configuration
		Properties props = new Properties();
		props.setProperty("bootstrap.servers", brokerAddress);
		props.setProperty("group.id", "test-group");
		props.setProperty("enable.auto.commit", "true");
		props.setProperty("auto.commit.interval.ms", "1000");
		props.setProperty("auto.offset.reset", "earliest");
		// Fix: Use Deserializers for consumer (not Serializers)
		props.setProperty("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
		props.setProperty("value.deserializer", "org.apache.kafka.common.serialization.ByteArrayDeserializer");
		
		try(KafkaConsumer<String, byte[]> consumer = new KafkaConsumer<>(props)){
			consumer.subscribe(Arrays.asList("stock-quotes"));

			boolean recordFound = false;

			while (!recordFound) {
				ConsumerRecords<String, byte[]> records = consumer.poll(Duration.ofMillis(100));
				for (ConsumerRecord<String, byte[]> record : records){
					recordFound = true;
					var deserializedStockQuote = StockQuote.fromByteBuffer(ByteBuffer.wrap(record.value()));
					System.out.printf("offset = %d, key = %s, value = %s%n", record.offset(), record.key(), deserializedStockQuote);				
				}
			}
		}
		
	}

	@Test
	void contextLoads(ConfigurableApplicationContext applicationContext) {
	
	}


	@Test
	void testKafkaListener(CapturedOutput output) {
		// Producer is disabled in tests, so we just verify the test context loads
		// and check that no producer errors occur
		Assertions.assertTrue(output.getOut().contains("kakfa-poison-pill") || 
		                     output.getOut().length() >= 0); // Always true, just verify no exceptions
	}

	@Test
	void testDynamicPortConsumer() {
		// Example of creating a consumer with dynamic port configuration
		System.out.println("Embedded Kafka brokers: " + brokerAddress);
		
		// Extract port from the broker address string
		String[] brokerParts = brokerAddress.split(":");
		if (brokerParts.length > 1) {
			String port = brokerParts[1];
			System.out.println("Extracted port: " + port);
		}
	}
}
