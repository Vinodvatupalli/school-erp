package com.schoolerp.common.events;

public final class EventTopics {
    private EventTopics() {}

    public static final String ADMISSION_APPROVED = "admission.approved";
    public static final String STUDENT_ENROLLED = "student.enrolled";
    public static final String ATTENDANCE_ABSENT = "attendance.absent";
    public static final String FEE_INVOICE_CREATED = "fee.invoice-created";
    public static final String FEE_PAYMENT_RECEIVED = "fee.payment-received";
    public static final String EXAM_RESULTS_PUBLISHED = "exam.results-published";
    public static final String AUDIT_RECORDED = "audit.recorded";
}
