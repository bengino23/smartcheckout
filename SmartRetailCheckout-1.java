import java.util.Scanner;

public class SmartRetailCheckout1 {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        // ====== INPUTS ======
        System.out.print("Enter quantity (integer): ");
        if (!input.hasNextInt()) {
            System.out.println("ERROR: Quantity must be an integer.");
            input.close();
            return;
        }
        int qty = input.nextInt();

        System.out.print("Enter price per unit (double): ");
        if (!input.hasNextDouble()) {
            System.out.println("ERROR: Price per unit must be a number.");
            input.close();
            return;
        }
        double pricePerUnit = input.nextDouble();

        System.out.print("Member? (true/false): ");
        if (!input.hasNextBoolean()) {
            System.out.println("ERROR: Member must be true or false.");
            input.close();
            return;
        }
        boolean isMember = input.nextBoolean();

        System.out.print("Clearance item? (true/false): ");
        if (!input.hasNextBoolean()) {
            System.out.println("ERROR: Clearance must be true or false.");
            input.close();
            return;
        }
        boolean isClearance = input.nextBoolean();

        input.nextLine(); // consume leftover newline

        System.out.print("Coupon code (press Enter for none): ");
        String couponCode = input.nextLine().trim();

        System.out.print("Category (G/E/C/H): ");
        String catStr = input.nextLine().trim().toUpperCase();
        char category = catStr.isEmpty() ? ' ' : catStr.charAt(0);

        // ====== VALIDATION ======
        if (qty <= 0) {
            System.out.println("ERROR: Quantity must be > 0.");
            input.close();
            return;
        }
        if (pricePerUnit <= 0) {
            System.out.println("ERROR: Price per unit must be > 0.");
            input.close();
            return;
        }

        // ====== SUBTOTAL ======
        double subtotal = qty * pricePerUnit;

        // ====== DISCOUNT (tiered, nested) ======
        double baseDiscountRate;
        if (qty >= 20) {
            baseDiscountRate = 0.12;
        } else if (qty >= 10) {
            baseDiscountRate = 0.07;
        } else if (qty >= 5) {
            baseDiscountRate = 0.03;
        } else {
            baseDiscountRate = 0.00;
        }

        // Member bonus: member AND subtotal >= 200 add 5%
        double memberBonusRate = (isMember && subtotal >= 200) ? 0.05 : 0.00;

        double discountRate = baseDiscountRate + memberBonusRate;

        // Apply percent discounts first
        double discountAmount = subtotal * discountRate;
        double afterDiscounts = subtotal - discountAmount;

        // Coupon: SAVE10 AND NOT clearance => subtract $10 after discounts
        boolean couponApplied = false;
        if (couponCode.equalsIgnoreCase("SAVE10") && !isClearance) {
            afterDiscounts -= 10.0;
            couponApplied = true;
        }

        // Final cannot drop below $0
        if (afterDiscounts < 0) {
            afterDiscounts = 0;
        }

        // ====== TAX RATE (switch) ======
        double taxRate;
        switch (category) {
            case 'G':
                taxRate = 0.00;
                break;
            case 'E':
                taxRate = 0.08;
                break;
            case 'C':
                taxRate = 0.06;
                break;
            case 'H':
                taxRate = 0.05;
                break;
            default:
                taxRate = 0.07;
        }

        double tax = afterDiscounts * taxRate;
        double total = afterDiscounts + tax;

        // ====== RISK FLAG ======
        // HIGH_RISK if:
        // (subtotal > 1000 AND NOT member) OR (quantity > 50) OR (pricePerUnit > 500 AND category == 'E')
        boolean highRisk =
                (subtotal > 1000 && !isMember)
                        || (qty > 50)
                        || (pricePerUnit > 500 && category == 'E');

        // ====== OUTPUT ======
        System.out.println("\n===== SMART RETAIL CHECKOUT =====");
        System.out.println("Quantity: " + qty);
        System.out.printf("Price/Unit: $%.2f%n", pricePerUnit);
        System.out.printf("Subtotal: $%.2f%n", subtotal);

        System.out.printf("Base Discount Rate: %.0f%%%n", baseDiscountRate * 100);
        System.out.printf("Member Bonus Rate: %.0f%%%n", memberBonusRate * 100);
        System.out.printf("Total Discount Rate: %.0f%%%n", discountRate * 100);
        System.out.printf("Discount Amount: -$%.2f%n", discountAmount);

        if (couponApplied) {
            System.out.println("Coupon Applied (SAVE10): -$10.00");
        } else {
            System.out.println("Coupon Applied: none");
        }

        System.out.printf("After Discounts: $%.2f%n", afterDiscounts);
        System.out.printf("Tax Rate: %.0f%%%n", taxRate * 100);
        System.out.printf("Tax: $%.2f%n", tax);
        System.out.printf("TOTAL: $%.2f%n", total);

        System.out.println("Risk Flag: " + (highRisk ? "HIGH_RISK" : "NORMAL"));

        input.close();
    }
}
