package com.antcapital.loan.portal.web;

import com.antcapital.loan.models.LoanApplicationMessage;
import com.antcapital.loan.portal.messaging.MqRouter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.Map;
import java.util.UUID;

@Controller
@Validated
public class SubmitApplicationController {

    private static final Logger log = LoggerFactory.getLogger(SubmitApplicationController.class);

    private final MqRouter mqRouter;

    public SubmitApplicationController(MqRouter mqRouter) {
        this.mqRouter = mqRouter;
    }

    @GetMapping("/apply")
    public String showApply(HttpSession session, Model model) {
        Map<String, Object> customer = currentCustomer(session);
        if (customer == null) {
            return "redirect:/login";
        }
        model.addAttribute("customerName", customer.get("name"));
        if (!model.containsAttribute("applyForm")) {
            model.addAttribute("applyForm", new ApplyForm());
        }
        return "apply";
    }

    @PostMapping("/apply")
    public String submitApply(@Valid @ModelAttribute("applyForm") ApplyForm form,
                              BindingResult bindingResult,
                              HttpSession session,
                              Model model) {
        Map<String, Object> customer = currentCustomer(session);
        if (customer == null) {
            return "redirect:/login";
        }
        model.addAttribute("customerName", customer.get("name"));

        if (bindingResult.hasErrors()) {
            return "apply";
        }

        Long customerId = asLong(customer.get("id"));
        if (customerId == null) {
            log.warn("Session customer is missing id; rejecting submission");
            model.addAttribute("errorMessage", "Session expired, please log in again.");
            return "apply";
        }

        String applicationId = UUID.randomUUID().toString();
        LoanApplicationMessage msg = new LoanApplicationMessage(
                applicationId, form.getLoanType(), form.getAmount(), customerId);
        mqRouter.publishApplication(msg);

        model.addAttribute("applicationId", applicationId);
        model.addAttribute("amount", form.getAmount());
        model.addAttribute("loanType", form.getLoanType());
        return "result";
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> currentCustomer(HttpSession session) {
        Object value = session.getAttribute(LoginController.SESSION_CUSTOMER);
        if (value instanceof Map) {
            return (Map<String, Object>) value;
        }
        return null;
    }

    private Long asLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
