package com.stripe.iads.engine;

import com.stripe.iads.model.LogEntry;
import com.stripe.iads.model.RequestStatus;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

public class AlertEngine {
    private static final double RESOLUTION_THRESHOLD = 0.05;
    private static final double RESOLUTION_WINDOW_SECs = 60;
    private static final int MAX_WINDOW_SIZE = 100;
    private static final double ALERT_THRESHOLD = 0.20;
    private SystemState systemState;
    private LocalTime resolutionWindowStart = null;
    private int errorCountInWindow;
    private Deque<LogEntry> window = new ArrayDeque<>();

    public AlertEngine() {
        this.errorCountInWindow = 0;
        this.systemState = SystemState.HEALTHY;
    }



    public Optional<AlertStatus> evaluateLog(LogEntry entry){
        if(window.size() == MAX_WINDOW_SIZE){
            LogEntry removedEntry = window.remove();
            if(removedEntry.status().equals(RequestStatus.ERROR)){
                errorCountInWindow--;
            }
        }
        window.add(entry);

        if(RequestStatus.ERROR.equals(entry.status())){
            ++errorCountInWindow;
            if(systemState.equals(SystemState.HEALTHY) &&
                    (double)errorCountInWindow / window.size() > ALERT_THRESHOLD){
                systemState = SystemState.ALERTING;
                return Optional.of(AlertStatus.ALERTING);
            }
        }

        if(systemState.equals(SystemState.ALERTING)){
            double errorRate = (double)errorCountInWindow / window.size();
            if(errorRate<RESOLUTION_THRESHOLD){
                if(resolutionWindowStart != null &&
                        Duration.between(resolutionWindowStart, entry.time()).getSeconds() >= RESOLUTION_WINDOW_SECs){
                    systemState = SystemState.HEALTHY;
                    resolutionWindowStart = null;
                    return Optional.of(AlertStatus.RESOLVED);
                }
                else {
                    if(resolutionWindowStart == null)
                        resolutionWindowStart = entry.time();
                }
            }
            else {
                resolutionWindowStart = null;
            }
        }
        return Optional.empty();
    }
}
