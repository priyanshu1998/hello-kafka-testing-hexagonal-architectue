package com.priyanshu.kakfa_poison_pill.domain.stock;

import com.priyanshu.avro.stock.quote.StockQuote;

public interface StockQuoteService {
    void handle(StockQuote stockQuote);
}
