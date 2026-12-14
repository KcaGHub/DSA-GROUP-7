import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

public class AirlineBoardingSystem {

    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    enum BoardingTier {
        PRE_BOARDING(0, "Pre-boarding"),
        GROUP_1(1, "Group 1"),
        GROUP_2(2, "Group 2"),
        GROUP_3(3, "Group 3"),
        GROUP_4(4, "Group 4"),
        GROUP_5(5, "Group 5"),
        GROUP_6(6, "Group 6");

        private final int order;
        private final String label;

        BoardingTier(int order, String label) {
            this.order = order;
            this.label = label;
        }

        public int getOrder() {
            return order;
        }

        public String getLabel() {
            return label;
        }
    }

    enum TicketClass {
        UNITED_POLARIS(1, "United Polaris"),
        UNITED_FIRST(2, "United First"),
        UNITED_BUSINESS(3, "United Business"),
        ECONOMY_PLUS(4, "Economy Plus"),
        UNITED_ECONOMY(5, "United Economy"),
        BASIC_ECONOMY(6, "Basic Economy*");

        private final int rank;
        private final String displayName;

        TicketClass(int rank, String displayName) {
            this.rank = rank;
            this.displayName = displayName;
        }

        public int getRank() {
            return rank;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isPremiumCabin() {
            return this == UNITED_POLARIS || this == UNITED_FIRST || this == UNITED_BUSINESS;
        }

        public boolean isMainOrPlusEconomy() {
            return this == ECONOMY_PLUS || this == UNITED_ECONOMY;
        }

        public static TicketClass fromChoice(int choice) {
            switch (choice) {
                case 1:
                    return UNITED_POLARIS;
                case 2:
                    return UNITED_FIRST;
                case 3:
                    return UNITED_BUSINESS;
                case 4:
                    return ECONOMY_PLUS;
                case 5:
                    return UNITED_ECONOMY;
                case 6:
                    return BASIC_ECONOMY;
                default:
                    return null;
            }
        }
    }

    enum SeatPosition {
        WINDOW("Window Seat"),
        EXIT_ROW("Exit Row Seat"),
        MIDDLE("Middle Seat"),
        AISLE("Aisle Seat"),
        NONE("No Seat / Unlisted");

        private final String label;

        SeatPosition(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public static SeatPosition fromChoice(int choice) {
            switch (choice) {
                case 1:
                    return WINDOW;
                case 2:
                    return EXIT_ROW;
                case 3:
                    return MIDDLE;
                case 4:
                    return AISLE;
                case 5:
                    return NONE;
                default:
                    return null;
            }
        }
    }

    enum PreBoardingReason {
        NONE("None"),
        DISABILITY("Customer with disability"),
        UNACCOMPANIED_MINOR("Unaccompanied minor"),
        CHILD_2_OR_YOUNGER("Flying with child 2 or younger"),
        ACTIVE_MILITARY("Active military member"),
        GLOBAL_SERVICES_OR_1K("Global Services / Premier 1K");

        private final String description;

        PreBoardingReason(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public static PreBoardingReason fromChoice(int choice) {
            switch (choice) {
                case 1:
                    return DISABILITY;
                case 2:
                    return UNACCOMPANIED_MINOR;
                case 3:
                    return CHILD_2_OR_YOUNGER;
                case 4:
                    return ACTIVE_MILITARY;
                case 5:
                    return GLOBAL_SERVICES_OR_1K;
                case 6:
                    return NONE;
                default:
                    return null;
            }
        }
    }

    enum Group1Eligibility {
        NONE("None"),
        PREMIER_PLATINUM_OR_GOLD("Premier Platinum / Gold"),
        STAR_ALLIANCE_GOLD("Star Alliance Gold");
        private final String description;

        Group1Eligibility(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public static Group1Eligibility fromChoice(int choice) {
            switch (choice) {
                case 1:
                    return PREMIER_PLATINUM_OR_GOLD;
                case 2:
                    return STAR_ALLIANCE_GOLD;
                case 3:
                    return NONE;
                default:
                    return null;
            }
        }
    }

