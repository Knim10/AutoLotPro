package ui;

import bootstrap.SampleDataLoader;
import bootstrap.SampleServiceDataLoader;
import model.*;
import repository.*;
import service.AppointmentSchedulerService;
import service.ServiceQueueManager;
import sort.CarInventorySorter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import javax.swing.JEditorPane;


/**
 * Main Swing UI for AutoLot Pro.
 *
 * Tabs:
 *   - Inventory: view, search, sort, add vehicles, update status.
 *   - Service Queue: check-in form + triage queue view.
 *   - Test Drives: schedule test drives with conflict detection.
 *   - Reports: basic analytics and CSV export.
 *   - Help: HTML help/instructions for the app.
 */
public class AutoLotProApp extends JFrame {

    private final InMemoryInventoryRepository inventoryRepo;
    private final ServiceTicketRepository ticketRepo;
    private final ServiceQueueManager serviceQueueManager;
    private final AppointmentRepository appointmentRepo;
    private final AppointmentSchedulerService appointmentSchedulerService;

    // Inventory UI
    private JTable inventoryTable;
    private JComboBox<String> inventorySortCombo;
    private JTextField inventorySearchField;
    
    // Inventory form fields
    private JTextField inventoryVinField;
    private JTextField inventoryMakeField;
    private JTextField inventoryModelField;
    private JTextField inventoryYearField;
    private JTextField inventoryPriceField;
    private JTextField inventoryMileageField;
    private JComboBox<CarStatus> inventoryNewStatusCombo;
    private JComboBox<CarStatus> inventoryUpdateStatusCombo;

    // Service queue UI
    private JTable serviceQueueTable;
    private JLabel serviceHistoryLabel;
    private JTextField svcVinField;
    private JTextField svcFirstNameField;
    private JTextField svcLastNameField;
    private JTextField svcPhoneField;
    private JTextField svcDescField;
    private JTextField svcPromisedField; // "yyyy-MM-dd HH:mm"
    private JComboBox<ServiceSeverity> svcSeverityCombo;

    // Test drive UI
    private JTable appointmentTable;
    private JTable availableInventoryTable;
    private JTextField tdVinField;
    private JTextField tdFirstNameField;
    private JTextField tdLastNameField;
    private JTextField tdPhoneField;
    private JTextField tdEmailField;
    private JTextField tdStartField; // "yyyy-MM-dd HH:mm"
    private JSpinner tdDurationSpinner;
    private JTextField tdFilterVinField;
    
    // Reports
    private JTable reportsTable;
    
    // Simple sequential ID generator for service tickets
    private static int nextTicketNumber = 4;

    // Shared formatter for date-time fields
    private final DateTimeFormatter dateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    /**
     * Sets up repositories, loads sample data, and builds the tabbed UI.
     */
    public AutoLotProApp() {
        super("AutoLot Pro");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 650);
        setLocationRelativeTo(null);

        // Repos & managers
        inventoryRepo = new InMemoryInventoryRepository();
        ticketRepo = new InMemoryServiceTicketRepository();
        serviceQueueManager = new ServiceQueueManager(ticketRepo);
        appointmentRepo = new InMemoryAppointmentRepository();
        appointmentSchedulerService =
                new AppointmentSchedulerService(appointmentRepo, inventoryRepo);

        // Seed sample inventory and service tickets
        SampleDataLoader.loadSampleInventory(inventoryRepo);
        SampleServiceDataLoader.loadSampleServiceTickets(serviceQueueManager, ticketRepo);

        // Build UI layout
        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Inventory", createInventoryPanel());
        tabs.addTab("Service Queue", createServiceQueuePanel());
        tabs.addTab("Test Drives", createTestDrivePanel());
        tabs.addTab("Reports", createReportsPanel());
        tabs.addTab("Help", createHelpPanel());

