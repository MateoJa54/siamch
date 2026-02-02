package com.example.siamch.application.command;

import com.example.siamch.infrastructure.persistence.entity.CommandAuditEntity;
import com.example.siamch.infrastructure.persistence.repo.CommandAuditJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class CommandBus {

    private final CommandAuditJpaRepository auditRepo;

    public CommandBus(CommandAuditJpaRepository auditRepo) {
        this.auditRepo = auditRepo;
    }

    public <R> R dispatch(Command<R> command) {
        boolean success = false;
        String msg = "OK";
        try {
            R result = command.execute();
            success = true;
            return result;
        } catch (Exception ex) {
            msg = ex.getMessage();
            throw ex;
        } finally {
            CommandAuditEntity a = new CommandAuditEntity();
            a.commandName = command.name();
            a.actorId = command.actorId();
            a.payload = command.payload();
            a.success = success;
            a.ts = System.currentTimeMillis();
            auditRepo.save(a);
        }
    }
}
