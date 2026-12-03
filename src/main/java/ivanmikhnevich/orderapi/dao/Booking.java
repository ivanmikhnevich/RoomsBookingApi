package ivanmikhnevich.orderapi.dao;

import ivanmikhnevich.orderapi.config.OfficeProperties;
import ivanmikhnevich.orderapi.enums.BookingStatus;
import ivanmikhnevich.orderapi.utils.DateTimeConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "owner_subject", nullable = false)
    private String ownerSubject;

    @Column(name = "start_at", nullable = false)
    private LocalDateTime startAt;

    @Column(name = "end_at", nullable = false)
    private LocalDateTime endAt;

    @Column(name = "attendees", nullable = false)
    private Integer attendees;

    @Column(name = "purpose", length = Integer.MAX_VALUE)
    private String purpose;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private BookingStatus status;

    @Version
    @ColumnDefault("0")
    @Column(name = "version", nullable = false)
    private Integer version;

    @CreationTimestamp
    @ColumnDefault("now()")
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @ColumnDefault("now()")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;


    public OffsetDateTime getOffsetDTStartAt(){
        return DateTimeConverter.toOffsetDateTime(startAt, getTimeZone());
    }

    public OffsetDateTime getOffsetDTEndAt(){
        return DateTimeConverter.toOffsetDateTime(endAt, getTimeZone());
    }

    private ZoneId getTimeZone(){
        OfficeProperties officeProperties = new OfficeProperties();
        return officeProperties.zoneId();
    }

}