        add(tabs, BorderLayout.CENTER);
    }

    // ---------- Inventory tab ----------

    /**
     * Builds the Inventory tab:
     *   - Center table of inventory
     *   - Search + sort bar
     *   - Add new vehicle form
     *   - Update status form
     */
    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel header = new JLabel("Inventory View", SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(header, BorderLayout.NORTH);

        // ----- CENTER: table -----
        inventoryTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // ----- SOUTH: search/sort + add/update forms -----
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));

        // --- Search & sort bar ---
        JPanel searchSortPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchSortPanel.add(new JLabel("Search (VIN/Make/Model):"));
        inventorySearchField = new JTextField(15);
        searchSortPanel.add(inventorySearchField);

        JButton searchButton = new JButton("Apply");
        searchButton.addActionListener(e -> refreshInventoryTable());
        searchSortPanel.add(searchButton);

        searchSortPanel.add(new JLabel("Sort by:"));
        inventorySortCombo = new JComboBox<>(new String[]{
            "Price (Low → High)",
            "Price (High → Low)",
            "Mileage (Low → High)",
            "Mileage (High → Low)",
            "Date Added (Oldest First)",
            "Days on Lot (Most → Least)"
        });
        searchSortPanel.add(inventorySortCombo);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshInventoryTable());
        searchSortPanel.add(refreshButton);

        bottomPanel.add(searchSortPanel);

        // --- Add / Update forms ---
        JPanel formsPanel = new JPanel(new GridLayout(2, 1));

        // Row 1: Add new vehicle
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add New Vehicle"));

        addPanel.add(new JLabel("VIN:"));
        inventoryVinField = new JTextField(8);
        addPanel.add(inventoryVinField);

        addPanel.add(new JLabel("Year:"));
        inventoryYearField = new JTextField(4);
        addPanel.add(inventoryYearField);

        addPanel.add(new JLabel("Make:"));
        inventoryMakeField = new JTextField(8);
        addPanel.add(inventoryMakeField);

        addPanel.add(new JLabel("Model:"));
        inventoryModelField = new JTextField(8);
        addPanel.add(inventoryModelField);

        addPanel.add(new JLabel("Price:"));
        inventoryPriceField = new JTextField(7);
        addPanel.add(inventoryPriceField);

        addPanel.add(new JLabel("Mileage:"));
        inventoryMileageField = new JTextField(7);
        addPanel.add(inventoryMileageField);

        addPanel.add(new JLabel("Status:"));
        inventoryNewStatusCombo = new JComboBox<>(CarStatus.values());
        inventoryNewStatusCombo.setSelectedItem(CarStatus.AVAILABLE);
        addPanel.add(inventoryNewStatusCombo);

        JButton addVehicleButton = new JButton("Add Vehicle");
        addVehicleButton.addActionListener(e -> handleAddVehicle());
        addPanel.add(addVehicleButton);

        formsPanel.add(addPanel);

        // Row 2: Update status of selected vehicle
        JPanel updatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        updatePanel.setBorder(BorderFactory.createTitledBorder("Update Status of Selected Vehicle"));

        updatePanel.add(new JLabel("New Status:"));
        inventoryUpdateStatusCombo = new JComboBox<>(CarStatus.values());
        updatePanel.add(inventoryUpdateStatusCombo);

        JButton updateStatusButton = new JButton("Update Status");
        updateStatusButton.addActionListener(e -> handleUpdateSelectedVehicleStatus());
        updatePanel.add(updateStatusButton);

        formsPanel.add(updatePanel);

        bottomPanel.add(formsPanel);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Initial population of the table
        refreshInventoryTable();

        return panel;
    }

    /**
     * Reloads the inventory table:
     *   - Pulls all vehicles from inventoryRepo.
     *   - Applies text filter on VIN/make/model (if provided).
     *   - Applies selected sort option via CarInventorySorter.
     *   - Binds the result to the JTable using a non-editable table model.
     */
    private void refreshInventoryTable() {
        List<Car> cars = inventoryRepo.findAll();

        // Simple text filter: VIN, make, or model contains the query
        String query = inventorySearchField != null
                ? inventorySearchField.getText().trim().toLowerCase()
                : "";
        if (!query.isEmpty()) {
            cars = cars.stream()
                    .filter(c ->
                            c.getVin().toLowerCase().contains(query) ||
                            c.getMake().toLowerCase().contains(query) ||
                            c.getModel().toLowerCase().contains(query))
                    .toList();
        }

        String selectedSort = inventorySortCombo != null
                ? (String) inventorySortCombo.getSelectedItem()
                : null;

        // Delegate sorting logic to the CarInventorySorter
        if (selectedSort != null) {
            switch (selectedSort) {
                case "Price (Low → High)" ->
                        cars = CarInventorySorter.sortByPriceAscending(cars);
                case "Price (High → Low)" ->
                        cars = CarInventorySorter.sortByPriceDescending(cars);
                case "Mileage (Low → High)" ->
                        cars = CarInventorySorter.sortByMileageAscending(cars);
                case "Mileage (High → Low)" ->
                        cars = CarInventorySorter.sortByMileageDescending(cars);
                case "Date Added (Oldest First)" ->
                        cars = CarInventorySorter.sortByDateAddedOldestFirst(cars);
                case "Days on Lot (Most → Least)" ->
                        cars = CarInventorySorter.sortByDaysOnLotDescending(cars);
                default -> { }
            }
        }

        String[] columnNames = {"VIN", "Year", "Make", "Model", "Price", "Mileage", "Status", "Date Added"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Car c : cars) {
            Object[] row = {
                    c.getVin(),
                    c.getYear(),
                    c.getMake(),
                    c.getModel(),
                    String.format("$%,.2f", c.getPrice()),
                    String.format("%,d", c.getMileage()),
                    c.getStatus(),
                    c.getDateAdded()
            };
            model.addRow(row);
        }

        inventoryTable.setModel(model);
    }

    // ---------- Service queue tab (with check-in form) ----------

    /**
     * Builds the Service Queue tab:
     *   - Check-in form at top.
     *   - Triage queue table in center.
     *   - Process button + history summary at bottom.
     */
    private JPanel createServiceQueuePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Top: header + check-in form
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        JLabel header = new JLabel("Service Queue (Check-in & Triage)", SwingConstants.CENTER);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 16f));
        topPanel.add(header);

        JPanel form = new JPanel(new GridLayout(3, 1));

        // Row 1: VIN + severity + promised
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("VIN:"));
        svcVinField = new JTextField(10);
        row1.add(svcVinField);

        row1.add(new JLabel("Severity:"));
        svcSeverityCombo = new JComboBox<>(ServiceSeverity.values());
        row1.add(svcSeverityCombo);

        row1.add(new JLabel("Promised By (yyyy-MM-dd HH:mm, optional):"));
        svcPromisedField = new JTextField(16);
        row1.add(svcPromisedField);

        // Row 2: customer info
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("First Name:"));
        svcFirstNameField = new JTextField(10);
        row2.add(svcFirstNameField);

        row2.add(new JLabel("Last Name:"));
        svcLastNameField = new JTextField(10);
        row2.add(svcLastNameField);

        row2.add(new JLabel("Phone:"));
        svcPhoneField = new JTextField(10);
        row2.add(svcPhoneField);

        // Row 3: description + button
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row3.add(new JLabel("Concern:"));
        svcDescField = new JTextField(25);
        row3.add(svcDescField);

        JButton checkInButton = new JButton("Check In");
        checkInButton.addActionListener(e -> handleServiceCheckIn());
        row3.add(checkInButton);

        form.add(row1);
        form.add(row2);
        form.add(row3);

        topPanel.add(form);

        panel.add(topPanel, BorderLayout.NORTH);

        // Center: queue table
        serviceQueueTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(serviceQueueTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Bottom: process & history
        JPanel bottomBar = new JPanel(new BorderLayout());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton processNextButton = new JButton("Process Next Ticket");
        processNextButton.addActionListener(e -> processNextTicket());
        buttonPanel.add(processNextButton);
        bottomBar.add(buttonPanel, BorderLayout.WEST);

        serviceHistoryLabel = new JLabel();
        bottomBar.add(serviceHistoryLabel, BorderLayout.EAST);

        panel.add(bottomBar, BorderLayout.SOUTH);

        refreshServiceQueueTable();

        return panel;
    }

    /**
     * Handles creation of a new ServiceTicket from the check-in form.
     * Validates VIN and description, parses promised-by time if present,
     * builds a Customer, generates a ticket ID (T001, T002, ...),
     * enqueues the ticket, and refreshes the view.
     */
    private void handleServiceCheckIn() {
        String vin = svcVinField.getText().trim();
        String firstName = svcFirstNameField.getText().trim();
        String lastName = svcLastNameField.getText().trim();
        String phone = svcPhoneField.getText().trim();
        String desc = svcDescField.getText().trim();
        String promisedText = svcPromisedField.getText().trim();
        ServiceSeverity severity = (ServiceSeverity) svcSeverityCombo.getSelectedItem();

        if (vin.isEmpty()) {
            showError("VIN is required for service check-in.");
            return;
        }
        if (desc.isEmpty()) {
            showError("Please enter a brief description of the concern.");
            return;
        }

        LocalDateTime promisedBy = null;
        if (!promisedText.isEmpty()) {
            try {
                promisedBy = LocalDateTime.parse(promisedText, dateTimeFormatter);
            } catch (DateTimeParseException ex) {
                showError("Invalid promised-by date/time. Use format yyyy-MM-dd HH:mm.");
                return;
            }
        }

        // Customer ID can still be a UUID; it's mostly internal
        Customer customer = new Customer(
            "SVC-" + UUID.randomUUID(),
            firstName.isEmpty() ? "(Service)" : firstName,
            lastName,
            phone,
            ""
        );

        // Sequential service ticket ID (T001, T002, ...)
        String ticketId = String.format("T%03d", nextTicketNumber++);

        ServiceTicket ticket = new ServiceTicket(
                ticketId,
                vin,
                customer,
                LocalDateTime.now(),
                promisedBy,
                severity,
                ServiceStatus.OPEN,
                desc
        );

        serviceQueueManager.enqueue(ticket);
        JOptionPane.showMessageDialog(this,
            "Service ticket created: " + ticket.getId(),
            "Service Check-In",
            JOptionPane.INFORMATION_MESSAGE);

        clearServiceCheckInForm();
        refreshServiceQueueTable();
    }

    /**
     * Resets all fields on the service check-in form.
     */
    private void clearServiceCheckInForm() {
        svcVinField.setText("");
        svcFirstNameField.setText("");
        svcLastNameField.setText("");
        svcPhoneField.setText("");
        svcDescField.setText("");
        svcPromisedField.setText("");
        if (svcSeverityCombo != null) {
            svcSeverityCombo.setSelectedItem(ServiceSeverity.MEDIUM);
        }
    }

    /**
     * Dequeues the next highest-priority service ticket (if any)
     * and shows a message dialog indicating which ticket is being processed.
     * Always refreshes the queue table afterward.
     */
    private void processNextTicket() {
        ServiceTicket next = serviceQueueManager.dequeueNext();
        if (next == null) {
            JOptionPane.showMessageDialog(this,
                    "No tickets in the queue.",
                    "Service Queue",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Processing ticket " + next.getId() +
                            " (" + next.getDescription() + ")",
                    "Service Queue",
                    JOptionPane.INFORMATION_MESSAGE);
        }
        refreshServiceQueueTable();
    }

    /**
     * Rebuilds the service queue table from the current snapshot.
     * Also updates the history/queue size label at the bottom of the tab.
     */
    private void refreshServiceQueueTable() {
        List<ServiceTicket> queued = serviceQueueManager.snapshotQueue();

        String[] columnNames = {"ID", "VIN", "Customer", "Severity", "Promised By", "Created At", "Description"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        for (ServiceTicket t : queued) {
            String customerName = t.getCustomer() != null
                    ? t.getCustomer().getFirstName() + " " + t.getCustomer().getLastName()
                    : "(n/a)";

            String promised = t.getPromisedBy() != null
                    ? t.getPromisedBy().format(dateTimeFormatter)
                    : "(none)";
            String created = t.getCreatedAt() != null
                    ? t.getCreatedAt().format(dateTimeFormatter)
                    : "(n/a)";

            Object[] row = {
                    t.getId(),
                    t.getVin(),
                    customerName,
                    t.getSeverity(),
                    promised,
                    created,
                    t.getDescription()
            };
            model.addRow(row);
        }

        serviceQueueTable.setModel(model);

        int queueSize = queued.size();
        int historySize = serviceQueueManager.getHistory().size();
        serviceHistoryLabel.setText("In queue: " + queueSize + " | Completed (history): " + historySize);
    }

    /**
     * Utility method to show an error dialog with a given message.
     */
    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ---------- Test Drives tab ----------

    /**
     * Builds the Test Drives tab:
     *   - Top: test-drive scheduling form
     *   - Center: table of scheduled appointments
     *   - Bottom: compact table of available/in-service vehicles
     *             plus a "Use Selected Vehicle for VIN" button.
     */
    private JPanel createTestDrivePanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel header = new JLabel("Test-Drive Scheduling", SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 1));

        // Row 1: VIN + start + duration
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("VIN:"));
        tdVinField = new JTextField(10);
        row1.add(tdVinField);

        row1.add(new JLabel("Start (yyyy-MM-dd HH:mm):"));
        tdStartField = new JTextField(16);
        row1.add(tdStartField);

        row1.add(new JLabel("Duration (minutes):"));
        tdDurationSpinner = new JSpinner(new SpinnerNumberModel(60, 15, 240, 15));
        row1.add(tdDurationSpinner);

        // Row 2: customer info
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("First Name:"));
        tdFirstNameField = new JTextField(8);
        row2.add(tdFirstNameField);

        row2.add(new JLabel("Last Name:"));
        tdLastNameField = new JTextField(8);
        row2.add(tdLastNameField);

        row2.add(new JLabel("Phone:"));
        tdPhoneField = new JTextField(10);
        row2.add(tdPhoneField);

        row2.add(new JLabel("Email:"));
        tdEmailField = new JTextField(12);
        row2.add(tdEmailField);

        // Row 3: buttons + VIN filter
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton scheduleButton = new JButton("Schedule Test Drive");
        scheduleButton.addActionListener(e -> handleScheduleTestDrive());
        row3.add(scheduleButton);

        row3.add(new JLabel("Filter by VIN:"));
        tdFilterVinField = new JTextField(10);
        row3.add(tdFilterVinField);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {
            refreshAppointmentTable();
            refreshAvailableVehiclesForTestDrives();
        });
        row3.add(refreshButton);

        form.add(row1);
        form.add(row2);
        form.add(row3);

        panel.add(form, BorderLayout.NORTH);

        // Center: appointment list
        appointmentTable = new JTable();
        JScrollPane apptScrollPane = new JScrollPane(appointmentTable);
        panel.add(apptScrollPane, BorderLayout.CENTER);

        // Bottom: small list of available vehicles
        JPanel bottomPanel = new JPanel(new BorderLayout());

        JPanel bottomHeaderPanel = new JPanel(new BorderLayout());
        JLabel bottomLabel = new JLabel("Available Vehicles (Make / Model / Year / VIN)", SwingConstants.LEFT);
        bottomHeaderPanel.add(bottomLabel, BorderLayout.WEST);

        // Button to copy VIN from selection into the form
        JButton useSelectedButton = new JButton("Use Selected Vehicle for VIN");
        useSelectedButton.addActionListener(e -> handleUseSelectedAvailableVehicle());
        bottomHeaderPanel.add(useSelectedButton, BorderLayout.EAST);

        bottomPanel.add(bottomHeaderPanel, BorderLayout.NORTH);
        
        availableInventoryTable = new JTable();
        JScrollPane availScrollPane = new JScrollPane(availableInventoryTable);
        // keep it small-ish
        availScrollPane.setPreferredSize(new Dimension(100, 120));
        bottomPanel.add(availScrollPane, BorderLayout.CENTER);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        // Initial population
        refreshAppointmentTable();
        refreshAvailableVehiclesForTestDrives();

        // (Note: the following duplicate calls are harmless but redundant)
        refreshAppointmentTable();
        refreshAvailableVehiclesForTestDrives();

        return panel;
    }

    // ---------- Reports tab ----------

    /**
     * Builds the Reports tab:
     *   - Top area to select and run reports + CSV export.
     *   - Center table to render report results.
     */
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel header = new JLabel("Reports & Analytics", SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(header, BorderLayout.NORTH);

        // Report selector
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> reportSelector = new JComboBox<>(new String[]{
                "Top Movers (Oldest on Lot)",
                "Price Bands Summary",
                "Service Turnaround Times"
        });
        top.add(new JLabel("Select Report:"));
        top.add(reportSelector);

        JButton runButton = new JButton("Run Report");
        runButton.addActionListener(e -> runSelectedReport((String) reportSelector.getSelectedItem()));
        top.add(runButton);

        JButton exportCsvButton = new JButton("Export to CSV");
        exportCsvButton.addActionListener(e -> exportReportToCsv());
        top.add(exportCsvButton);

        panel.add(top, BorderLayout.NORTH);

        // Report output
        reportsTable = new JTable();
        panel.add(new JScrollPane(reportsTable), BorderLayout.CENTER);

        return panel;
    }

    /**
     * Dispatches to the appropriate report method based on the selected name.
     */
    private void runSelectedReport(String reportName) {
        switch (reportName) {
            case "Top Movers (Oldest on Lot)" -> runTopMoversReport();
            case "Price Bands Summary"        -> runPriceBandsReport();
            case "Service Turnaround Times"   -> runServiceTurnaroundReport();
            default -> showError("Unknown report type");
        }
    }

    /**
     * Report: lists vehicles with the most days on lot first.
     */
    private void runTopMoversReport() {
        List<Car> cars = inventoryRepo.findAll().stream()
                .sorted((c1, c2) -> {
                    long d1 = java.time.temporal.ChronoUnit.DAYS.between(c1.getDateAdded(), java.time.LocalDate.now());
                    long d2 = java.time.temporal.ChronoUnit.DAYS.between(c2.getDateAdded(), java.time.LocalDate.now());
                    return Long.compare(d2, d1); // most days-on-lot first
                })
                .toList();

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"VIN", "Make", "Model", "Year", "Days on Lot", "Status"}, 0);

        for (Car c : cars) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(c.getDateAdded(), java.time.LocalDate.now());
            model.addRow(new Object[]{
                    c.getVin(),
                    c.getMake(),
                    c.getModel(),
                    c.getYear(),
                    days,
                    c.getStatus()
            });
        }

        reportsTable.setModel(model);
    }

    /**
     * Report: groups inventory into price bands and shows counts per band.
     */
    private void runPriceBandsReport() {
        List<Car> cars = inventoryRepo.findAll();

        int under10 = 0, band10to20 = 0, band20to30 = 0, over30 = 0;

        for (Car c : cars) {
            if (c.getPrice() < 10000) under10++;
            else if (c.getPrice() < 20000) band10to20++;
            else if (c.getPrice() < 30000) band20to30++;
            else over30++;
        }

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Price Band", "Count"}, 0);

        model.addRow(new Object[]{"Under $10,000", under10});
        model.addRow(new Object[]{"$10,000 – $19,999", band10to20});
        model.addRow(new Object[]{"$20,000 – $29,999", band20to30});
        model.addRow(new Object[]{"$30,000 and above", over30});

        reportsTable.setModel(model);
    }

    /**
     * Report: estimates service turnaround hours based on created time
     * and promisedBy (used as a proxy for completion).
     */
    private void runServiceTurnaroundReport() {
        List<ServiceTicket> history = serviceQueueManager.getHistory();

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Ticket ID", "VIN", "Created", "Completed", "Hours"}, 0);

        for (ServiceTicket t : history) {
            LocalDateTime created = t.getCreatedAt();
            LocalDateTime completed = t.getPromisedBy();   // placeholder for "completion" time

            if (completed == null) continue;

            long hours = java.time.Duration.between(created, completed).toHours();

            model.addRow(new Object[]{
                    t.getId(),
                    t.getVin(),
                    created.format(dateTimeFormatter),
                    completed.format(dateTimeFormatter),
                    hours
            });
        }

        reportsTable.setModel(model);
    }

    /**
     * Exports the currently displayed report to a CSV file chosen via JFileChooser.
     */
    private void exportReportToCsv() {
        if (reportsTable.getModel() == null) {
            showError("No report to export.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("report.csv"));
    
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        java.io.File file = chooser.getSelectedFile();

        try (java.io.PrintWriter out = new java.io.PrintWriter(file)) {
            DefaultTableModel model = (DefaultTableModel) reportsTable.getModel();
            int cols = model.getColumnCount();

            // Header row
            for (int c = 0; c < cols; c++) {
                out.print(model.getColumnName(c));
                if (c < cols - 1) out.print(",");
            }
            out.println();

            // Data rows
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < cols; c++) {
                    out.print(model.getValueAt(r, c));
                    if (c < cols - 1) out.print(",");
                }
                out.println();
            }

            JOptionPane.showMessageDialog(this, "Report exported successfully!");

        } catch (Exception ex) {
            showError("Error exporting CSV: " + ex.getMessage());
        }
    }

    // ---------- Help tab ----------

    /**
     * Builds the Help tab, using a JEditorPane with HTML content
     * to render formatted instructions and tips for the app.
     */
    private JPanel createHelpPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel header = new JLabel("AutoLot Pro – Help & Overview", SwingConstants.CENTER);
        header.setFont(header.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(header, BorderLayout.NORTH);

        JEditorPane helpPane = new JEditorPane();
        helpPane.setContentType("text/html");
        helpPane.setEditable(false);

        helpPane.setText("""
                <html>
                <head>
                  <style>
                    body {
                      font-family: sans-serif;
                      margin: 8px;
                    }
                    h1 {
                      font-size: 20px;
                      margin-bottom: 4px;
                    }
                    h2 {
                      font-size: 16px;
                      margin-top: 16px;
                      margin-bottom: 4px;
                      border-bottom: 1px solid #ccc;
                      padding-bottom: 2px;
                    }
                    h3 {
                      font-size: 14px;
                      margin-top: 10px;
                      margin-bottom: 2px;
                    }
                    ul {
                      margin-top: 4px;
                      margin-bottom: 8px;
                      padding-left: 18px;
                    }
                    li {
                      margin-bottom: 2px;
                    }
                    .section {
                      margin-bottom: 10px;
                    }
                    .tagline {
                      color: #555;
                      font-style: italic;
                      margin-bottom: 8px;
                    }
                    .version {
                      margin-top: 16px;
                      font-size: 11px;
                      color: #777;
                    }
                    .highlight {
                      background-color: #f2f6ff;
                      border-left: 3px solid #4a76d1;
                      padding: 6px 8px;
                      margin: 6px 0;
                    }
                  </style>
                </head>
                <body>
                  <h1>Welcome to AutoLot Pro</h1>
                  <div class="tagline">
                    A simple dealership assistant for inventory, service, and test drives.
                  </div>

                  <div class="highlight">
                    <b>Quick tip:</b> Most tasks start by selecting a vehicle or ticket in a table,
                    then using the buttons in the bottom panels.
                  </div>

                  <div class="section">
                    <h2>Inventory Tab</h2>
                    <ul>
                      <li><b>View inventory:</b> See all vehicles with VIN, year, make, model, price, mileage, and status.</li>
                      <li><b>Search:</b> Filter by VIN, make, or model using the search box.</li>
                      <li><b>Sort:</b> Use the sort dropdown to order by price, mileage, date added, or days on lot.</li>
                      <li><b>Add vehicle:</b> Fill in VIN, year, make, model, price, mileage, and status, then click
                          <i>Add Vehicle</i> to insert a new car into inventory.</li>
                      <li><b>Update status:</b> Select a row, choose a new status (e.g. AVAILABLE, IN_SERVICE, SOLD),
                          then click <i>Update Status</i>.</li>
                      <li><b>Sync with Test Drives:</b> Changes to status automatically update the “Available Vehicles”
                          list on the Test Drives tab.</li>
                    </ul>
                  </div>

                  <div class="section">
                    <h2>Service Queue Tab</h2>
                    <ul>
                      <li><b>Check-in:</b> Enter VIN, customer info, severity, optional promised-by time, and a brief
                          description, then click <i>Check In</i> to create a service ticket.</li>
                      <li><b>Priority queue:</b> Tickets are ordered by severity (CRITICAL → LOW), then promised-by,
                          then created time.</li>
                      <li><b>Process tickets:</b> Click <i>Process Next Ticket</i> to dequeue the highest-priority job
                          and add it to the history.</li>
                      <li><b>History:</b> Completed tickets are kept so they can be used in reports
                          (e.g. service turnaround times).</li>
                    </ul>
                  </div>

                  <div class="section">
                    <h2>Test Drives Tab</h2>
                    <h3>Scheduling</h3>
                    <ul>
                      <li><b>Form:</b> Enter VIN, start date/time, duration, and customer contact info.</li>
                      <li><b>Conflict detection:</b> The scheduler prevents overlapping appointments for the same VIN.</li>
                      <li><b>Back-to-back allowed:</b> Appointments that start exactly when a previous one ends are allowed.</li>
                    </ul>
                    <h3>Available Vehicles</h3>
                    <ul>
                      <li>The list at the bottom shows vehicles with status <b>AVAILABLE</b> or <b>IN_SERVICE</b>.</li>
                      <li>Select a vehicle in the list and click
                          <b>Use Selected Vehicle for VIN</b> to auto-fill the VIN in the form.</li>
                      <li>This list updates whenever you add a vehicle or change a vehicle’s status on the Inventory tab.</li>
                    </ul>
                  </div>

                  <div class="section">
                    <h2>Reports Tab</h2>
                    <ul>
                      <li><b>Top Movers (Oldest on Lot):</b> Sorts vehicles by days on lot (longest first) to highlight stale inventory.</li>
                      <li><b>Price Bands Summary:</b> Groups vehicles into price ranges (e.g. under $10k, 10k–20k, etc.).</li>
                      <li><b>Service Turnaround Times:</b> Shows how long service tickets took based on created/target times.</li>
                      <li><b>Export to CSV:</b> Click <i>Export to CSV</i> to save the current report to a .csv file for use
                          in Excel or other tools.</li>
                    </ul>
                  </div>

                  <div class="section">
                    <h2>Tips & Shortcuts</h2>
                    <ul>
                      <li>Use the <b>Refresh</b> buttons on each tab if you change data and want to be sure tables are up to date.</li>
                      <li>Use the VIN-selection button in the Test Drives tab to avoid typing VINs by hand.</li>
                      <li>Service severity and promised-by times directly affect ticket ordering in the queue.</li>
                      <li>You can run multiple reports in a row; each one replaces the contents of the Reports table.</li>
                    </ul>
                  </div>

                  <div class="version">
                    AutoLot Pro – Student Edition<br/>
                    Designed for Java, Swing, and unit-testing practice.
                  </div>
                </body>
                </html>
                """);

        JScrollPane scrollPane = new JScrollPane(helpPane);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ---------- Test-drive scheduling logic ----------

    /**
     * Reads form values, validates VIN and start time, builds a Customer,
     * and delegates scheduling to AppointmentSchedulerService.
     * On success, shows a confirmation, clears the form, and refreshes
     * both the appointments table and the available-vehicles list.
     */
    private void handleScheduleTestDrive() {
        String vin = tdVinField.getText().trim();
        String firstName = tdFirstNameField.getText().trim();
        String lastName = tdLastNameField.getText().trim();
        String phone = tdPhoneField.getText().trim();
        String email = tdEmailField.getText().trim();
        String startText = tdStartField.getText().trim();
        int durationMinutes = (Integer) tdDurationSpinner.getValue();

        if (vin.isEmpty()) {
            showError("VIN is required for a test drive.");
            return;
        }
        if (startText.isEmpty()) {
            showError("Start date/time is required.");
            return;
        }

        LocalDateTime start;
        try {
            start = LocalDateTime.parse(startText, dateTimeFormatter);
        } catch (DateTimeParseException ex) {
            showError("Invalid start date/time. Use format yyyy-MM-dd HH:mm.");
            return;
        }

        Customer customer = new Customer(
            "TD-" + UUID.randomUUID(),
            firstName.isEmpty() ? "(Test Drive)" : firstName,
            lastName,
            phone,
            email
        );

        try {
            Appointment appt = appointmentSchedulerService.scheduleTestDrive(
                customer,
                vin,
                start,
                durationMinutes
            );
            JOptionPane.showMessageDialog(this,
                "Test drive scheduled: " + appt.getId(),
                "Test Drives",
                JOptionPane.INFORMATION_MESSAGE);
        
            clearTestDriveForm();
            refreshAppointmentTable();
            refreshAvailableVehiclesForTestDrives();

        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Resets all fields on the test drive form to default values.
     */
    private void clearTestDriveForm() {
        tdVinField.setText("");
        tdFirstNameField.setText("");
        tdLastNameField.setText("");
        tdPhoneField.setText("");
        tdEmailField.setText("");
        tdStartField.setText("");
        tdDurationSpinner.setValue(60);
    }

    /**
     * Refreshes the appointments table:
     *   - Pulls all appointments from the scheduler.
     *   - Optionally filters by VIN substring.
     *   - Formats start/end times.
     */
    private void refreshAppointmentTable() {
        String filterVin = tdFilterVinField != null
                ? tdFilterVinField.getText().trim()
                : "";

        List<Appointment> appointments = appointmentSchedulerService.getAllAppointments();
        if (!filterVin.isEmpty()) {
            String filterLower = filterVin.toLowerCase();
            appointments = appointments.stream()
                    .filter(a -> a.getVin().toLowerCase().contains(filterLower))
                    .toList();
        }

        String[] columnNames = {"ID", "VIN", "Customer", "Type", "Start", "End"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        for (Appointment a : appointments) {
            String customerName = a.getCustomer() != null
                    ? a.getCustomer().getFirstName() + " " + a.getCustomer().getLastName()
                    : "(n/a)";

            String start = a.getStartTime() != null
                    ? a.getStartTime().format(dateTimeFormatter)
                    : "(n/a)";
            String end = a.getEndTime() != null
                    ? a.getEndTime().format(dateTimeFormatter)
                    : "(n/a)";

            Object[] row = {
                    a.getId(),
                    a.getVin(),
                    customerName,
                    a.getType(),
                    start,
                    end
            };
            model.addRow(row);
        }

        appointmentTable.setModel(model);
    }

    /**
     * Rebuilds the bottom test-drive inventory list, showing only vehicles
     * that are AVAILABLE or IN_SERVICE and sorting them by make/model/year.
     */
    private void refreshAvailableVehiclesForTestDrives() {
        // Show vehicles that are AVAILABLE or IN_SERVICE for test drives
        List<Car> availableCars = inventoryRepo.findAll().stream()
            .filter(c -> c.getStatus() == CarStatus.AVAILABLE
                      || c.getStatus() == CarStatus.IN_SERVICE)
            .sorted((c1, c2) -> {
                int cmp = c1.getMake().compareToIgnoreCase(c2.getMake());
                if (cmp != 0) return cmp;
                cmp = c1.getModel().compareToIgnoreCase(c2.getModel());
                if (cmp != 0) return cmp;
                return Integer.compare(c2.getYear(), c1.getYear()); // newer first
            })
            .toList();

        String[] columnNames = {"Make", "Model", "Year", "VIN", "Status"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Car c : availableCars) {
            Object[] row = {
                c.getMake(),
                c.getModel(),
                c.getYear(),
                c.getVin(),
                c.getStatus()
            };
            model.addRow(row);
        }

        availableInventoryTable.setModel(model);
    }

    /**
     * Copies the VIN from the selected vehicle in the available-vehicles table
     * into the test-drive form's VIN field.
     */
    private void handleUseSelectedAvailableVehicle() {
        if (availableInventoryTable == null) {
            showError("No available vehicles table is initialized.");
            return;
        }

        int selectedRow = availableInventoryTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a vehicle from the list first.");
            return;
        }

        // Columns: Make, Model, Year, VIN, Status → VIN at index 3
        Object vinValue = availableInventoryTable.getValueAt(selectedRow, 3);
        if (vinValue == null) {
            showError("Selected row does not have a VIN.");
            return;
        }

        String vin = vinValue.toString();
        tdVinField.setText(vin);
    }

    // ---------- Inventory tab helpers: add/update ----------

    /**
     * Reads values from the "Add New Vehicle" form, validates and parses
     * them, constructs a new Car, and inserts it into inventoryRepo.
     * On success, it clears the form, refreshes the inventory table,
     * and refreshes the available vehicles list for test drives.
     */
    private void handleAddVehicle() {
        String vin = inventoryVinField.getText().trim();
        String make = inventoryMakeField.getText().trim();
        String model = inventoryModelField.getText().trim();
        String yearText = inventoryYearField.getText().trim();
        String priceText = inventoryPriceField.getText().trim();
        String mileageText = inventoryMileageField.getText().trim();
        CarStatus status = (CarStatus) inventoryNewStatusCombo.getSelectedItem();

        if (vin.isEmpty() || make.isEmpty() || model.isEmpty()
            || yearText.isEmpty() || priceText.isEmpty() || mileageText.isEmpty()) {
            showError("Please fill in VIN, year, make, model, price, and mileage.");
            return;
        }

        int year;
        int mileage;
        double price;

        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException ex) {
            showError("Year must be a valid integer.");
            return;
        }

        try {
            price = Double.parseDouble(priceText);
        } catch (NumberFormatException ex) {
            showError("Price must be a valid number.");
            return;
        }

        try {
            mileage = Integer.parseInt(mileageText);
        } catch (NumberFormatException ex) {
            showError("Mileage must be a valid integer.");
            return;
        }

        try {
            Car car = new Car(
                vin,
                make,
                model,
                year,
                price,
                mileage,
                java.time.LocalDate.now(),
                status != null ? status : CarStatus.AVAILABLE
            );

            // May throw if VIN already exists
            inventoryRepo.add(car);

            JOptionPane.showMessageDialog(this,
                "Vehicle added to inventory (VIN: " + vin + ")",
                "Inventory",
                JOptionPane.INFORMATION_MESSAGE);

            // Clear form fields
            inventoryVinField.setText("");
            inventoryYearField.setText("");
            inventoryMakeField.setText("");
            inventoryModelField.setText("");
            inventoryPriceField.setText("");
            inventoryMileageField.setText("");
            inventoryNewStatusCombo.setSelectedItem(CarStatus.AVAILABLE);

            // Refresh the main inventory grid
            refreshInventoryTable();

            // Refresh the available vehicles list on the Test Drives tab
            if (availableInventoryTable != null) {
                refreshAvailableVehiclesForTestDrives();
            }

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    /**
     * Updates the status of the currently selected vehicle in the inventory table,
     * using the value selected in the "New Status" combo box.
     * Refreshes both inventory and available-vehicles views afterward.
     */
    private void handleUpdateSelectedVehicleStatus() {
        int selectedRow = inventoryTable.getSelectedRow();
        if (selectedRow < 0) {
            showError("Please select a vehicle in the inventory table first.");
            return;
        }

        Object vinValue = inventoryTable.getValueAt(selectedRow, 0); // VIN column
        if (vinValue == null) {
            showError("Selected row does not contain a VIN.");
            return;
        }

        String vin = vinValue.toString();
        CarStatus newStatus = (CarStatus) inventoryUpdateStatusCombo.getSelectedItem();
        if (newStatus == null) {
            showError("Please choose a new status.");
            return;
        }

        inventoryRepo.findByVin(vin).ifPresentOrElse(car -> {
            car.setStatus(newStatus);
            inventoryRepo.upsert(car);

            JOptionPane.showMessageDialog(this,
                "Status for VIN " + vin + " updated to " + newStatus,
                "Inventory",
                JOptionPane.INFORMATION_MESSAGE);

            // Refresh main inventory grid
            refreshInventoryTable();

            // Refresh the available vehicles list on the Test Drives tab
            if (availableInventoryTable != null) {
                refreshAvailableVehiclesForTestDrives();
            }

        }, () -> showError("Could not find car for VIN: " + vin));
    }

    // ---------- Main entry point ----------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AutoLotProApp app = new AutoLotProApp();
            app.setVisible(true);
        });
    }
}
