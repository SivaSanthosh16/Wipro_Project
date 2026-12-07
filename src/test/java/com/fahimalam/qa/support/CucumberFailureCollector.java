package com.fahimalam.qa.support;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestCaseStarted;
import io.cucumber.plugin.event.TestStepFinished;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class CucumberFailureCollector implements ConcurrentEventListener {

    private static final ConcurrentMap<String, Throwable> FAILURES = new ConcurrentHashMap<>();

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestCaseStarted.class, event ->
            FAILURES.remove(event.getTestCase().getId().toString()));
        publisher.registerHandlerFor(TestStepFinished.class, event -> {
            if (event.getResult().getStatus() == Status.FAILED && event.getResult().getError() != null) {
            FAILURES.put(event.getTestCase().getId().toString(),
                        event.getResult().getError());
            }
        });
    }

    public static Throwable failureFor(String scenarioId) {
        return FAILURES.get(scenarioId);
    }

    public static void clear(String scenarioId) {
        FAILURES.remove(scenarioId);
    }
}