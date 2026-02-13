package fr.uge.booqin.endpoint.rest;

import fr.uge.booqin.application.NotificationService;
import fr.uge.booqin.application.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Objects;

@RestController
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = Objects.requireNonNull(notificationService);
        this.userService = Objects.requireNonNull(userService);
    }

    @GetMapping("/subscribe")
    public ResponseEntity<SseEmitter> subscribe(HttpServletRequest request) {
        var currentUserName = (String) request.getSession().getAttribute("username");
        if (currentUserName == null || userService.getUserByName(currentUserName).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(notificationService.subscribe(currentUserName));
    }
}
