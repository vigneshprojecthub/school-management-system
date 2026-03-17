package com.schoolerp.controller;

import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.service.TransportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transport")
@RequiredArgsConstructor
@Tag(name = "Transport")
public class TransportController {

    private final TransportService transportService;

    @GetMapping("/routes")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<List<TransportRoute>>> listRoutes() {
        return ResponseEntity.ok(ApiResponse.ok(transportService.getAllRoutes()));
    }

    @PostMapping("/routes")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<TransportRoute>> createRoute(
            @RequestBody TransportRoute route) {
        return ResponseEntity.status(201).body(ApiResponse.ok(transportService.createRoute(route)));
    }

    @GetMapping("/routes/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<TransportRoute>> getRoute(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(transportService.findRouteById(id)));
    }

    @GetMapping("/buses")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<List<Bus>>> listBuses() {
        return ResponseEntity.ok(ApiResponse.ok(transportService.getAllActiveBuses()));
    }

    @GetMapping("/buses/route/{routeId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER','TRUST')")
    public ResponseEntity<ApiResponse<List<Bus>>> busesByRoute(@PathVariable Long routeId) {
        return ResponseEntity.ok(ApiResponse.ok(transportService.getBusesByRoute(routeId)));
    }

    @GetMapping("/bus/{busId}/students")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public ResponseEntity<ApiResponse<List<StudentTransport>>> studentsByBus(
            @PathVariable Long busId) {
        return ResponseEntity.ok(ApiResponse.ok(transportService.getStudentsByBus(busId)));
    }

    @PostMapping("/assign")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StudentTransport>> assignStudent(
            @RequestParam Long studentId,
            @RequestParam Long routeId,
            @RequestParam Long busId,
            @RequestParam(required = false) String boardingStop) {
        return ResponseEntity.ok(ApiResponse.ok(
                transportService.assignStudentToRoute(studentId, routeId, busId, boardingStop)));
    }
}