    enum Group2Eligibility {
        NONE("None"),
        PREMIER_SILVER("Premier Silver"),
        STAR_ALLIANCE_SILVER("Star Alliance Silver"),
        PREMIER_ACCESS_OR_PRIORITY("Premier Access / Priority Boarding"),
        ELIGIBLE_UNITED_CARD("Eligible United Co-Branded Card");

        private final String description;

        Group2Eligibility(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }

        public static Group2Eligibility fromChoice(int choice) {
            switch (choice) {
                case 1:
                    return PREMIER_SILVER;
                case 2:
                    return STAR_ALLIANCE_SILVER;
                case 3:
                    return PREMIER_ACCESS_OR_PRIORITY;
                case 4:
                    return ELIGIBLE_UNITED_CARD;
                case 5:
                    return NONE;
                default:
                    return null;
            }
        }
    }

    static final class BoardingAssignment {
        final BoardingTier tier;
        final String reason;

        BoardingAssignment(BoardingTier tier, String reason) {
            this.tier = tier;
            this.reason = reason;
        }
    }

    static class Passenger {
        private final String bookingRef;
        private final String name;
        private final TicketClass ticketClass;
        private final SeatPosition seatPosition;
        private final PreBoardingReason preBoardingReason;
        private final Group1Eligibility group1Eligibility;
        private final Group2Eligibility group2Eligibility;
        private final boolean hasBoardingGroupListed;
        private final LocalDateTime checkInTime;
        private final BoardingTier assignedTier;
        private final String eligibilitySummary;

        public Passenger(String bookingRef,
                         String name,
                         TicketClass ticketClass,
                         SeatPosition seatPosition,
                         PreBoardingReason preBoardingReason,
                         Group1Eligibility group1Eligibility,
                         Group2Eligibility group2Eligibility,
                         boolean hasBoardingGroupListed,
                         LocalDateTime checkInTime) {
            this.bookingRef = bookingRef;
            this.name = name;
            this.ticketClass = ticketClass;
            this.seatPosition = seatPosition;
            this.preBoardingReason = preBoardingReason;
            this.group1Eligibility = group1Eligibility;
            this.group2Eligibility = group2Eligibility;
            this.hasBoardingGroupListed = hasBoardingGroupListed;
            this.checkInTime = checkInTime;

            BoardingAssignment assignment = determineBoardingAssignment();
            this.assignedTier = assignment.tier;
            this.eligibilitySummary = assignment.reason;
        }

        private BoardingAssignment determineBoardingAssignment() {
            if (preBoardingReason != PreBoardingReason.NONE) {
                return new BoardingAssignment(BoardingTier.PRE_BOARDING, preBoardingReason.getDescription());
            }
            if (group1Eligibility != Group1Eligibility.NONE) {
                return new BoardingAssignment(BoardingTier.GROUP_1, group1Eligibility.getDescription());
            }
            if (ticketClass.isPremiumCabin()) {
                return new BoardingAssignment(BoardingTier.GROUP_1, ticketClass.getDisplayName() + " Cabin");
            }
            if (group2Eligibility != Group2Eligibility.NONE) {
                return new BoardingAssignment(BoardingTier.GROUP_2, group2Eligibility.getDescription());
            }
            if (ticketClass == TicketClass.BASIC_ECONOMY || !hasBoardingGroupListed) {
                String reason = ticketClass == TicketClass.BASIC_ECONOMY
                        ? "Basic Economy*"
                        : "No boarding group listed on pass";
                return new BoardingAssignment(BoardingTier.GROUP_6, reason);
            }
            if (ticketClass.isMainOrPlusEconomy()) {
                switch (seatPosition) {
                    case WINDOW:
                    case EXIT_ROW:
                        return new BoardingAssignment(
                                BoardingTier.GROUP_3,
                                ticketClass.getDisplayName() + " - " + seatPosition.getLabel()
                        );
                    case MIDDLE:
                        return new BoardingAssignment(
                                BoardingTier.GROUP_4,
                                ticketClass.getDisplayName() + " - " + seatPosition.getLabel()
                        );
                    case AISLE:
                        return new BoardingAssignment(
                                BoardingTier.GROUP_5,
                                ticketClass.getDisplayName() + " - " + seatPosition.getLabel()
                        );
                    case NONE:
                    default:
                        return new BoardingAssignment(
                                BoardingTier.GROUP_6,
                                "No seat/group assigned"
                        );
                }
            }
            return new BoardingAssignment(BoardingTier.GROUP_6, "Default Group 6");
        }

