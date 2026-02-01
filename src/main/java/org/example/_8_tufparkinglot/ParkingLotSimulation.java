package org.example._8_tufparkinglot;

import org.example._8_tufparkinglot.controller.AdminController;
import org.example._8_tufparkinglot.controller.EntryController;
import org.example._8_tufparkinglot.controller.ExitController;
import org.example._8_tufparkinglot.domain.PricingRule;
import org.example._8_tufparkinglot.domain.Ticket;
import org.example._8_tufparkinglot.domain.Vehicle;
import org.example._8_tufparkinglot.repository.FloorRepository;
import org.example._8_tufparkinglot.repository.PaymentRepository;
import org.example._8_tufparkinglot.repository.PricingRuleRepository;
import org.example._8_tufparkinglot.repository.SlotRepository;
import org.example._8_tufparkinglot.repository.TicketRepository;
import org.example._8_tufparkinglot.service.AdminService;
import org.example._8_tufparkinglot.service.PaymentService;
import org.example._8_tufparkinglot.service.PricingService;
import org.example._8_tufparkinglot.service.ReceiptService;
import org.example._8_tufparkinglot.service.SlotService;
import org.example._8_tufparkinglot.service.TicketService;

import java.util.List;
import java.util.UUID;

public class ParkingLotSimulation {
    public static void main(String[] args) {
        System.out.println("=== PARKING LOT LLD SIMULATION ===");
        System.out.println("This simulation demonstrates the complete parking lot system flow\n");

        // Initialize repositories
        TicketRepository ticketRepository = new TicketRepository();
        SlotRepository slotRepository = new SlotRepository();
        FloorRepository floorRepository = new FloorRepository();
        PricingRuleRepository pricingRuleRepository = new PricingRuleRepository();
        PaymentRepository paymentRepository = new PaymentRepository();

        // Initialize services
        TicketService ticketService = new TicketService(ticketRepository);
        SlotService slotService = new SlotService(slotRepository);
        PricingService pricingService = new PricingService(pricingRuleRepository);
        PaymentService paymentService = new PaymentService(paymentRepository);
        ReceiptService receiptService = new ReceiptService();
        AdminService adminService = new AdminService(floorRepository, slotRepository, pricingRuleRepository);

        // Initialize controllers
        EntryController entryController = new EntryController(ticketService, slotService);
        ExitController exitController = new ExitController(ticketService, pricingService, paymentService, receiptService, slotService);
        AdminController adminController = new AdminController(adminService);

        // === INITIALIZATION PHASE ===
        System.out.println("=== INITIALIZATION PHASE ===");
        adminController.initializeParkingLot();
        adminController.getParkingStatus();

        // === ENTRY FLOW SIMULATION ===
        System.out.println("\n=== ENTRY FLOW SIMULATION ===");

        // Simulate vehicle entries
        simulateVehicleEntry(entryController, "ABC123", Vehicle.VehicleType.CAR);
        simulateVehicleEntry(entryController, "XYZ789", Vehicle.VehicleType.BIKE);
        simulateVehicleEntry(entryController, "DEF456", Vehicle.VehicleType.TRUCK);

        // === EXIT FLOW SIMULATION ===
        System.out.println("\n=== EXIT FLOW SIMULATION ===");

        // Get active tickets for exit simulation
        List<UUID> activeTickets = ticketRepository.findActiveTickets().stream()
            .map(Ticket::getId)
            .toList();

        System.out.println("[REPOSITORY] Found " + activeTickets.size() + " active tickets");

        // Simulate vehicle exits
        for (UUID ticketId : activeTickets) {
            simulateVehicleExit(exitController, ticketId);
        }

        // === ADMIN OPERATIONS SIMULATION ===
        System.out.println("\n=== ADMIN OPERATIONS SIMULATION ===");
        simulateAdminOperations(adminController);

        // === FINAL STATUS ===
        System.out.println("\n=== FINAL STATUS ===");
        adminController.getParkingStatus();

        System.out.println("\n=== SIMULATION COMPLETED ===");
    }

    private static void simulateVehicleEntry(EntryController entryController, String licensePlate, Vehicle.VehicleType vehicleType) {
        System.out.println("\n--- Vehicle Entry Simulation ---");
        EntryController.EntryResult result = entryController.enterVehicle(licensePlate, vehicleType);

        if (result.success()) {
            System.out.println("✅ Entry successful - Ticket ID: " + result.ticketId());
        } else {
            System.out.println("❌ Entry failed: " + result.message());
        }
    }

    private static void simulateVehicleExit(ExitController exitController, UUID ticketId) {
        System.out.println("\n--- Vehicle Exit Simulation ---");
        ExitController.ExitResult result = exitController.exitVehicle(ticketId);

        if (result.success()) {
            System.out.println("✅ Exit successful - Receipt ID: " + result.receiptId());
            System.out.println("💰 Total Fee: $" + String.format("%.2f", result.fee()));
            System.out.println("💳 Payment Status: SUCCESS");

            // Generate receipt text
            String receiptText = exitController.generateReceiptText(ticketId);
            System.out.println(receiptText);
        } else {
            System.out.println("❌ Exit failed: " + result.message());
        }
    }

    private static void simulateAdminOperations(AdminController adminController) {
        System.out.println("\n--- Admin Operations Simulation ---");

        // Add a new floor
        adminController.addFloor(3);

        // Add slots to the new floor
        adminController.addSlotsToFloor(3, Vehicle.VehicleType.CAR, 10);
        adminController.addSlotsToFloor(3, Vehicle.VehicleType.EV, 5);

        // Update pricing for CAR
        adminController.updatePricingRule(Vehicle.VehicleType.CAR, 25.0, 60.0);

        // Update flat pricing for BIKE
        adminController.updateFlatPricing(Vehicle.VehicleType.BIKE, 35.0);

        // Update hourly pricing for TRUCK
        adminController.updateHourlyPricing(Vehicle.VehicleType.TRUCK, 40.0);

        // Add a new pricing rule for EV
        PricingRule newEvRule = new PricingRule(Vehicle.VehicleType.EV, 18.0, 50.0);
        adminController.addPricingRule(newEvRule);

        System.out.println("✅ Admin operations completed successfully");
    }
} 