package com.spandev.dating.entity.ticket;

import com.spandev.dating.converter.ticket.ReportedContentTypeConverter;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.ticket.ReportedContentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import static com.spandev.dating.constant.Constants.MESSAGE;
import static com.spandev.dating.constant.Constants.PHOTO;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@DiscriminatorValue("1")
public class ComplaintTicket extends Ticket {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reported_user")
    private User reportedUser;

    @Convert(converter = ReportedContentTypeConverter.class)
    @Column(name = "reported_content_type")
    private ReportedContentType reportedContentType;

    @Column(name = "reported_content_id")
    private Long reportedContentId;

    @Column(name = "content", length = 2000)
    private String content;

    @PrePersist
    @PreUpdate
    private void validate() {

        if (getCategory() == null) {
            throw new IllegalStateException("Complaint ticket must have category");
        }
        if ((PHOTO.equals(getReportedContentType().getName()) || MESSAGE.equals(getReportedContentType().getName())) &&
                getReportedContentId() == null) {
            throw new IllegalStateException("Complaint with PHOTO or MESSAGE content type requires reportedContentId");
        }
        if (MESSAGE.equals(getReportedContentType().getName()) && getContent() == null) {
            throw new IllegalStateException("Complaint with MESSAGE type requires content not empty");
        }
    }
}
