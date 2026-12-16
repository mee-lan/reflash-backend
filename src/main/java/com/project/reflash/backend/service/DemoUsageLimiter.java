package com.project.reflash.backend.service;

import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.Semaphore;

@Component
public class DemoUsageLimiter {
    private final Semaphore ai = new Semaphore(1);
    private int aiRequests;
    private int uploads;
    public synchronized void claimAi() {
        if (aiRequests >= 20 || !ai.tryAcquire()) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,
                "The shared demo AI limit has been reached. Please use manual cards.");
        aiRequests++;
    }
    public void releaseAi() { ai.release(); }
    public synchronized void claimUpload() {
        if (uploads >= 10) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "The shared demo upload limit has been reached.");
        uploads++;
    }
}
