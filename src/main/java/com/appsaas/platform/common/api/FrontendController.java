package com.appsaas.platform.common.api;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serves the Platform web application from its versioned URL. */
@Controller
public class FrontendController {

    @GetMapping("/v1")
    public String redirectToVersionedApp() {
        return "redirect:/v1/";
    }

    @GetMapping("/v1/")
    public String versionedApp() {
        return "forward:/v1/index.html";
    }
}
