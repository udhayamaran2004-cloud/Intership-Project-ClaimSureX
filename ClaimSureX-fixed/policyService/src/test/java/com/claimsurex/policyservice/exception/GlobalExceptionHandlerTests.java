package com.claimsurex.policyservice.exception;

import com.claimsurex.policyservice.controller.PolicyController;
import com.claimsurex.policyservice.service.PolicyService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PolicyController.class)
@DisplayName("GlobalExceptionHandler Tests")
class GlobalExceptionHandlerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolicyService policyService;

    @Test
    @DisplayName("Should return 404 with error envelope for ResourceNotFoundException")
    void shouldReturn404ForResourceNotFoundException() throws Exception {
        when(policyService.getPolicyById(99L))
                .thenThrow(new ResourceNotFoundException("Policy", "policyId", 99L));

        mockMvc.perform(get("/api/policies/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Policy not found with policyId : 99"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Should return 409 with error envelope for DuplicateResourceException")
    void shouldReturn409ForDuplicateResourceException() throws Exception {
        when(policyService.getPolicyById(1L))
                .thenThrow(new DuplicateResourceException("Policy", "policyNumber", "POL-1001"));

        mockMvc.perform(get("/api/policies/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Policy already exists with policyNumber : POL-1001"));
    }
}
