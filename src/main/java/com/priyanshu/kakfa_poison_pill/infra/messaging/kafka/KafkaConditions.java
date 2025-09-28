package com.priyanshu.kakfa_poison_pill.infra.messaging.kafka;

import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

public class KafkaConditions {

    public static class OnKafkaProducerEnabled implements Condition {

        @Override
        public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
            var producerEnabled = context.getEnvironment().getProperty("kafka.producer.enabled");
            return "true".equalsIgnoreCase(producerEnabled);
        }

    }

}
