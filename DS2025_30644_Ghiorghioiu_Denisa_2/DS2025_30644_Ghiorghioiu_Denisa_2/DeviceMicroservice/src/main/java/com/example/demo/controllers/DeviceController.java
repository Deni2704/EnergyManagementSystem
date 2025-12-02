package com.example.demo.controllers;

import com.example.demo.dtos.DeviceDTO;
import com.example.demo.dtos.DeviceDetailsDTO;
import com.example.demo.services.DeviceService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
@RestController
@RequestMapping("/device")
@Validated
@Tag(name = "Gestionarea Dispozitivelor (Device)", description = "Endpoint-uri pentru administrarea și interogarea dispozitivelor.")
public class DeviceController {

    private final DeviceService deviceService;

    public DeviceController(DeviceService deviceService) {
        this.deviceService = deviceService;
    }

    @GetMapping
    @Operation(summary = "Listează toate dispozitivele",
            description = "Returnează o listă scurtă de DTO-uri pentru toate dispozitivele.")
    public ResponseEntity<List<DeviceDTO>> getDevices() {
        return ResponseEntity.ok(deviceService.findDevices());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Adaugă un dispozitiv nou",
            description = "Creează un nou dispozitiv și returnează URL-ul resursei create.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Dispozitiv creat cu succes"),
            @ApiResponse(responseCode = "401", description = "Neautorizat (lipsă JWT)"),
            @ApiResponse(responseCode = "403", description = "Acces interzis (nu este ADMIN)")
    })
    public ResponseEntity<Void> create(@Valid @RequestBody DeviceDetailsDTO device) {
        UUID id = deviceService.insert(device);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(id)
                .toUri();
        return ResponseEntity.created(location).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obține detalii complete despre un dispozitiv",
            description = "Returnează detaliile dispozitivului pe baza ID-ului său.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detalii dispozitiv returnate"),
            @ApiResponse(responseCode = "404", description = "Dispozitivul nu a fost găsit")
    })
    public ResponseEntity<DeviceDetailsDTO> getDevice(@PathVariable UUID id) {
        return ResponseEntity.ok(deviceService.findDeviceById(id));
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Șterge un dispozitiv",
            description = "Șterge definitiv un dispozitiv pe baza ID-ului.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Dispozitiv șters cu succes"),
            @ApiResponse(responseCode = "403", description = "Acces interzis (nu este ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Dispozitivul nu a fost găsit")
    })
    public ResponseEntity<Void> deleteDevice(@PathVariable UUID id) {
        deviceService.delete(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizare completă (Full Update) a unui dispozitiv",
            description = "Înlocuiește complet datele unui dispozitiv existent.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dispozitiv actualizat cu succes"),
            @ApiResponse(responseCode = "403", description = "Acces interzis (nu este ADMIN)")
    })
    public ResponseEntity<DeviceDetailsDTO> updateDevice(
            @PathVariable UUID id,
            @Valid @RequestBody DeviceDetailsDTO deviceDTO) {
        DeviceDetailsDTO updated = deviceService.update(id, deviceDTO);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizare parțială (Partial Update) a unui dispozitiv",
            description = "Actualizează doar câmpurile specificate în body-ul cererii.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dispozitiv actualizat parțial"),
            @ApiResponse(responseCode = "403", description = "Acces interzis (nu este ADMIN)")
    })
    public ResponseEntity<DeviceDetailsDTO> patchUpdateDevice(
            @PathVariable UUID id,
            @RequestBody DeviceDetailsDTO deviceDTO) {
        DeviceDetailsDTO updated = deviceService.partialUpdate(id, deviceDTO);
        return ResponseEntity.ok(updated);
    }
    @GetMapping("/user/{userId}")
    @Operation(summary = "Obține device-urile unui utilizator",
            description = "Returnează toate device-urile asociate unui utilizator specific.")
    public ResponseEntity<List<DeviceDTO>> getDevicesByUser(@PathVariable UUID userId) {
        return ResponseEntity.ok(deviceService.getDevicesByUser(userId));
    }

    @DeleteMapping("/internal/user/{userId}")
    @Operation(summary = "Șterge toate dispozitivele unui utilizator (INTERN)",
            description = "Endpoint intern pentru ștergerea device-urilor când se șterge un user. Nu necesită autentificare.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Dispozitivele șterse cu succes (sau nu existau)")
    })
    public ResponseEntity<Void> deleteDevicesByUserInternal(@PathVariable UUID userId) {
        deviceService.deleteDevicesByUserId(userId);
        return ResponseEntity.noContent().build();
    }
}
