import javax.swing.SwingUtilities;
import model.ConsoleNotificationDispatcher;
import model.NotificationDispatcher;
import model.Role;
import model.Staff;
import service.BillingCalculator;
import service.GymService;
import service.SeedDataLoader;
import ui.MainWindow;

/**
 * Purpose: Application entry point wiring SOLID dependencies via constructor injection and launching Swing GUI.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Role frontDeskRole = new Role(1, "Front Desk", new String[] { "REGISTER", "CHECKIN", "BILLING" });
                Staff deskStaff = new Staff("S01", "Zainab Ali", "03001112222", "zainab@gym.com", frontDeskRole, "Morning");

                NotificationDispatcher dispatcher = new ConsoleNotificationDispatcher();
                BillingCalculator calculator = new BillingCalculator();

                GymService service = new GymService(1, 10, frontDeskRole, dispatcher, calculator);
                SeedDataLoader.load(service);

                MainWindow window = new MainWindow(service, deskStaff);
                window.setVisible(true);
            }
        });
    }
}