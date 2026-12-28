package com.shopsphere.order;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "shopsphere.kafka.enabled", havingValue = "false", matchIfMissing = true)
class LocalOrderEvents implements OrderEvents {
    private static final Logger log = LoggerFactory.getLogger(LocalOrderEvents.class);

    @Override
    public void publish(CustomerOrder order) {
        log.info("order {} recorded without Kafka", order.getId());
    }
}
