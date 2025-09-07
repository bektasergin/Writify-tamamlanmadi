package Writify.Writify.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class RouteController {
    @GetMapping("/login-page")
    public String login_page() {
        return "login/login";
    }

    @GetMapping("/register-page")
    public String register_page() {
        return "register/register";
    }
}
