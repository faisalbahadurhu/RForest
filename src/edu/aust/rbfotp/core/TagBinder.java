package edu.aust.rbfotp.core;

/**
 * Binds a service-time tag to each request and connects that tag to the request.
 * This follows the Tag_Binder block in the architecture figure.
 */
public class TagBinder {
    private final ServiceTimeTable serviceTimeTable;

    public TagBinder(ServiceTimeTable serviceTimeTable) {
        this.serviceTimeTable = serviceTimeTable;
    }

    public String bind(Request request) {
        String tag = request.getOperation() + "_ST";
        request.setServiceTimeTag(tag);
        serviceTimeTable.getOrCreate(tag);
        return tag;
    }
}
