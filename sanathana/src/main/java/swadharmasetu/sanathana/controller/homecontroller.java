package swadharmasetu.sanathana.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class homecontroller {

    @GetMapping("/")
    public String home() {
        return "redirect:/index.html";  // load static index.html
    }
}
