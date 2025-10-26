import java.util.Scanner;

/**
 * FloridaDental
 * ----------------------------
 * This program records and manages tooth data for members of a Florida family.
 * Each person can have up to 8 upper and 8 lower teeth. Teeth are categorized as:
 * 'I' (Incisor), 'B' (Bicuspid), and 'M' (Missing).
 *
 * The program collects data from the user, validates input, and provides a menu
 * to (P)rint all records, (E)xtract a tooth, calculate (R)oot canal indices, or e(X)it.
 *
 * Designed to handle input errors gracefully and follow the structure required by the assignment.
 */
public class FloridaDental {

    public static final Scanner keyboard = new Scanner(System.in);

    // We'll keep these as global variables so the menu can access the family data later.
    private static String[] familyMembersNameGlobal;
    private static char[][][] teethGlobal;

    // Fixed column number for all prompts — ensures every ':' lines up perfectly
    private static final int COLON_POS = 52;

    /**
     * This helper method prints a prompt with its colon perfectly aligned.
     * It keeps all output clean and consistent on screen.
     */
    private static void prompt(String label) {
        int spaces = Math.max(1, COLON_POS - label.length());
        System.out.println(label + " ".repeat(spaces) + ":");
    }

    /**
     * Main method — handles program startup, initial input, and launches the main menu.
     */
    public static void main(String[] args) {
        int numPeople;
        String[] familyMembersName;
        char[][][] teeth;

        System.out.println("Welcome to the Floridian Tooth Records");
        System.out.println("---------------------------------------");

        // Step 1: Ask how many people are in the family
        numPeople = getFamilyNumber();

        // Step 2: Initialize arrays for names and teeth data
        familyMembersName = new String[numPeople];
        teeth = new char[numPeople][2][8];

        // Step 3: Collect all family names and their tooth records
        fillNamesAndTeeth(familyMembersName, teeth);

        // Store these globally so menu operations can use them later
        familyMembersNameGlobal = familyMembersName;
        teethGlobal = teeth;

        // Step 4: Launch the interactive menu
        menuMethod();

        System.out.println();
        System.out.println("Exiting the Floridian Tooth Records :-)");
    }

    /**
     * Prompts the user for the number of family members.
     * Only allows values from 1 to 6, re-asking if invalid.
     */
    public static int getFamilyNumber() {
        int numberFamilyMembers;

        prompt("Please enter number of people in the family");
        while (!keyboard.hasNextInt()) {
            prompt("Invalid number of people, try again");
            keyboard.next();
        }
        numberFamilyMembers = keyboard.nextInt();

        while (numberFamilyMembers > 6 || numberFamilyMembers <= 0) {
            prompt("Invalid number of people, try again");
            while (!keyboard.hasNextInt()) {
                prompt("Invalid number of people, try again");
                keyboard.next();
            }
            numberFamilyMembers = keyboard.nextInt();
        }
        return numberFamilyMembers;
    }

    /**
     * This method collects each family member’s name and their upper/lower tooth data.
     * It validates each string to ensure the right types of teeth and a valid length.
     */
    public static void fillNamesAndTeeth(String[] familyNames, char[][][] teeth) {
        for (int i = 0; i < familyNames.length; i++) {
            prompt("Please enter the name for family member " + (i + 1));
            familyNames[i] = keyboard.next();

            // Collect upper teeth
            prompt("Please enter the uppers for " + familyNames[i]);
            String uppers = keyboard.next();
            while (!isTeethValidTypes(uppers) || !isTeethValidLength(uppers)) {
                if (!isTeethValidTypes(uppers)) prompt("Invalid teeth types, try again");
                else prompt("Too many teeth, try again");
                uppers = keyboard.next();
            }
            uppers = uppers.toUpperCase();
            for (int j = 0; j < uppers.length(); j++) teeth[i][0][j] = uppers.charAt(j);

            // Collect lower teeth
            prompt("Please enter the lowers for " + familyNames[i]);
            String lowers = keyboard.next();
            while (!isTeethValidTypes(lowers) || !isTeethValidLength(lowers)) {
                if (!isTeethValidTypes(lowers)) prompt("Invalid teeth types, try again");
                else prompt("Too many teeth, try again");
                lowers = keyboard.next();
            }
            lowers = lowers.toUpperCase();
            for (int j = 0; j < lowers.length(); j++) teeth[i][1][j] = lowers.charAt(j);
        }
    }

    /**
     * Checks if a string only contains valid tooth letters: I, B, or M (case-insensitive).
     */
    public static boolean isTeethValidTypes(String tooth) {
        for (int i = 0; i < tooth.length(); i++) {
            char c = Character.toUpperCase(tooth.charAt(i));
            if (c != 'I' && c != 'B' && c != 'M') return false;
        }
        return true;
    }

    /**
     * Checks that the number of teeth entered is between 1 and 8.
     */
    public static boolean isTeethValidLength(String tooth) {
        return tooth.length() >= 1 && tooth.length() <= 8;
    }

