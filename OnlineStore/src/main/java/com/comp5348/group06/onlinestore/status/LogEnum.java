package com.comp5348.group06.onlinestore.status;

public class LogEnum {
    public enum LogLevel {
        INFO,
        WARN,
        ERROR,
        DEBUG;
    }

    public enum ActionType {
        CREATE,
        UPDATE,
        DELETE,
        RETRIEVE,
        LOGIN,
        LOGOUT,
        ERROR;
    }


}
