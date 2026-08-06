package com.chattask.aichat.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {
    @GetMapping("/{path:^(?!api|assets|favicon|.*\\..*$).*$}/**")
    public String index() {
        return "forward:/index.html";
    }
}