    /**
     * Displays the main menu and calls the appropriate handler for each option.
     */
    public static void menuMethod() {
        while (true) {
            prompt("(P)rint, (E)xtract, (R)oot, e(X)it");
            String choice = keyboard.next().toUpperCase();

            // Validate menu choice
            while (!(choice.equals("P") || choice.equals("E") || choice.equals("R") || choice.equals("X"))) {
                prompt("Invalid menu option, try again");
                choice = keyboard.next().toUpperCase();
            }

            // Menu routing
            if (choice.equals("P")) handlePrint();
            else if (choice.equals("E")) handleExtract();
            else if (choice.equals("R")) handleRoot();
            else break;
        }
    }

    /**
     * Prints out all family members’ tooth records in a clear, labeled format.
     */
    private static void handlePrint() {
        System.out.println();
        for (int p = 0; p < familyMembersNameGlobal.length; p++) {
            System.out.println(familyMembersNameGlobal[p]);
            System.out.print("  Uppers: ");
            printRow(teethGlobal[p][0]);
            System.out.print("  Lowers: ");
            printRow(teethGlobal[p][1]);
        }
    }

    /**
     * Helper function to print a row of teeth with their numbered positions.
     */
    private static void printRow(char[] row) {
        int len = effectiveLength(row);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) {
            if (sb.length() > 0) sb.append("  ");
            sb.append((i + 1)).append(":").append(row[i]);
        }
        System.out.println(" " + sb);
    }

    /**
     * Finds how many valid teeth exist in a row (ignores unused array slots).
     */
    private static int effectiveLength(char[] row) {
        int len = 0;
        for (char c : row) {
            if (c == '\0') break;
            len++;
        }
        return len;
    }

    /**
     * Handles the "extract" operation — removes a tooth from a given person and layer.
     * It also checks for invalid inputs and makes sure you can’t extract an already missing tooth.
     */
    private static void handleExtract() {
        int p = findPersonIndex();
        int layer = readLayer();
        int toothIdx = readToothNumber(teethGlobal[p][layer]);
        while (teethGlobal[p][layer][toothIdx] == 'M') {
            prompt("Missing tooth, try again");
            toothIdx = readToothNumber(teethGlobal[p][layer]);
        }
        teethGlobal[p][layer][toothIdx] = 'M';
    }

    /**
     * Finds which family member the user wants to modify, validating their name.
     */
    private static int findPersonIndex() {
        while (true) {
            prompt("Which family member");
            String who = keyboard.next();
            for (int i = 0; i < familyMembersNameGlobal.length; i++) {
                if (familyMembersNameGlobal[i].equalsIgnoreCase(who)) return i;
            }
            prompt("Invalid family member, try again");
        }
    }

    /**
     * Asks whether the user wants to work on the upper or lower layer of teeth.
     */
    private static int readLayer() {
        while (true) {
            prompt("Which tooth layer (U)pper or (L)ower");
            String s = keyboard.next().toUpperCase();
            if (s.equals("U")) return 0;
            if (s.equals("L")) return 1;
            prompt("Invalid layer, try again");
        }
    }

    /**
     * Reads the specific tooth number to work on, validating that it’s in range.
     */
    private static int readToothNumber(char[] row) {
        int max = effectiveLength(row);
        while (true) {
            prompt("Which tooth number");
            while (!keyboard.hasNextInt()) keyboard.next();
            int n = keyboard.nextInt();
            if (n >= 1 && n <= max) return n - 1;
            prompt("Invalid tooth number, try again");
        }
    }

    /**
     * Calculates and displays the family’s "root canal indices" using the
     * quadratic formula: Ix² + Bx - M = 0.
     */
    private static void handleRoot() {
        int[] totals = countTotals(teethGlobal);
        int I = totals[0], B = totals[1], M = totals[2];

        // Special case if I or B are zero
        if (I == 0) {
            if (B == 0) System.out.println("No finite root canals (I = 0 and B = 0).");
            else System.out.printf("One root canal at     %.2f%n", (double) M / B);
            return;
        }

        double a = I, b = B, c = -M;
        double disc = b * b - 4 * a * c;

        if (disc < 0) {
            System.out.println("No real root canals.");
            return;
        }

        double sqrt = Math.sqrt(disc);
        double r1 = (-b + sqrt) / (2 * a);
        double r2 = (-b - sqrt) / (2 * a);

        System.out.printf("One root canal at     %.2f%n", r1);
        System.out.printf("Another root canal at %.2f%n", r2);
    }

    /**
     * Counts the total number of I, B, and M teeth in the entire family.
     */
    private static int[] countTotals(char[][][] teeth) {
        int I = 0, B = 0, M = 0;
        for (char[][] person : teeth)
            for (char[] row : person)
                for (char c : row) {
                    if (c == '\0') break;
                    if (c == 'I') I++;
                    else if (c == 'B') B++;
                    else if (c == 'M') M++;
                }
        return new int[]{I, B, M};
    }
}
