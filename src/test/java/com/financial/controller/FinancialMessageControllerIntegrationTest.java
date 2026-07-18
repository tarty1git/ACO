package com.financial.controller;

import com.financial.service.FinancialMessageService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class FinancialMessageControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FinancialMessageService messageService;

    @Test
    @WithMockUser(username = "user1", roles = {"USER"})
    void testProcessMessage_Authenticated_Success() throws Exception {
        String inputXml = "<MyMessage><Data>Value</Data></MyMessage>";
        String outputXml = "<MyMessageResponse><Status>SUCCESS</Status></MyMessageResponse>";

        when(messageService.processMessage(anyString())).thenReturn(outputXml);

        mockMvc.perform(post("/api/messages/process")
                        .contentType(MediaType.APPLICATION_XML)
                        .content(inputXml))
                .andExpect(status().isOk())
                .andExpect(content().xml(outputXml));
    }

    @Test
    void testProcessMessage_Unauthenticated_Unauthorized() throws Exception {
        String inputXml = "<MyMessage><Data>Value</Data></MyMessage>";

        mockMvc.perform(post("/api/messages/process")
                        .contentType(MediaType.APPLICATION_XML)
                        .content(inputXml))
                .andExpect(status().isUnauthorized());
    }
}
