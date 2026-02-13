package fr.uge.booqin.endpoint.light;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/web")
    public String showHome(HttpServletRequest request, Model model) {
        var currentUserName = (String) request.getSession().getAttribute("USERNAME");
        model.addAttribute("username", currentUserName != null ? currentUserName : "");
        return "home/home";
    }

}
