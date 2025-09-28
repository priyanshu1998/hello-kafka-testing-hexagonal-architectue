package com.priyanshu.kakfa_poison_pill.application.generator;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.priyanshu.kakfa_poison_pill.application.generator.stock.RandomStockQuoteGenerator;

@Configuration
public class GeneratorConfiguration {
    
    @Bean
    RandomStockQuoteGenerator randomStockQuoteGenerator(){
        return new RandomStockQuoteGenerator();
    }
}
