package com.comp5348.group06.onlinestore.model;

import com.comp5348.group06.onlinestore.status.LogEnum;
import com.comp5348.group06.onlinestore.status.PaymentEnum;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

/*
Log information about interactions with external services.
 */
@Getter
@NoArgsConstructor
@Entity
public class Log {
    @Id
    @GeneratedValue
    private long logId;

    @Version
    private int version;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LogEnum.LogLevel logLevel;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private String source;

    @Column
    private String requestId;

    @Column
    private String additionalInfo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LogEnum.ActionType actionType;

    //constructor
    public Log(LogEnum.LogLevel logLevel, String message, String source,
               String requestId, String additionalInfo, LogEnum.ActionType actionType) {
        this.logLevel = logLevel;
        this.message = message;
        this.source = source;
        this.requestId = requestId;
        this.additionalInfo = additionalInfo;
        this.actionType = actionType;
    }

    //methods
    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }

}
