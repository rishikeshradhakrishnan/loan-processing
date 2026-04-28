package com.antcapital.loan.portal.web;

import com.antcapital.loan.portal.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.Map;
import java.util.Optional;

@Controller
public class LoginController {

    static final String SESSION_CUSTOMER = "customer";

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    private final RestClient restClient;

    public LoginController(RestClient restClient) {
        this.restClient = restClient;
    }

    @GetMapping("/login")
    public String showLogin(Model model) {
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        return "login";
    }

    @PostMapping("/login")
    public String submitLogin(@RequestParam("name") String name,
                              @RequestParam("passcode") String passcode,
                              HttpSession session,
                              Model model) {
        Optional<Map<String, Object>> customer = restClient.findCustomer(name, passcode);
        if (customer.isPresent()) {
            session.setAttribute(SESSION_CUSTOMER, customer.get());
            log.info("Login succeeded for name={}", name);
            return "redirect:/apply";
        }
        log.info("Login failed for name={}", name);
        LoginForm form = new LoginForm();
        form.setName(name);
        model.addAttribute("loginForm", form);
        model.addAttribute("errorMessage", "Invalid name or passcode");
        return "login";
    }
}