        public String getBookingRef() {
            return bookingRef;
        }

        public String getName() {
            return name;
        }

        public BoardingTier getAssignedTier() {
            return assignedTier;
        }

        public TicketClass getTicketClass() {
            return ticketClass;
        }

        public LocalDateTime getCheckInTime() {
            return checkInTime;
        }

        @Override
        public String toString() {
            return String.format(
                "%-7s | %-18s | %-12s | %-18s | %-15s | Check-in: %s | Rule: %s",
                bookingRef,
                name,
                assignedTier.getLabel(),
                ticketClass.getDisplayName(),
                seatPosition.getLabel(),
                checkInTime.format(TIME_FORMATTER),
                eligibilitySummary
            );
        }
    }

    public static Comparator<Passenger> airlineBoardingComparator() {
        return Comparator
                .comparingInt((Passenger p) -> p.getAssignedTier().getOrder())
                .thenComparingInt(p -> p.getTicketClass().getRank())
                .thenComparing(Passenger::getCheckInTime);
    }

    public static <T> List<T> mergeSort(List<T> items, Comparator<? super T> comparator) {
        if (items == null || items.size() <= 1) {
            return items == null ? new ArrayList<T>() : new ArrayList<T>(items);
        }

        int mid = items.size() / 2;
        List<T> leftSorted = mergeSort(items.subList(0, mid), comparator);
        List<T> rightSorted = mergeSort(items.subList(mid, items.size()), comparator);

        return merge(leftSorted, rightSorted, comparator);
    }

    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<? super T> comparator) {
        List<T> merged = new ArrayList<T>(left.size() + right.size());
        int i = 0;
        int j = 0;

        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                merged.add(left.get(i));
                i++;
            } else {
                merged.add(right.get(j));
                j++;
            }
        }

        while (i < left.size()) {
            merged.add(left.get(i));
            i++;
        }

        while (j < right.size()) {
            merged.add(right.get(j));
            j++;
        }

        return merged;
    }

    public static List<Passenger> organizeBoardingSequence(List<Passenger> passengers) {
        return mergeSort(passengers, airlineBoardingComparator());
    }

    public static Optional<Passenger> findByBookingRef(List<Passenger> manifest, String bookingRef) {
        for (Passenger p : manifest) {
            if (p.getBookingRef().equalsIgnoreCase(bookingRef)) {
                return Optional.of(p);
            }
        }
        return Optional.empty();
    }

    public static boolean removeByBookingRef(List<Passenger> manifest, String bookingRef) {
        return manifest.removeIf(p -> p.getBookingRef().equalsIgnoreCase(bookingRef));
    }

