package com.agriconnect.field.controller;

import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.common.security.SecurityUtils;
import com.agriconnect.field.dto.CreateFieldRequest;
import com.agriconnect.field.dto.FieldResponse;
import com.agriconnect.field.dto.UpdateFieldRequest;
import com.agriconnect.field.service.FieldService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Fields", description = "Field management within farmer-owned farms")
public class FieldController {

    private final FieldService fieldService;

    public FieldController(FieldService fieldService) {
        this.fieldService = fieldService;
    }

    @PostMapping("/farms/{farmId}/fields")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a field to a farm")
    public ApiResponse<FieldResponse> create(@PathVariable UUID farmId,
                                             @Valid @RequestBody CreateFieldRequest request) {
        return ApiResponse.ok("Field created",
                fieldService.createField(SecurityUtils.currentUserId(), farmId, request));
    }

    @GetMapping("/farms/{farmId}/fields")
    @Operation(summary = "List fields for a farm")
    public ApiResponse<List<FieldResponse>> listForFarm(@PathVariable UUID farmId) {
        return ApiResponse.ok(fieldService.listFieldsForFarm(SecurityUtils.currentUserId(), farmId));
    }

    @GetMapping("/fields/{fieldId}")
    @Operation(summary = "Get field details")
    public ApiResponse<FieldResponse> get(@PathVariable UUID fieldId) {
        return ApiResponse.ok(fieldService.getField(SecurityUtils.currentUserId(), fieldId));
    }

    @PutMapping("/fields/{fieldId}")
    @Operation(summary = "Update a field")
    public ApiResponse<FieldResponse> update(@PathVariable UUID fieldId,
                                             @Valid @RequestBody UpdateFieldRequest request) {
        return ApiResponse.ok("Field updated",
                fieldService.updateField(SecurityUtils.currentUserId(), fieldId, request));
    }
}
