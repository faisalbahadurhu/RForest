package edu.aust.rbfotp.core;

import java.util.function.Consumer;

/**
 * Sends responses to a downstream consumer. In real PoolRunner integration,
 * replace the consumer with the actual network response path.
 */
public class ResponseSender {
    private final Consumer<Response> responseConsumer;

    public ResponseSender(Consumer<Response> responseConsumer) {
        this.responseConsumer = responseConsumer;
    }

    public void send(Response response) {
        if (responseConsumer != null) {
            responseConsumer.accept(response);
        }
    }
}
