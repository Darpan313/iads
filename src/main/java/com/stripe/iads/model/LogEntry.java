package com.stripe.iads.model;

import java.time.LocalTime;

public record LogEntry(LocalTime time, RequestStatus status){
    public static LogEntry parse(String line){
        if(line == null || line.isEmpty()){
            throw new IllegalArgumentException("Empty log line");
        }
        String[] logTokens = line.split("\\s");
        LocalTime time = LocalTime.parse(logTokens[0]
                .replace("[", "").replace("]", ""));
        //validate RequestStatus - logTokens
        RequestStatus status = RequestStatus.valueOf(logTokens[1]);
        return new LogEntry(time, status);
    }
}
