package com.example.siamch.application.command;

public interface Command<R> {
    String name();
    String actorId();
    String payload();
    R execute();
}
