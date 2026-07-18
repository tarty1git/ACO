package com.financial.service;

import com.financial.entity.FinancialMessage;
import com.financial.repository.FinancialMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class FinancialMessageServiceTest {

    private FinancialMessageRepository messageRepository;
    private FinancialMessageService messageService;

    @BeforeEach
    void setUp() {
        messageRepository = Mockito.mock(FinancialMessageRepository.class);
        messageService = new FinancialMessageService(messageRepository);
        when(messageRepository.save(any(FinancialMessage.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void testProcessXmlMessage() {
        String rawXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<PaymentInitiation>\n" +
                "  <Header>\n" +
                "    <MessageId>XML-12345</MessageId>\n" +
                "  </Header>\n" +
                "  <Amount>1000.00</Amount>\n" +
                "</PaymentInitiation>";

        String response = messageService.processMessage(rawXml);

        assertNotNull(response);
        assertTrue(response.contains("<PaymentInitiationResponse>"));
        assertTrue(response.contains("<Status>SUCCESS</Status>"));
        assertTrue(response.contains("<OriginalMessageRoot>PaymentInitiation</OriginalMessageRoot>"));
    }

    @Test
    void testProcessIso20022Message() {
        String rawIso = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pain.001.001.08\">\n" +
                "  <CstmrCdtTrfInitn>\n" +
                "    <GrpHdr>\n" +
                "      <MsgId>ISO-99999</MsgId>\n" +
                "    </GrpHdr>\n" +
                "  </CstmrCdtTrfInitn>\n" +
                "</Document>";

        String response = messageService.processMessage(rawIso);

        assertNotNull(response);
        assertTrue(response.contains("<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pain.002.001.10\">"));
        assertTrue(response.contains("<GrpSts>ACTC</GrpSts>"));
        assertTrue(response.contains("<OrgnlMsgId>ISO-99999</OrgnlMsgId>"));
    }

    @Test
    void testMalformedXmlMessage() {
        String malformedXml = "<UnclosedTag>Value";

        String response = messageService.processMessage(malformedXml);

        assertNotNull(response);
        assertTrue(response.contains("<ErrorResponse>"));
        assertTrue(response.contains("<Status>ERROR</Status>"));
        assertTrue(response.contains("Invalid XML structure"));
    }
}
