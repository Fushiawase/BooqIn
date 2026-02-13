package fr.uge.booqin.endpoint.light;

import com.stripe.exception.StripeException;
import fr.uge.booqin.application.FollowService;
import fr.uge.booqin.application.GenreService;
import fr.uge.booqin.application.StripeService;
import fr.uge.booqin.application.UserService;
import fr.uge.booqin.component.Basket;
import fr.uge.booqin.component.Genre;
import fr.uge.booqin.component.dto.RegisterDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.logging.Logger;

@Controller
public class UserController {
    private static final Logger logger = Logger.getLogger(UserController.class.getName());

    private final UserService userService;
    private final GenreService genreService;
    private final StripeService stripeService;
    private final FollowService followService;

    public UserController(UserService userService, GenreService genreService, FollowService followService, StripeService stripeService) {
        this.userService = Objects.requireNonNull(userService);
        this.genreService = Objects.requireNonNull(genreService);
        this.followService = Objects.requireNonNull(followService);
        this.stripeService = stripeService;
    }

    @GetMapping("/web/register")
    public String getRegistrationPage(Model model) {
        model.addAttribute("user", new RegisterDTO());
        return "user/user-registration";
    }

    @GetMapping("/web/user/{username}")
    public String getUser(@PathVariable("username") @NotBlank @Size(max = 50) String username, Model model, HttpServletRequest request) {
        var foundUserOpt = userService.getUserByName(username);
        if (foundUserOpt.isEmpty()) {
            return "user-profile";
        }
        var foundUser = foundUserOpt.get();
        model.addAttribute("foundUser", foundUser);

        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName != null) {
            var currentUserOpt = userService.getUserByName(currentUserName);
            if (currentUserOpt.isPresent()) {
                var currentUser = currentUserOpt.get();
                boolean isSelfProfile = currentUser.username().equals(foundUser.username());
                model.addAttribute("isSelfProfile", isSelfProfile);
                if(!isSelfProfile){
                    boolean isFollowing = followService.isFollowingUser(currentUser, foundUser.username());
                    model.addAttribute("isFollowing", isFollowing);
                }
            } else {
                model.addAttribute("isFollowing", false);
            }
        } else {
            model.addAttribute("isFollowing", false);
        }
        return "user/user-profile";
    }

    @GetMapping("/web/basket")
    public String getUserBasket(Model model, HttpServletRequest request) throws StripeException {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null)
            return "redirect:/web/login";

        userService.getUserByNameWithAddress(currentUserName)
                .ifPresent(foundUser -> model.addAttribute("foundUser", foundUser));

        userService.getBasketOfUser(currentUserName)
                .ifPresent(foundBasket -> {
                    var loaners = basketToMap(foundBasket);
                  try {
                      model.addAttribute("paymentLink", stripeService.createPaymentLink(loaners, "http://localhost:8080/web").toString());
                  } catch (StripeException e) {
                    logger.severe("C'est vraiment pas censé péter");
                  }
                  model.addAttribute("foundBasket", foundBasket);
                });

        return "basket/basket-view";
    }

    private Map<String, Long> basketToMap(Basket basket) {
        var loaners = new HashMap<String, Long>();
        basket.content().forEach(bookInstance -> {
            loaners.merge(userService.getStripeAccountFromUsername(bookInstance.owner().username()), 1L, Long::sum);
        });
        return loaners;
    }

    @PostMapping("/web/basket/add/{isbn}")
    public String addBookToBasket(@PathVariable("isbn") @NotBlank String isbn,
                                  HttpServletRequest request) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        userService.addToBasket(currentUserName, isbn);
        return "redirect:/web/basket";
    }

    @PostMapping("/web/register")
    public String processRegistration(@ModelAttribute("user") @Valid RegisterDTO register, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "user/user-registration";
        }
        userService.register(register)
                .ifPresent(registeredUser -> model.addAttribute("registeredUser", registeredUser));
        return "user/user-inscription-result";
    }

    @GetMapping("/web/user/genres")
    public String genresList(Model model, HttpSession session) {
        var genresList = genreService.getAllGenres();
        model.addAttribute("genresList", List.copyOf(genresList));
        var currentUserName = session.getAttribute("username").toString();
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var registeredUser = userService.getUserByName(currentUserName);
        if (registeredUser.isEmpty()) {
            return "redirect:/web/login";
        }
        var userSelectedGenresSet = userService.getSelectedGenres(registeredUser.get());
        var userSelectedGenres = genresList.stream()
                .filter(userSelectedGenresSet::contains)
                .toList();
        model.addAttribute("userSelectedGenres", userSelectedGenres);
        return "user/genres-list";
    }

    @PostMapping("/web/user/genres/add")
    public String selectGenre(@ModelAttribute("newGenre") Genre newGenre, Model model, HttpSession session) {
        var registeredUserName = session.getAttribute("USERNAME").toString();
        var registeredUser = userService.getUserByName(registeredUserName);
        if (registeredUser.isEmpty()) {
            return "user/user-genre-selection";
        }
        userService.getUserByName(registeredUserName)
                .flatMap(u -> userService.selectGenre(u, newGenre))
                .ifPresent(addedGenre -> model.addAttribute("addedGenre", addedGenre));
        return "user/user-genre-selection";
    }

    @PostMapping("/web/user/genres/remove")
    public String unselectGenre(@ModelAttribute("newGenre") Genre genreToRemove, Model model, HttpSession session) {
        var registeredUser = userService.getUserByName(session.getAttribute("USERNAME").toString());
        if (registeredUser.isEmpty()) {
            return "user/user-genre-selection";
        }
        userService.getUserByName(registeredUser.get().username())
                .flatMap(u -> userService.unselectGenre(u, genreToRemove))
                .ifPresent(removedGenre -> model.addAttribute("removedGenre", removedGenre));
        return "user/user-genre-selection";
    }

    @GetMapping("/web/user/profile")
    public String getUserPrivateProfile(Model model, HttpSession httpSession) throws StripeException {
        var username = httpSession.getAttribute("USERNAME").toString();
        userService.getUserByName(username)
          .ifPresent(foundUser -> model.addAttribute("foundUser", foundUser));

        var uri = stripeService.createAccountOnBoardingLink(
          username,
          "http://localhost:8080/web",
          "http://localhost:8080/web").orElseThrow().toString();

        model.addAttribute("uri", uri);

        return "user/user-private-profile";
    }

    @PostMapping("/web/user/{username}/follow")
    public String followUser(@PathVariable("username") String userToFollow,
                             HttpServletRequest request) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        followService.followUser(currentUserOpt.get(), userToFollow);
        return "redirect:/web/user/" + userToFollow;
    }

    @PostMapping("/web/user/{username}/unfollow")
    public String unfollowUser(@PathVariable("username") String userToUnfollow,
                               HttpServletRequest request) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        if (currentUserName == null) {
            return "redirect:/web/login";
        }
        var currentUserOpt = userService.getUserByName(currentUserName);
        if (currentUserOpt.isEmpty()) {
            return "redirect:/web/login";
        }
        followService.unfollowUser(currentUserOpt.get(), userToUnfollow);
        return "redirect:/web/user/" + userToUnfollow;
    }
}
