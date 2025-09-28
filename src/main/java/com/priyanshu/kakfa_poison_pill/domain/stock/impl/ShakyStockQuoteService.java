package com.priyanshu.kakfa_poison_pill.domain.stock.impl;

import org.springframework.stereotype.Service;

import com.priyanshu.avro.stock.quote.StockQuote;
import com.priyanshu.kakfa_poison_pill.domain.stock.StockQuoteService;

@Service
public class ShakyStockQuoteService implements StockQuoteService {

    @Override
    public void handle(StockQuote stockQuote) {
        if ("KABOOM".equalsIgnoreCase(stockQuote.getSymbol().toString())) {
            throw new RuntimeException("Whoops something went wrong...");
        }
    }
}
