package com.claimsurex.fnolservice1;

import com.claimsurex.fnolservice1.controller.DocumentController;
import com.claimsurex.fnolservice1.dto.DocumentRequest;
import com.claimsurex.fnolservice1.dto.DocumentResponse;
import com.claimsurex.fnolservice1.entity.ClaimDocument.VerificationStatus;
import com.claimsurex.fnolservice1.exception.GlobalExceptionHandler;
import com.claimsurex.fnolservice1.exception.ResourceNotFoundException;
import com.claimsurex.fnolservice1.service.DocumentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Document Controller Tests")
class DocumentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DocumentService documentService;

    @InjectMocks
    private DocumentController documentController;

    private ObjectMapper objectMapper;
    private DocumentResponse sampleResponse;
    private DocumentRequest sampleRequest;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(documentController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        sampleResponse = new DocumentResponse();
        sampleResponse.setDocId(1L);
        sampleResponse.setClaimId(1L);
        sampleResponse.setDocumentType("Police Report");
        sampleResponse.setFileUri(
                "https://storage.example.com/report.pdf");
        sampleResponse.setUploadedDate(LocalDateTime.now());
        sampleResponse.setVerificationStatus(VerificationStatus.PENDING);

        sampleRequest = new DocumentRequest();
        sampleRequest.setClaimId(1L);
        sampleRequest.setDocumentType("Police Report");
        sampleRequest.setFileUri(
                "https://storage.example.com/report.pdf");
    }

    @Test
    @DisplayName("Should add document and return 201")
    void testAddDocument() throws Exception {
        when(documentService.addDocument(any(DocumentRequest.class)))
                .thenReturn(sampleResponse);

        mockMvc.perform(post("/api/fnol/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(sampleRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.docId").value(1))
                .andExpect(jsonPath("$.documentType")
                        .value("Police Report"))
                .andExpect(jsonPath("$.verificationStatus")
                        .value("PENDING"));
    }

    @Test
    @DisplayName("Should get documents for claim and return 200")
    void testGetDocuments() throws Exception {
        when(documentService.getDocumentsByClaimId(1L))
                .thenReturn(List.of(sampleResponse));

        mockMvc.perform(get("/api/fnol/documents/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].documentType")
                        .value("Police Report"));
    }

    @Test
    @DisplayName("Should return 404 when claim not found")
    void testGetDocuments_ClaimNotFound() throws Exception {
        when(documentService.getDocumentsByClaimId(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Claim not found with ID: 999"));

        mockMvc.perform(get("/api/fnol/documents/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value("Claim not found with ID: 999"));
    }

    @Test
    @DisplayName("Should return 400 when request is invalid")
    void testAddDocument_ValidationFailed() throws Exception {
        DocumentRequest invalidRequest = new DocumentRequest();
        invalidRequest.setClaimId(null);
        invalidRequest.setDocumentType("");
        invalidRequest.setFileUri("");

        mockMvc.perform(post("/api/fnol/documents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper
                                .writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }
}
