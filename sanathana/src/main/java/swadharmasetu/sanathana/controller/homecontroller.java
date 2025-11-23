package swadharmasetu.sanathana.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class homecontroller {

    @GetMapping("/")
    public String root() {
        return "forward:/login.html";   // load file directly from /static
    }
}
