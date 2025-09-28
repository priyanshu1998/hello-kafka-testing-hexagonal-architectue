package com.priyanshu.kakfa_poison_pill.infra.rest;

import org.springframework.web.bind.annotation.RestController;

import com.priyanshu.avro.stock.quote.StockQuote;
import com.priyanshu.kakfa_poison_pill.infra.messaging.kafka.util.ProducerUtil;
import com.priyanshu.kakfa_poison_pill.infra.rest.request.StockQuoteRequest;

import java.time.Instant;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RestController
@RequestMapping("/api/quotes")
public class StockController {
private final ProducerUtil producerUtil;

    public StockController(ProducerUtil producerUtil) {
        this.producerUtil = producerUtil;
    }

    @PostMapping
    public void produce(@RequestBody StockQuoteRequest request) {
        StockQuote stockQuote = new StockQuote(request.getSymbol(), request.getExchange(), request.getTradeValue(), request.getCurrency(), request.getDescription(), Instant.now());
        producerUtil.produceStockQuote(stockQuote);
    }
}
