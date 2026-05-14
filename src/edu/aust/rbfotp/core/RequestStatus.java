package edu.aust.rbfotp.core;

public enum RequestStatus {
    NEW,
    QUEUED,
    RUNNING,
    COMPLETED,
    THROTTLED,
    REJECTED,
    FAILED
}
