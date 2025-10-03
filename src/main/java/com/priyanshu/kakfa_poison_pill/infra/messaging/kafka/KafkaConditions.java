package com.priyanshu.kakfa_poison_pill.infra.messaging.kafka;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class KafkaConditions {

    public static class OnKafkaProducerEnabled implements Condition {

        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            var producerEnabled = context.getEnvironment().getProperty("kafka.producer.enabled");
            log.info("kafka.producer.enabled: {}", producerEnabled);

            return "true".equalsIgnoreCase(producerEnabled);
        }

    }

}
