package edu.aust.rbfotp.core;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

public class Request {
    private static final AtomicLong ID_SEQUENCE = new AtomicLong(0);

    private final long id;
    private final Instant createdAt;
    private final String operation;
    private final int estimatedServiceTimeMs;
    private volatile RequestStatus status;
    private volatile long receivedNanoTime;
    private volatile long executionStartNanoTime;
    private volatile long executionEndNanoTime;
    private volatile String serviceTimeTag;

    public Request(String operation, int estimatedServiceTimeMs) {
        this.id = ID_SEQUENCE.incrementAndGet();
        this.createdAt = Instant.now();
        this.operation = Objects.requireNonNullElse(operation, "default");
        this.estimatedServiceTimeMs = Math.max(1, estimatedServiceTimeMs);
        this.status = RequestStatus.NEW;
    }

    public long getId() { return id; }
    public Instant getCreatedAt() { return createdAt; }
    public String getOperation() { return operation; }
    public int getEstimatedServiceTimeMs() { return estimatedServiceTimeMs; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public long getReceivedNanoTime() { return receivedNanoTime; }
    public void setReceivedNanoTime(long receivedNanoTime) { this.receivedNanoTime = receivedNanoTime; }
    public long getExecutionStartNanoTime() { return executionStartNanoTime; }
    public void setExecutionStartNanoTime(long executionStartNanoTime) { this.executionStartNanoTime = executionStartNanoTime; }
    public long getExecutionEndNanoTime() { return executionEndNanoTime; }
    public void setExecutionEndNanoTime(long executionEndNanoTime) { this.executionEndNanoTime = executionEndNanoTime; }
    public String getServiceTimeTag() { return serviceTimeTag; }
    public void setServiceTimeTag(String serviceTimeTag) { this.serviceTimeTag = serviceTimeTag; }

    public long measuredServiceTimeMs() {
        if (executionStartNanoTime <= 0 || executionEndNanoTime <= executionStartNanoTime) {
            return estimatedServiceTimeMs;
        }
        return (executionEndNanoTime - executionStartNanoTime) / 1_000_000L;
    }

    @Override
    public String toString() {
        return "Request{" +
                "id=" + id +
                ", operation='" + operation + '\'' +
                ", estimatedServiceTimeMs=" + estimatedServiceTimeMs +
                ", status=" + status +
                ", tag='" + serviceTimeTag + '\'' +
                '}';
    }
}
