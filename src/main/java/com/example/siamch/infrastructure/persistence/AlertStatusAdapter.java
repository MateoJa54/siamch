package com.example.siamch.infrastructure.persistence;

import com.example.siamch.domain.model.Alert;
import com.example.siamch.domain.model.AlertStatus;
import com.example.siamch.domain.ports.AlertStatusPort;
import com.example.siamch.infrastructure.persistence.entity.AlertEntity;
import com.example.siamch.infrastructure.persistence.repo.AlertJpaRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

@Component
public class AlertStatusAdapter implements AlertStatusPort {

    private final AlertJpaRepository repo;
    private final SimpMessagingTemplate ws;

    public AlertStatusAdapter(AlertJpaRepository repo, SimpMessagingTemplate ws) {
        this.repo = repo;
        this.ws = ws;
    }
    @Override
    @Transactional
    public void acknowledge(String alertId, String actorId) {
        AlertEntity entity = repo.findById(alertId)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found: " + alertId));

        // No dependemos de setStatus()
        setProperty(entity, "status", AlertStatus.ACKED);
        repo.save(entity);

        // Notifica realtime ACK (tu JS ya escucha /topic/alerts/ack)
        ws.convertAndSend("/topic/alerts/ack", alertId);

        // Para demo, también puedes forzar al frontend a recargar por REST (ya lo haces).
    }

    @Transactional
    public void createAlert(Alert alert) {
        AlertEntity entity = new AlertEntity();

        // Mapeo robusto a Entity (intenta setters o fields)
        setProperty(entity, "id", alert.id());
        setProperty(entity, "stationId", alert.stationId());
        setProperty(entity, "station_id", alert.stationId()); // por si el field se llama así
        setProperty(entity, "parameter", alert.parameter());
        setProperty(entity, "severity", alert.severity());
        setProperty(entity, "message", alert.message());
        setProperty(entity, "ts", alert.ts());
        setProperty(entity, "status", alert.status());

        repo.save(entity);

        // Publica realtime (tu dashboard debería recibir y agregar a tabla)
        ws.convertAndSend("/topic/alerts", alert);
    }

    private void setProperty(Object target, String name, Object value) {
        if (target == null) return;

        // 1) Intentar setter setXxx(...)
        String setter = "set" + Character.toUpperCase(name.charAt(0)) + name.substring(1);
        Optional<Method> m = findMethod(target.getClass(), setter, value);
        if (m.isPresent()) {
            try {
                m.get().invoke(target, value);
                return;
            } catch (Exception ignored) {}
        }

        Optional<Field> f = findField(target.getClass(), name);
        if (f.isPresent()) {
            try {
                f.get().setAccessible(true);
                f.get().set(target, value);
            } catch (Exception ignored) {}
        }
    }

    private Optional<Method> findMethod(Class<?> c, String name, Object value) {
        for (Method m : c.getMethods()) {
            if (!m.getName().equals(name)) continue;
            if (m.getParameterCount() != 1) continue;
            Class<?> p = m.getParameterTypes()[0];
            if (value == null) return Optional.of(m);
            if (p.isAssignableFrom(value.getClass())) return Optional.of(m);
            // Enum <-> String no lo convertimos aquí; si necesitas, lo ajustamos luego.
        }
        return Optional.empty();
    }

    private Optional<Field> findField(Class<?> c, String name) {
        Class<?> cur = c;
        while (cur != null) {
            try {
                return Optional.of(cur.getDeclaredField(name));
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return Optional.empty();
    }
}
