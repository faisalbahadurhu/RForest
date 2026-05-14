package edu.aust.rbfotp.core;

/**
 * Entry point for incoming requests. It marks each request as received.
 */
public class Receiver {
    public Request receive(Request request) {
        request.setReceivedNanoTime(System.nanoTime());
        request.setStatus(RequestStatus.QUEUED);
        return request;
    }
}
