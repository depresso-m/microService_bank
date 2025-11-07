package org.example.transfer_service.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.transfer_service.api.dto.CreateTransferRequest;
import org.example.transfer_service.domain.Transaction;
import org.example.transfer_service.domain.TransactionStatus;
import org.example.transfer_service.domain.TransferType;
import org.example.transfer_service.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransferController.class)
class TransferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateTransfer() throws Exception {
        UUID transactionId = UUID.randomUUID();
        Transaction transaction = Transaction.builder()
                .id(transactionId)
                .sourceAccountId("ACC001")
                .destinationAccountId("ACC002")
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .type(TransferType.INTERNAL)
                .status(TransactionStatus.PENDING)
                .build();

        CreateTransferRequest request = new CreateTransferRequest(
                "ACC001",
                "ACC002",
                new BigDecimal("100.00"),
                "USD",
                "INTERNAL",
                "Test transfer"
        );

        when(transactionService.create(any(), any(), any(), any(), any(), any())).thenReturn(transaction);

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(transactionId.toString()));
    }

    @Test
    void testGetTransaction() throws Exception {
        UUID transactionId = UUID.randomUUID();
        Transaction transaction = Transaction.builder()
                .id(transactionId)
                .sourceAccountId("ACC001")
                .destinationAccountId("ACC002")
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .type(TransferType.INTERNAL)
                .status(TransactionStatus.PENDING)
                .build();

        when(transactionService.get(transactionId)).thenReturn(transaction);

        mockMvc.perform(get("/api/transfers/" + transactionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(transactionId.toString()))
                .andExpect(jsonPath("$.sourceAccountId").value("ACC001"));
    }

    @Test
    void testExecuteTransaction() throws Exception {
        UUID transactionId = UUID.randomUUID();
        Transaction transaction = Transaction.builder()
                .id(transactionId)
                .status(TransactionStatus.COMPLETED)
                .build();

        when(transactionService.execute(transactionId)).thenReturn(transaction);

        mockMvc.perform(post("/api/transfers/" + transactionId + "/execute"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void testCancelTransaction() throws Exception {
        UUID transactionId = UUID.randomUUID();
        Transaction transaction = Transaction.builder()
                .id(transactionId)
                .status(TransactionStatus.CANCELLED)
                .build();

        when(transactionService.cancel(any(), any())).thenReturn(transaction);

        mockMvc.perform(post("/api/transfers/" + transactionId + "/cancel")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"User request\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }
}

