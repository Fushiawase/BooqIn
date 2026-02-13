package fr.uge.booqin.application;

import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationService {

    private static final long TIMEOUT = 30 * 60 * 1000L;
    // Map to hold active SSE connections by username
    private final ConcurrentHashMap<String, SseEmitter> userEmitters = new ConcurrentHashMap<>();

    /**
     * Registers a user for SSE notifications.
     * This method is typically called from a controller when the client subscribes.
     *
     * @param username the username of the subscriber.
     * @return an SseEmitter instance for sending events to the client.
     */
    public SseEmitter subscribe(String username) {
        Objects.requireNonNull(username);
        var emitter = new SseEmitter(TIMEOUT);
        emitter.onCompletion(() -> userEmitters.remove(username));
        emitter.onTimeout(() -> {
            emitter.complete();
            userEmitters.remove(username);
        });
        userEmitters.put(username, emitter);
        return emitter;
    }

    /**
     * Sends a notification to the specified user indicating that a particular item has expired.
     *
     * @param username the username of the recipient.
     * @param itemName the item that has expired.
     */
    public void notifyItemExpired(String username, String itemName) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(itemName);
        var emitter = userEmitters.get(username);
        if (emitter != null) {
            try {
                emitter.send(SseEmitter.event().name("notification").data("item " + itemName + " from your basket has expired"));
            } catch (IOException e) {
                emitter.completeWithError(e);
                userEmitters.remove(username);
            }
        }
    }
}
