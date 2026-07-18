package com.financial.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.financial.entity.FinancialMessage;
import com.financial.repository.FinancialMessageRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FinancialMessageService {

    private final FinancialMessageRepository messageRepository;
    private final XmlMapper xmlMapper;

    public FinancialMessageService(FinancialMessageRepository messageRepository) {
        this.messageRepository = messageRepository;
        this.xmlMapper = new XmlMapper();
    }

    /**
     * Processes any financial message in XML or ISO20022 format, logs/saves it to database,
     * and returns an appropriate reply in the same standard/structure.
     */
    public String processMessage(String rawPayload) {
        // 1. Detect standard/type
        String standard = detectStandard(rawPayload);

        // 2. Persist incoming message
        FinancialMessage incoming = new FinancialMessage();
        incoming.setDirection("INCOMING");
        incoming.setStandard(standard);
        incoming.setPayload(rawPayload);
        messageRepository.save(incoming);

        // 3. Process and construct dynamic response in the same format
        String responsePayload = generateResponse(rawPayload, standard);

        // 4. Persist outgoing message
        FinancialMessage outgoing = new FinancialMessage();
        outgoing.setDirection("OUTGOING");
        outgoing.setStandard(standard);
        outgoing.setPayload(responsePayload);
        messageRepository.save(outgoing);

        return responsePayload;
    }

    private String detectStandard(String payload) {
        if (payload == null) {
            return "XML";
        }
        if (payload.contains("Document") || payload.contains("urn:iso:std:iso:20022") || payload.contains("pain.") || payload.contains("pacs.") || payload.contains("camt.")) {
            return "ISO20022";
        }
        return "XML";
    }

    private String generateResponse(String rawPayload, String standard) {
        try {
            // First validation: Let's parse with Jackson XmlMapper to make sure it's valid XML
            xmlMapper.readTree(rawPayload.getBytes());

            // Safe manual root extraction to support all formats cleanly
            String rootName = extractRootElementName(rawPayload);

            if ("ISO20022".equals(standard)) {
                // ISO20022 responses typically contain a status acknowledgment or response.
                // Let's dynamically create an ISO20022 styled response document
                String originalMsgId = extractNestedValue(rawPayload, "MsgId");
                if (originalMsgId == null || originalMsgId.isEmpty()) {
                    originalMsgId = "UNKNOWN";
                }
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pain.002.001.10\">\n" +
                        "  <CstmrPmtStsRpt>\n" +
                        "    <GrpHdr>\n" +
                        "      <MsgId>MSG-" + System.currentTimeMillis() + "</MsgId>\n" +
                        "      <CreDtTm>" + LocalDateTime.now() + "</CreDtTm>\n" +
                        "    </GrpHdr>\n" +
                        "    <OrgnlGrpInfAndSts>\n" +
                        "      <OrgnlMsgId>" + originalMsgId + "</OrgnlMsgId>\n" +
                        "      <OrgnlMsgNmId>" + rootName + "</OrgnlMsgNmId>\n" +
                        "      <GrpSts>ACTC</GrpSts>\n" + // AcceptedTechnicalValidation
                        "    </OrgnlGrpInfAndSts>\n" +
                        "  </CstmrPmtStsRpt>\n" +
                        "</Document>";
            } else {
                // Standard non-ISO20022 XML - construct a standard response payload matching the root tag if possible
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<" + rootName + "Response>\n" +
                        "  <ResponseHeader>\n" +
                        "    <MessageId>RESP-" + System.currentTimeMillis() + "</MessageId>\n" +
                        "    <Status>SUCCESS</Status>\n" +
                        "    <Timestamp>" + LocalDateTime.now() + "</Timestamp>\n" +
                        "  </ResponseHeader>\n" +
                        "  <OriginalMessageRoot>" + rootName + "</OriginalMessageRoot>\n" +
                        "</" + rootName + "Response>";
            }
        } catch (Exception e) {
            // Fallback response if raw XML parsing fails or is malformed
            if ("ISO20022".equals(standard)) {
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<Document xmlns=\"urn:iso:std:iso:20022:tech:xsd:pain.002.001.10\">\n" +
                        "  <CstmrPmtStsRpt>\n" +
                        "    <OrgnlGrpInfAndSts>\n" +
                        "      <GrpSts>RJCT</GrpSts>\n" +
                        "      <AddtlInf>Failed to parse incoming payload</AddtlInf>\n" +
                        "    </OrgnlGrpInfAndSts>\n" +
                        "  </CstmrPmtStsRpt>\n" +
                        "</Document>";
            } else {
                return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                        "<ErrorResponse>\n" +
                        "  <Status>ERROR</Status>\n" +
                        "  <Message>Invalid XML structure</Message>\n" +
                        "</ErrorResponse>";
            }
        }
    }

    private String extractRootElementName(String xml) {
        if (xml == null || xml.trim().isEmpty()) {
            return "Response";
        }
        String clean = xml.replaceAll("<\\?xml.*?\\?>", "").trim();
        if (clean.startsWith("<")) {
            int endOfTag = clean.indexOf(">");
            if (endOfTag > 1) {
                String tag = clean.substring(1, endOfTag).split("\\s+")[0];
                if (tag.startsWith("/")) {
                    tag = tag.substring(1);
                }
                return tag;
            }
        }
        return "Response";
    }

    private String extractNestedValue(String xml, String tagName) {
        if (xml == null || xml.isEmpty() || tagName == null || tagName.isEmpty()) {
            return null;
        }
        String startTag = "<" + tagName + ">";
        String endTag = "</" + tagName + ">";
        int start = xml.indexOf(startTag);
        if (start != -1) {
            int end = xml.indexOf(endTag, start);
            if (end != -1) {
                return xml.substring(start + startTag.length(), end).trim();
            }
        }
        return null;
    }
}
