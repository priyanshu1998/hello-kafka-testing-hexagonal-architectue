package com.priyanshu.kakfa_poison_pill.infra.messaging.kafka.producer;

import org.springframework.scheduling.annotation.Scheduled;

import com.priyanshu.avro.stock.quote.StockQuote;
import com.priyanshu.kakfa_poison_pill.application.generator.stock.RandomStockQuoteGenerator;
import com.priyanshu.kakfa_poison_pill.infra.messaging.kafka.util.ProducerUtil;

import lombok.extern.slf4j.Slf4j;


@Slf4j
public class ScheduledStockQuoteProducer {

    private final ProducerUtil producerUtil;
    private final RandomStockQuoteGenerator generator;

    public ScheduledStockQuoteProducer(ProducerUtil producerUtil, RandomStockQuoteGenerator generator) {
        this.producerUtil = producerUtil;
        this.generator = generator;
    }

    @Scheduled(fixedRateString = "${kafka.producer.rate}")
    public void produce() {
        StockQuote stockQuote = generator.generate();
        log.info("Produced {}", stockQuote.toString());
        producerUtil.produceStockQuote(stockQuote);
    }
}
