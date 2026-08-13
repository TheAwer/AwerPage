package com.page.aweryes;

import com.page.aweryes.albummaker.config.LowPolyColorResolver;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class IndexController {

    private final LowPolyColorResolver lowPolyColorResolver;

    public IndexController(LowPolyColorResolver lowPolyColorResolver) {
        this.lowPolyColorResolver = lowPolyColorResolver;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("lowpolyColors", lowPolyColorResolver.resolveIndex());
        return "index";
    }
}
