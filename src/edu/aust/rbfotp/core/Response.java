package edu.aust.rbfotp.core;

import java.time.Instant;

public class Response {
    private final long requestId;
    private final RequestStatus finalStatus;
    private final String message;
    private final long serviceTimeMs;
    private final Instant completedAt;

    public Response(long requestId, RequestStatus finalStatus, String message, long serviceTimeMs) {
        this.requestId = requestId;
        this.finalStatus = finalStatus;
        this.message = message;
        this.serviceTimeMs = serviceTimeMs;
        this.completedAt = Instant.now();
    }

    public long getRequestId() { return requestId; }
    public RequestStatus getFinalStatus() { return finalStatus; }
    public String getMessage() { return message; }
    public long getServiceTimeMs() { return serviceTimeMs; }
    public Instant getCompletedAt() { return completedAt; }

    @Override
    public String toString() {
        return "Response{" +
                "requestId=" + requestId +
                ", finalStatus=" + finalStatus +
                ", message='" + message + '\'' +
                ", serviceTimeMs=" + serviceTimeMs +
                '}';
    }
}
