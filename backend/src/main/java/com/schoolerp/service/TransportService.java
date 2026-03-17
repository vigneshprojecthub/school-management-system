package com.schoolerp.service;

import com.schoolerp.entity.*;
import com.schoolerp.exception.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransportService {

    private final TransportRouteRepository   routeRepository;
    private final BusRepository              busRepository;
    private final StudentTransportRepository studentTransportRepository;
    private final StudentRepository          studentRepository;

    @Transactional
    public TransportRoute createRoute(TransportRoute route) {
        if (routeRepository.findByRouteNumber(route.getRouteNumber()).isPresent())
            throw new DuplicateResourceException(
                    "Route number already exists: " + route.getRouteNumber());
        return routeRepository.save(route);
    }

    @Transactional
    public StudentTransport assignStudentToRoute(Long studentId, Long routeId,
                                                  Long busId, String boardingStop) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student", studentId));
        TransportRoute route = routeRepository.findById(routeId)
                .orElseThrow(() -> new EntityNotFoundException("TransportRoute", routeId));
        Bus bus = busRepository.findById(busId)
                .orElseThrow(() -> new EntityNotFoundException("Bus", busId));

        // remove any existing assignment
        studentTransportRepository.findByStudentId(studentId)
                .ifPresent(st -> studentTransportRepository.delete(st));

        StudentTransport st = StudentTransport.builder()
                .student(student)
                .route(route)
                .bus(bus)
                .boardingStop(boardingStop)
                .validFrom(LocalDate.now())
                .build();
        return studentTransportRepository.save(st);
    }

    public List<Bus> getBusesByRoute(Long routeId) {
        return busRepository.findByRouteId(routeId);
    }

    public List<StudentTransport> getStudentsByBus(Long busId) {
        return studentTransportRepository.findByBusId(busId);
    }

    public List<TransportRoute> getAllRoutes() {
        return routeRepository.findAll();
    }

    public List<Bus> getAllActiveBuses() {
        return busRepository.findByActive(true);
    }

    public TransportRoute findRouteById(Long id) {
        return routeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("TransportRoute", id));
    }
}
