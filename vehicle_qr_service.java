// ============================================================================
//  VEHICLE SERVICE BOOKING & MANAGEMENT SYSTEM - COMPLETE BACKEND IN ONE FILE
// ============================================================================

package com.vehicle.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// ---------------------------------------------------------
// MAIN APPLICATION
// ---------------------------------------------------------
@SpringBootApplication
public class VehicleServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(VehicleServiceApplication.class, args);
    }
}

// ============================================================================
//  MODEL CLASSES
// ============================================================================

package com.vehicle.service.model;

import javax.persistence.*;
import java.time.LocalDate;

// ---------------------------------------------------------
// MODEL: VehicleServiceType
// ---------------------------------------------------------
@Entity
@Table(name = "service_types")
class VehicleServiceType {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;
    private Double price;

    public VehicleServiceType() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}

// ---------------------------------------------------------
// MODEL: Mechanic
// ---------------------------------------------------------
@Entity
@Table(name = "mechanics")
class Mechanic {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String skill;

    public Mechanic() {}

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSkill() { return skill; }
    public void setSkill(String skill) { this.skill = skill; }
}

// ---------------------------------------------------------
// MODEL: Booking
// ---------------------------------------------------------
@Entity
@Table(name = "bookings")
class Booking {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerName;
    private String vehicleNumber;
    private LocalDate preferredDate;
    private String status;

    private Long serviceTypeId;
    private Long mechanicId;

    public Booking() {
        this.status = "PENDING";
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public LocalDate getPreferredDate() { return preferredDate; }
    public void setPreferredDate(LocalDate preferredDate) { this.preferredDate = preferredDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getServiceTypeId() { return serviceTypeId; }
    public void setServiceTypeId(Long serviceTypeId) { this.serviceTypeId = serviceTypeId; }
    public Long getMechanicId() { return mechanicId; }
    public void setMechanicId(Long mechanicId) { this.mechanicId = mechanicId; }
}

// ============================================================================
//  REPOSITORIES
// ============================================================================

package com.vehicle.service.repository;

import com.vehicle.service.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

// ------------- Service Type Repo ----------------
interface ServiceTypeRepository extends JpaRepository<VehicleServiceType, Long> {}

// ------------- Mechanic Repo --------------------
interface MechanicRepository extends JpaRepository<Mechanic, Long> {}

// ------------- Booking Repo ---------------------
interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStatus(String status);
}


// ============================================================================
//  SERVICES
// ============================================================================

package com.vehicle.service.service;

import com.vehicle.service.model.*;
import com.vehicle.service.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// ---------------------------------------------------------
// SERVICE: VehicleServiceTypeService
// ---------------------------------------------------------
@Service
class VehicleServiceTypeService {

    @Autowired
    private ServiceTypeRepository repo;

    public List<VehicleServiceType> getAllServices() {
        return repo.findAll();
    }

    public VehicleServiceType addService(VehicleServiceType service) {
        return repo.save(service);
    }
}

// ---------------------------------------------------------
// SERVICE: MechanicService
// ---------------------------------------------------------
@Service
class MechanicService {

    @Autowired
    private MechanicRepository repo;

    public List<Mechanic> getAllMechanics() {
        return repo.findAll();
    }

    public Mechanic addMechanic(Mechanic mechanic) {
        return repo.save(mechanic);
    }
}

// ---------------------------------------------------------
// SERVICE: BookingService
// ---------------------------------------------------------
@Service
class BookingService {

    @Autowired
    private BookingRepository repo;

    public Booking createBooking(Booking booking) {
        return repo.save(booking);
    }

    public List<Booking> getAllBookings() {
        return repo.findAll();
    }

    public Booking updateStatus(Long id, String status) {
        Booking booking = repo.findById(id).orElse(null);
        if (booking == null) return null;

        booking.setStatus(status);
        return repo.save(booking);
    }
}

// ---------------------------------------------------------
// SERVICE: QRCodeService
// ---------------------------------------------------------
package com.vehicle.service.service;

import com.google.zxing.*;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
class QRCodeService {

    public byte[] generateQRCode(String url, int width, int height) throws WriterException, IOException {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(url, BarcodeFormat.QR_CODE, width, height);

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matrix, "PNG", stream);

        return stream.toByteArray();
    }
}


// ============================================================================
//  CONTROLLERS
// ============================================================================

package com.vehicle.service.controller;

import com.vehicle.service.model.*;
import com.vehicle.service.service.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// ---------------------------------------------------------
// CONTROLLER: Service Types
// ---------------------------------------------------------
@RestController
@RequestMapping("/api/services")
@CrossOrigin("*")
class ServiceTypeController {

    @Autowired
    private VehicleServiceTypeService service;

    @GetMapping
    public List<VehicleServiceType> getAll() {
        return service.getAllServices();
    }

    @PostMapping
    public ResponseEntity<VehicleServiceType> add(@RequestBody VehicleServiceType st) {
        return ResponseEntity.ok(service.addService(st));
    }
}

// ---------------------------------------------------------
// CONTROLLER: Mechanics
// ---------------------------------------------------------
@RestController
@RequestMapping("/api/mechanics")
@CrossOrigin("*")
class MechanicController {

    @Autowired
    private MechanicService service;

    @GetMapping
    public List<Mechanic> getAll() {
        return service.getAllMechanics();
    }

    @PostMapping
    public ResponseEntity<Mechanic> add(@RequestBody Mechanic mechanic) {
        return ResponseEntity.ok(service.addMechanic(mechanic));
    }
}

// ---------------------------------------------------------
// CONTROLLER: Bookings
// ---------------------------------------------------------
@RestController
@RequestMapping("/api/bookings")
@CrossOrigin("*")
class BookingController {

    @Autowired
    private BookingService service;

    @GetMapping
    public List<Booking> getAll() {
        return service.getAllBookings();
    }

    @PostMapping
    public ResponseEntity<Booking> create(@RequestBody Booking booking) {
        return ResponseEntity.ok(service.createBooking(booking));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Booking> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Booking updated = service.updateStatus(id, status);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }
}

// ---------------------------------------------------------
// CONTROLLER: QR Codes
// ---------------------------------------------------------
@RestController
@RequestMapping("/api/qrcode")
@CrossOrigin("*")
class QRCodeController {

    @Autowired
    private QRCodeService qrService;

    @GetMapping("/generate/{bay}")
    public ResponseEntity<byte[]> generate(@PathVariable Integer bay) {
        try {
            String url = "http://localhost:8080/?bay=" + bay;
            byte[] image = qrService.generateQRCode(url, 300, 300);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(image);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

// ============================================================================
// END OF SINGLE FILE BACKEND
// ============================================================================
