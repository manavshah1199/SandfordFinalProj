import java.util.*;
import java.io.*;

public class Main {

    // ══════════════════════════════════════════════════════
    //  WARRANT CLASS
    // ══════════════════════════════════════════════════════

    static class Warrant {
        String  licensePlate;
        String  driverGender;
        int     age;
        int     crimeCode;
        String  crimeDescription;
        int     premiseCode;
        String  premiseDescription;
        boolean dangerous;
        String  weaponDescription;

        Warrant(String plate, String gender, int age,
                int crimeCode, String crimeDesc,
                int premiseCode, String premiseDesc,
                boolean dangerous, String weaponDesc) {
            this.licensePlate       = plate.toUpperCase();
            this.driverGender       = gender.toUpperCase();
            this.age                = age;
            this.crimeCode          = crimeCode;
            this.crimeDescription   = crimeDesc;
            this.premiseCode        = premiseCode;
            this.premiseDescription = premiseDesc;
            this.dangerous          = dangerous;
            this.weaponDescription  = weaponDesc;
        }
    }

    // ══════════════════════════════════════════════════════
    //  LOAD WARRANTS FROM CSV
    // ══════════════════════════════════════════════════════

    static List<Warrant> loadWarrants(String filename) {
        List<Warrant> list = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean firstLine = true;

            while ((line = br.readLine()) != null) {
                // Skip header row
                if (firstLine) {
                    firstLine = false;
                    continue;
                }

                // Split on comma — but respect commas inside fields
                String[] cols = line.split(",", 9);

                if (cols.length < 9) continue; // skip malformed rows

                String  plate      = cols[0].trim();
                String  gender     = cols[1].trim();
                int     age        = Integer.parseInt(cols[2].trim());
                int     crimeCode  = Integer.parseInt(cols[3].trim());
                String  crimeDesc  = cols[4].trim();
                int     premCode   = Integer.parseInt(cols[5].trim());
                String  premDesc   = cols[6].trim();
                boolean dangerous  = cols[7].trim().equalsIgnoreCase("true");
                String  weapon     = cols[8].trim();

                list.add(new Warrant(plate, gender, age,
                                     crimeCode, crimeDesc,
                                     premCode, premDesc,
                                     dangerous, weapon));
            }

            System.out.println("Loaded " + list.size() + " warrants from " + filename);

        } catch (FileNotFoundException e) {
            System.out.println("ERROR: Could not find " + filename);
            System.out.println("Make sure CrimeData.csv is in the same folder as Main.java");
            System.exit(1);
        } catch (IOException e) {
            System.out.println("ERROR reading file: " + e.getMessage());
            System.exit(1);
        }

        return list;
    }

    // ══════════════════════════════════════════════════════
    //  VALIDATION
    // ══════════════════════════════════════════════════════

    static boolean isValidPlate(String plate) {
        return plate.matches("[A-Z]\\d{2}-[A-Z]{3}");
    }

    static boolean isValidPremiseCode(String input) {
        return input.matches("\\d{3}");
    }

    // ══════════════════════════════════════════════════════
    //  PART 1 — SEARCH BY LICENSE PLATE
    // ══════════════════════════════════════════════════════

    static void printWarrantDetails(Warrant w) {
        System.out.println("License plate: " + w.licensePlate);
        System.out.println("DRIVER: " + (w.driverGender.equals("M") ? "MALE" : "FEMALE")
                           + " | AGE: " + (w.age == 0 ? "UNKNOWN" : w.age));
        System.out.println("WITH FOLLOWING WARRANT:");
        System.out.println("CODE: " + w.crimeCode + " (" + w.crimeDescription + ")");
        System.out.println("LOCATION: " + w.premiseCode + " - " + w.premiseDescription);
        if (w.dangerous) {
            System.out.println("DANGEROUS | WEAPON: " + w.weaponDescription);
        }
    }

    static void searchByPlate(String input, List<Warrant> warrants) {
        String plate = input.toUpperCase().replaceAll("\\s+", "");

        if (!isValidPlate(plate)) {
            System.out.println("INVALID PLATE FORMAT. Expected: X00-XXX  (e.g. G52-RKD)");
            return;
        }

        for (Warrant w : warrants) {
            if (w.licensePlate.equals(plate)) {
                printWarrantDetails(w);
                return;
            }
        }

        System.out.println("License plate: " + plate);
        System.out.println("NO WARRANT");
    }

    // ══════════════════════════════════════════════════════
    //  PART 2 — SEARCH BY PREMISE CODE
    // ══════════════════════════════════════════════════════

    static void searchByPremise(Scanner scanner, String input, List<Warrant> warrants) {
        input = input.trim();

        if (!isValidPremiseCode(input)) {
            System.out.println("INVALID PREMISE CODE. Must be exactly 3 digits (e.g. 101).");
            return;
        }

        int code = Integer.parseInt(input);

        List<Warrant> local = new ArrayList<>();
        for (Warrant w : warrants) {
            if (w.premiseCode == code) {
                local.add(w);
            }
        }

        System.out.println("Premise Code: " + input);

        if (local.isEmpty()) {
            System.out.println("NO LOCAL WARRANTS");
            return;
        }

        System.out.println("Location: " + local.get(0).premiseDescription);
        System.out.println(local.size() + " Local Warrant" + (local.size() == 1 ? "" : "s") + ":");
        for (int i = 0; i < local.size(); i++) {
            System.out.println("Warrant " + (i + 1) + " - " + local.get(i).licensePlate);
        }

        System.out.print("\nPlease enter license plate of warrant for details: ");
        String plateInput = scanner.nextLine().trim();
        System.out.println();

        searchByPlate(plateInput, warrants);
    }

    // ══════════════════════════════════════════════════════
    //  MAIN — MENU LOOP
    // ══════════════════════════════════════════════════════

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Load warrants from CSV at startup
        List<Warrant> warrants = loadWarrants("CrimeData.csv");

        System.out.println("==========================================");
        System.out.println("   WARRANT SEARCH SYSTEM v2.0");
        System.out.println("   Officers: YOU & Officer Lego");
        System.out.println("==========================================");

        boolean running = true;

        while (running) {
            System.out.println("\n--- MAIN MENU ---");
            System.out.println("1. Search by License Plate");
            System.out.println("2. Search by Premise Code");
            System.out.println("3. Exit");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1":
                    System.out.print("Enter license plate (e.g. G52-RKD): ");
                    String plate = scanner.nextLine().trim();
                    System.out.println();
                    searchByPlate(plate, warrants);
                    break;

                case "2":
                    System.out.print("Enter premise code (e.g. 101): ");
                    String prem = scanner.nextLine().trim();
                    System.out.println();
                    searchByPremise(scanner, prem, warrants);
                    break;

                case "3":
                    System.out.println("Stay safe out there, Officer.");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid option. Please enter 1, 2, or 3.");
            }
        }

        scanner.close();
    }
}
