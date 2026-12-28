package com.shopsphere.order;

public interface OrderEvents {
    void publish(CustomerOrder order);
}
