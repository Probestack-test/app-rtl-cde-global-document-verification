package com.probestack.forgestudio.design.config;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Sends the home page and the default Swagger page to the API reference of this service (ForgeCatalog). The files of
 * Swagger UI itself stay available under /swagger-ui/, because the reference page loads them.
 */
@Controller
public class HomeController {

    /**
     * The home page and the default Swagger page.
     *
     * @return a redirect to the API reference
     */
    @RequestMapping({"/", "/swagger-ui/index.html"})
    public String index() {
        return "redirect:/forgecatalog-ui/index.html";
    }

}
