import java.util.Random;
import java.util.Scanner;

public class PaymentSimulator {
    private static Random rnd = new Random();

    // Simulate payment interactively. Returns true if payment succeeded.
    public static boolean processPayment(double amount) {
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Payment Simulator ===");
        System.out.println("Amount to pay: ₹" + String.format("%.2f", amount));
        System.out.print("Enter mock card number(eg: Visa/MasterCard/RuPay/Amex)(enter 'fail' to simulate failure): ");
        String card = sc.nextLine().trim();
        if (card.equalsIgnoreCase("fail")) {
            System.out.println("Payment failed (simulated).");
            return false;
        }
        // small random fail chance
        if (rnd.nextInt(100) < 8) { // 8% random failure
            System.out.println("Payment gateway error (simulated). Try again.");
            return false;
        }
        System.out.println("Payment successful. (Transaction ID: TXN" + Math.abs(rnd.nextInt()) + ")");
        return true;
    }
}
