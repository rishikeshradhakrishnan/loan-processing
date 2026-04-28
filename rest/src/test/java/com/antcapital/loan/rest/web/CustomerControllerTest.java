package com.antcapital.loan.rest.web;

import com.antcapital.loan.models.Customer;
import com.antcapital.loan.models.CustomerRepository;
import com.antcapital.loan.rest.auth.Authenticator;
import com.antcapital.loan.rest.config.JpaConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CustomerController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JpaConfig.class))
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private Authenticator authenticator;

    @MockBean
    private CustomerRepository customerRepository;

    private static Customer alice() {
        return new Customer(1L, "Alice", "1 Main St", "555-0100", "GOLD", "alice@example.com", 720L);
    }

    @Test
    void loginAcceptedReturnsCustomer() throws Exception {
        when(authenticator.authenticate(eq("Alice"), eq("hunter2"))).thenReturn(Optional.of(alice()));

        mockMvc.perform(post("/api/login")
                .contentType("application/x-www-form-urlencoded")
                .content("name=Alice&passcode=hunter2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("Alice")))
                .andExpect(jsonPath("$.level", is("GOLD")))
                .andExpect(jsonPath("$.creditScore", is(720)));
    }

    @Test
    void loginEmptyPasscodeReturns401() throws Exception {
        when(authenticator.authenticate(eq("Alice"), eq(""))).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/login")
                .contentType("application/x-www-form-urlencoded")
                .content("name=Alice&passcode="))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error", is("invalid")));
    }

    @Test
    void loginUnknownNameReturns401() throws Exception {
        when(authenticator.authenticate(eq("Ghost"), anyString())).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/login")
                .contentType("application/x-www-form-urlencoded")
                .content("name=Ghost&passcode=anything"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getCustomerByNameFound() throws Exception {
        when(customerRepository.findByName("Alice")).thenReturn(Optional.of(alice()));

        mockMvc.perform(get("/api/customers").param("name", "Alice"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.email", is("alice@example.com")));
    }

    @Test
    void getCustomerByNameNotFound() throws Exception {
        when(customerRepository.findByName("Ghost")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/customers").param("name", "Ghost"))
                .andExpect(status().isNotFound());
    }
}
