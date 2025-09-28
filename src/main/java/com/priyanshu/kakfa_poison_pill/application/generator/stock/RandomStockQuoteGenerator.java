package com.priyanshu.kakfa_poison_pill.application.generator.stock;

import java.math.BigDecimal;
import java.time.Instant;

import com.priyanshu.avro.stock.quote.StockQuote;

public class RandomStockQuoteGenerator extends AbstractRandomStockQuoteGenerator {

    public StockQuote generate() {
        Instrument randomInstrument = pickRandomInstrument();
        BigDecimal randomPrice = generateRandomPrice();
        return new StockQuote(randomInstrument.getSymbol(), randomInstrument.getExchange(), randomPrice.toPlainString(),
            randomInstrument.getCurrency(), randomInstrument.getSymbol() + " stock", Instant.now());
    }
}