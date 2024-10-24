package com.comp5348.group06.onlinestore.dto;

import com.comp5348.group06.onlinestore.model.Log;
import com.comp5348.group06.onlinestore.status.LogEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LogDTO {
    private long logId;
    private LocalDateTime timestamp;
    private LogEnum.LogLevel logLevel;
    private String message;
    private String source;
    private String requestId;
    private String additionalInfo;
    private LogEnum.ActionType actionType;

    public LogDTO(Log logEntity) {
        this.logId = logEntity.getLogId();
        this.timestamp = logEntity.getTimestamp();
        this.logLevel = logEntity.getLogLevel();
        this.message = logEntity.getMessage();
        this.source = logEntity.getSource();
        this.requestId = logEntity.getRequestId();
        this.additionalInfo = logEntity.getAdditionalInfo();
        this.actionType = logEntity.getActionType();
    }

}
