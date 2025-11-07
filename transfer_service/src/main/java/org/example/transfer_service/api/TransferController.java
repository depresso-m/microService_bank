package org.example.transfer_service.api;

import jakarta.validation.Valid;
import org.example.transfer_service.api.dto.CancelRequest;
import org.example.transfer_service.api.dto.CreateTransferRequest;
import org.example.transfer_service.api.dto.TransactionResponse;
import org.example.transfer_service.api.dto.HistoryEntryResponse;
import org.example.transfer_service.domain.Transaction;
import org.example.transfer_service.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;
import java.util.List;

import static org.example.transfer_service.api.TransactionMapper.toResponse;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransactionService service;

    public TransferController(TransactionService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody CreateTransferRequest req) {
        Transaction tx = service.create(
                req.sourceAccountId(),
                req.destinationAccountId(),
                req.amount(),
                req.currency(),
                req.type(),
                req.description()
        );
        URI location = URI.create("/api/transfers/" + tx.getId());
        return ResponseEntity.created(location).body(toResponse(tx));
    }

    @GetMapping("/{id}")
    public TransactionResponse get(@PathVariable("id") UUID id) {
        return toResponse(service.get(id));
    }

    @PostMapping("/{id}/execute")
    public TransactionResponse execute(@PathVariable("id") UUID id) {
        return toResponse(service.execute(id));
    }

    @PostMapping("/{id}/cancel")
    public TransactionResponse cancel(@PathVariable("id") UUID id,
                                      @Valid @RequestBody(required = false) CancelRequest req) {
        String reason = req == null ? null : req.reason();
        return toResponse(service.cancel(id, reason));
    }

    @GetMapping("/{id}/history")
    public List<HistoryEntryResponse> history(@PathVariable("id") UUID id) {
        return service.getHistory(id).stream().map(h -> new HistoryEntryResponse(
                h.getFromStatus().name(),
                h.getToStatus().name(),
                h.getEventType(),
                h.getNote(),
                h.getOccurredAt()
        )).toList();
    }
}


