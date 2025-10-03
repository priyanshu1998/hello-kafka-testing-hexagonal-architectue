package com.priyanshu.kakfa_poison_pill.infra.messaging.kafka.util;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.priyanshu.avro.stock.quote.StockQuote;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class ProducerUtil {

    private final KafkaTemplate<String, StockQuote> kafkaTemplate;

    public ProducerUtil(KafkaTemplate<String, StockQuote> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void produceStockQuote(StockQuote stockQuote) {
        kafkaTemplate.send("stock-quotes", stockQuote.getSymbol().toString(), stockQuote);
    }

    @PostConstruct
    void afterSetup(){
        log.info(kafkaTemplate.toString());
    }
}
