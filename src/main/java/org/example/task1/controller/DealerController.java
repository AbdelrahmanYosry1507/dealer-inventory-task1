package org.example.task1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.task1.domain.dtos.DealerDto;
import org.example.task1.service.Impl.DealerService;
import org.example.task1.shared.response.ApiResponse;
import org.example.task1.shared.response.PagedResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/dealers")
@RequiredArgsConstructor
@Tag(name = "Dealers", description = "Dealer management — tenant-scoped")
public class DealerController {

    private final DealerService dealerService;

    @PostMapping
    @Operation(summary = "Create a dealer")
    public ResponseEntity<ApiResponse<DealerDto.Response>> create(
            @Valid @RequestBody DealerDto.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Dealer created", dealerService.create(request)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get dealer by ID")
    public ResponseEntity<ApiResponse<DealerDto.Response>> getById(
            @PathVariable UUID id) {
        return ResponseEntity.ok(ApiResponse.ok(dealerService.getById(id)));
    }

    @GetMapping
    @Operation(summary = "List dealers with pagination and sorting")
    public ResponseEntity<ApiResponse<PagedResponse<DealerDto.Response>>> getAll(
            @Parameter(description = "Page number (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")             @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field")            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction")        @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        PagedResponse<DealerDto.Response> paged =
                new PagedResponse<>(dealerService.getAll(PageRequest.of(page, size, sort)));
        return ResponseEntity.ok(ApiResponse.ok(paged));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a dealer")
    public ResponseEntity<ApiResponse<DealerDto.Response>> update(
            @PathVariable UUID id,
            @Valid @RequestBody DealerDto.UpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Dealer updated", dealerService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a dealer")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        dealerService.delete(id);
        return ResponseEntity.ok(ApiResponse.ok("Dealer deleted", null));
    }
}