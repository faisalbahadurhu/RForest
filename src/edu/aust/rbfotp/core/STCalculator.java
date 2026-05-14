package edu.aust.rbfotp.core;

/**
 * Computes observed service time and records it in the service-time hash table.
 */
public class STCalculator {
    private final ServiceTimeTable serviceTimeTable;

    public STCalculator(ServiceTimeTable serviceTimeTable) {
        this.serviceTimeTable = serviceTimeTable;
    }

    public void recordServiceTime(Request request) {
        String tag = request.getServiceTimeTag() == null ? request.getOperation() + "_ST" : request.getServiceTimeTag();
        serviceTimeTable.record(tag, request.measuredServiceTimeMs());
    }

    public double globalAverageServiceTimeMs() {
        return serviceTimeTable.globalAverageMs();
    }
}
