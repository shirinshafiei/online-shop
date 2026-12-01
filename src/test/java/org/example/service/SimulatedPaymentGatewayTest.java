package org.example.service;

import org.example.service.adapter.SimulatedPaymentGateway;
import org.example.service.port.PaymentGateway;

class SimulatedPaymentGatewayTest extends PaymentGatewayContractTest {

    @Override
    protected PaymentGateway createGateway() {
        return new SimulatedPaymentGateway();
    }
}