    private static TicketClass promptTicketClass(Scanner scanner) {
        while (true) {
            System.out.println("Select Ticket Class / Cabin:");
            System.out.println("  1. United Polaris");
            System.out.println("  2. United First");
            System.out.println("  3. United Business");
            System.out.println("  4. Economy Plus");
            System.out.println("  5. United Economy");
            System.out.println("  6. Basic Economy*");
            System.out.print("Enter choice (1-6): ");
            String input = scanner.nextLine().trim();
            try {
                TicketClass tc = TicketClass.fromChoice(Integer.parseInt(input));
                if (tc != null) {
                    return tc;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid selection. Please enter 1 to 6.");
        }
    }

    private static SeatPosition promptSeatPosition(Scanner scanner) {
        while (true) {
            System.out.println("Select Seat Type:");
            System.out.println("  1. Window Seat");
            System.out.println("  2. Exit Row Seat");
            System.out.println("  3. Middle Seat");
            System.out.println("  4. Aisle Seat");
            System.out.println("  5. No Seat / Unlisted");
            System.out.print("Enter choice (1-5): ");
            String input = scanner.nextLine().trim();
            try {
                SeatPosition sp = SeatPosition.fromChoice(Integer.parseInt(input));
                if (sp != null) {
                    return sp;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid selection. Please enter 1 to 5.");
        }
    }

    private static PreBoardingReason promptPreBoarding(Scanner scanner) {
        while (true) {
            System.out.println("Pre-boarding Eligibility:");
            System.out.println("  1. Customer with disability");
            System.out.println("  2. Unaccompanied minor");
            System.out.println("  3. Flying with children 2 or younger");
            System.out.println("  4. Active military member");
            System.out.println("  5. Global Services or Premier 1K member");
            System.out.println("  6. None");
            System.out.print("Enter choice (1-6): ");
            String input = scanner.nextLine().trim();
            try {
                PreBoardingReason reason = PreBoardingReason.fromChoice(Integer.parseInt(input));
                if (reason != null) {
                    return reason;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid selection. Please enter 1 to 6.");
        }
    }

    private static Group1Eligibility promptGroup1Eligibility(Scanner scanner) {
        while (true) {
            System.out.println("Group 1 Status / Cabin Eligibility:");
            System.out.println("  1. Premier Platinum or Gold member");
            System.out.println("  2. Star Alliance Gold member");
            System.out.println("  3. None");
            System.out.print("Enter choice (1-3): ");
            String input = scanner.nextLine().trim();
            try {
                Group1Eligibility elig = Group1Eligibility.fromChoice(Integer.parseInt(input));
                if (elig != null) {
                    return elig;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid selection. Please enter 1 to 3.");
        }
    }

    private static Group2Eligibility promptGroup2Eligibility(Scanner scanner) {
        while (true) {
            System.out.println("Group 2 Status / Card Eligibility:");
            System.out.println("  1. Premier Silver member");
            System.out.println("  2. Star Alliance Silver member");
            System.out.println("  3. Premier Access or Priority Boarding");
            System.out.println("  4. Eligible United Co-Branded Card");
            System.out.println("  5. None");
            System.out.print("Enter choice (1-5): ");
            String input = scanner.nextLine().trim();
            try {
                Group2Eligibility elig = Group2Eligibility.fromChoice(Integer.parseInt(input));
                if (elig != null) {
                    return elig;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Invalid selection. Please enter 1 to 5.");
        }
    }

    private static boolean promptYesNo(Scanner scanner, String promptText) {
        while (true) {
            System.out.print(promptText + " (y/n): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter 'y' for Yes or 'n' for No.");
        }
    }

    private static LocalDateTime promptCheckInTime(Scanner scanner) {
        while (true) {
            System.out.print("Check-in Time (YYYY-MM-DD HH:MM, e.g., 2026-12-10 08:30): ");
            String input = scanner.nextLine().trim();
            try {
                return LocalDateTime.parse(input, TIME_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid format. Use YYYY-MM-DD HH:MM (24-hour clock).");
            }
        }
    }

    private static String promptNonEmptyString(Scanner scanner, String label) {
        while (true) {
            System.out.print(label);
            String value = scanner.nextLine().trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    private static String promptUniqueBookingRef(Scanner scanner, List<Passenger> manifest) {
        while (true) {
            String ref = promptNonEmptyString(scanner, "Booking Reference (e.g., UA101): ");
            if (!findByBookingRef(manifest, ref).isPresent()) {
                return ref;
            }
            System.out.printf("Booking reference '%s' already exists. Please enter a unique one.%n", ref);
        }
    }

    private static void addPassenger(Scanner scanner, List<Passenger> manifest, int passengerNumber) {
        System.out.printf("%n--- Add Passenger #%d ---%n", passengerNumber);
        String bookingRef = promptUniqueBookingRef(scanner, manifest);
        String name = promptNonEmptyString(scanner, "Full Name: ");
        PreBoardingReason preBoarding = promptPreBoarding(scanner);
        Group1Eligibility group1 = promptGroup1Eligibility(scanner);
        Group2Eligibility group2 = promptGroup2Eligibility(scanner);
        TicketClass ticketClass = promptTicketClass(scanner);
        SeatPosition seatPosition = promptSeatPosition(scanner);
        boolean hasBoardingGroupListed = promptYesNo(
                scanner, "Does the passenger have a boarding group number listed on their boarding pass?"
        );
        LocalDateTime checkInTime = promptCheckInTime(scanner);

        Passenger p = new Passenger(
                bookingRef, name, ticketClass, seatPosition,
                preBoarding, group1, group2, hasBoardingGroupListed, checkInTime
        );
        manifest.add(p);
        System.out.printf("Passenger added! Assigned to %s (%s).%n",
                p.getAssignedTier().getLabel(), p.eligibilitySummary);
    }

    private static void searchPassenger(Scanner scanner, List<Passenger> manifest) {
        if (manifest.isEmpty()) {
            System.out.println("\nThe manifest is currently empty.");
            return;
        }
        String ref = promptNonEmptyString(scanner, "\nEnter Booking Reference to search: ");
        Optional<Passenger> found = findByBookingRef(manifest, ref);
        if (!found.isPresent()) {
            System.out.printf("No passenger found with booking reference '%s'.%n", ref);
            return;
        }
        Passenger target = found.get();
        List<Passenger> sorted = organizeBoardingSequence(manifest);
        int pos = sorted.indexOf(target) + 1;
        System.out.println("\n=== PASSENGER FOUND ===");
        System.out.printf("Current Boarding Sequence: #%d of %d%n", pos, sorted.size());
        System.out.println(target);
    }

    private static void removePassenger(Scanner scanner, List<Passenger> manifest) {
        if (manifest.isEmpty()) {
            System.out.println("\nThe manifest is currently empty. Nothing to remove.");
            return;
        }
        String ref = promptNonEmptyString(scanner, "\nEnter Booking Reference to remove: ");
        Optional<Passenger> found = findByBookingRef(manifest, ref);
        if (!found.isPresent()) {
            System.out.printf("No passenger found with booking reference '%s'.%n", ref);
            return;
        }
        Passenger target = found.get();
        System.out.println("Found passenger: " + target);
        if (promptYesNo(scanner, "Confirm removal?")) {
            manifest.remove(target);
            System.out.printf("Passenger '%s' (%s) removed.%n", target.getName(), target.getBookingRef());
        } else {
            System.out.println("Removal cancelled.");
        }
    }

    private static void printBoardingSequence(List<Passenger> manifest) {
        if (manifest.isEmpty()) {
            System.out.println("\nNo passengers in the manifest yet. Add a passenger first.");
            return;
        }
        List<Passenger> boardingOrder = organizeBoardingSequence(manifest);
        System.out.println("\n=== ORGANIZED AIRLINE BOARDING SEQUENCE ===");
        for (int i = 0; i < boardingOrder.size(); i++) {
            System.out.printf("Seq #%d -> %s%n", i + 1, boardingOrder.get(i));
        }
    }

    private static void printMenu() {
        System.out.println("\n=== AIRLINE BOARDING MANAGEMENT MENU ===");
        System.out.println("1. Add Passenger");
        System.out.println("2. View Sorted Boarding Sequence");
        System.out.println("3. Search Passenger by Booking Reference");
        System.out.println("4. Remove Passenger by Booking Reference");
        System.out.println("5. View Passenger Count");
        System.out.println("6. Exit");
        System.out.print("Choose an option (1-6): ");
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Passenger> manifest = new ArrayList<Passenger>();
        int nextPassengerNumber = 1;
        boolean running = true;

        try {
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addPassenger(scanner, manifest, nextPassengerNumber++);
                    break;
                case "2":
                    printBoardingSequence(manifest);
                    break;
                case "3":
                    searchPassenger(scanner, manifest);
                    break;
                case "4":
                    removePassenger(scanner, manifest);
                    break;
                case "5":
                    System.out.printf("%nTotal passengers in manifest: %d%n", manifest.size());
                    break;
                case "6":
                    System.out.println("\nExiting Airline Boarding System. Have a safe flight!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose 1 through 6.");
                    break;
            }
        }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended. Exiting Airline Boarding System.");
        }

        scanner.close();
    }
}