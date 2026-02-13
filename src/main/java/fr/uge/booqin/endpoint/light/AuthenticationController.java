package fr.uge.booqin.endpoint.light;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthenticationController {

    @GetMapping("/web/login")
    public String loginPage() {
        return "home/login";
    }

}
