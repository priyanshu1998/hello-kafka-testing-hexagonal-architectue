package com.priyanshu.kakfa_poison_pill.infra.messaging.kafka;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;

import com.priyanshu.kakfa_poison_pill.application.generator.stock.RandomStockQuoteGenerator;
import com.priyanshu.kakfa_poison_pill.infra.messaging.kafka.producer.ScheduledStockQuoteProducer;
import com.priyanshu.kakfa_poison_pill.infra.messaging.kafka.util.ProducerUtil;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class KafkaProducerConfiguration {

    @Bean
    @Conditional(KafkaConditions.OnKafkaProducerEnabled.class)
    public ScheduledStockQuoteProducer scheduledStockQuoteProducer(ProducerUtil producerUtil, RandomStockQuoteGenerator generator) {
        log.info("Creating ScheduledStockQuoteProducer");
        return new ScheduledStockQuoteProducer(producerUtil, generator);
    }
}
