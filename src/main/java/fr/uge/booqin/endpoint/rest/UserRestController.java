package fr.uge.booqin.endpoint.rest;

import com.stripe.exception.StripeException;
import fr.uge.booqin.application.FollowService;
import fr.uge.booqin.application.GenreService;
import fr.uge.booqin.application.StripeService;
import fr.uge.booqin.application.UserService;
import fr.uge.booqin.component.*;
import fr.uge.booqin.component.dto.RegisterDTO;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
public class UserRestController {
    private final UserService userService;
    private final GenreService genreService;
    private final StripeService stripeService;
    private final FollowService followService;

    public UserRestController(UserService userService, GenreService genreService, StripeService stripeService, FollowService followService) {
        this.userService = Objects.requireNonNull(userService);
        this.genreService = Objects.requireNonNull(genreService);
        this.stripeService = stripeService;
        this.followService = followService;
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<User> getUser(@PathVariable("username") @NotBlank String username) {
        return userService.getUserByName(username).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/register")
    public ResponseEntity<User> processRegistration(@RequestBody RegisterDTO user) {
        return userService.register(user).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PatchMapping("/user/{username}")
    public ResponseEntity<User> patchUser(@PathVariable("username") @NotBlank String username, @RequestBody @Valid UserPatch userToPatch) {
        var patchedUser = userService.patchUser(username, userToPatch);
        return patchedUser.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/user/{username}/genres")
    public ResponseEntity<Genre> addGenreToUser(@PathVariable("username") @NotBlank String username, @RequestBody @Valid Genre newGenre) {
        var maybeUser = userService.getUserByName(username);
        if (maybeUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var maybeExistingGenre = genreService.findGenreByName(newGenre.name());
        if (maybeExistingGenre.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var userSelectedGenreOpt = userService.selectGenre(maybeUser.get(), maybeExistingGenre.get());
        return userSelectedGenreOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @DeleteMapping("/user/{username}/genres/{genreName}")
    public ResponseEntity<Genre> removeGenreFromUser(@PathVariable("username") @NotBlank String username, @PathVariable("genreName") String genreName) {
        var maybeUser = userService.getUserByName(username);
        if (maybeUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var maybeExistingGenre = genreService.findGenreByName(genreName);
        if (maybeExistingGenre.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var removedGenreOpt = userService.unselectGenre(maybeUser.get(), maybeExistingGenre.get());
        return removedGenreOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping("/stripeAuth")
    public ResponseEntity<URI> getOnboardingLink(@NotBlank String username, @NotBlank String refreshUrl, @NotBlank String returnUrl)  {
      Optional<URI> url;
      try {
          url = stripeService.createAccountOnBoardingLink(username, refreshUrl, returnUrl);
      } catch (StripeException e) {
        return ResponseEntity.badRequest().build();
      }
      return url.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }



    // Confirms the user's basket and returns the updated version
    @PostMapping("/user/{username}/basket/confirm")
    public ResponseEntity<Basket> confirmBasket(@PathVariable("username") @NotBlank String username) {
        var maybeUser = userService.getUserByName(username);
        if (maybeUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var basket = userService.confirmBasket(maybeUser.get());
        return ResponseEntity.ok(basket);
    }

    // Adds a book to the user's basket
    @PostMapping("/user/{username}/basket/items")
    public ResponseEntity<BookInstance> addToBasket(@PathVariable("username") @NotBlank String username, @RequestBody @Valid String isbn) {
        var maybeUser = userService.getUserByName(username);
        if (maybeUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var maybeBookInstance = userService.addToBasket(maybeUser.get().username(), isbn);
        return maybeBookInstance.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }

    // Removes a book instance from the user's basket
    @DeleteMapping("/user/{username}/basket/items/{bookInstanceId}")
    public ResponseEntity<BookInstance> removeFromBasket(@PathVariable("username") @NotBlank String username, @PathVariable("bookInstanceId") long bookInstanceId) {
        var maybeUser = userService.getUserByName(username);
        if (maybeUser.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var dummyBookInstance = new BookInstance(bookInstanceId, null, null, null, null, LocalDateTime.now(), LocalDateTime.now(), "N/A");
        var maybeRemoved = userService.removeFromBasket(maybeUser.get(), dummyBookInstance);
        return maybeRemoved.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.badRequest().build());
    }

    @PostMapping("/{targetUsername}/follow")
    public ResponseEntity<Void> followUser(@PathVariable String targetUsername, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return ResponseEntity.status(401).build();
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        var targetOpt = userService.getUserByName(targetUsername);
        if (currentUserOpt.isEmpty() || targetOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        followService.followUser(currentUserOpt.get(), targetUsername);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{targetUsername}/follow")
    public ResponseEntity<Void> unfollowUser(@PathVariable String targetUsername, HttpSession session) {
        var currentUserName = (String) session.getAttribute("USERNAME");
        if (currentUserName == null) {
            return ResponseEntity.status(401).build();
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        var targetOpt = userService.getUserByName(targetUsername);
        if (currentUserOpt.isEmpty() || targetOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        followService.unfollowUser(currentUserOpt.get(), targetUsername);
        return ResponseEntity.ok().build();
    }

}
