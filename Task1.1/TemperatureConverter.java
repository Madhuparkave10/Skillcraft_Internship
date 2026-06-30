import java.util.Scanner;

/**
 * Temperature Converter - converts between Celsius, Fahrenheit, and Kelvin.
 */
public class TemperatureConverter {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== Temperature Converter ===");
        System.out.println("1. Celsius to Fahrenheit");
        System.out.println("2. Fahrenheit to Celsius");
        System.out.println("3. Celsius to Kelvin");
        System.out.println("4. Kelvin to Celsius");
        System.out.println("5. Fahrenheit to Kelvin");
        System.out.println("6. Kelvin to Fahrenheit");
        System.out.print("Enter your choice (1-6): ");

        int choice = scanner.nextInt();
        System.out.print("Enter temperature value: ");
        double temp = scanner.nextDouble();

        double result = 0;
        String fromUnit = "";
        String toUnit = "";

        switch (choice) {
            case 1:
                result = celsiusToFahrenheit(temp);
                fromUnit = "Celsius";
                toUnit = "Fahrenheit";
                break;
            case 2:
                result = fahrenheitToCelsius(temp);
                fromUnit = "Fahrenheit";
                toUnit = "Celsius";
                break;
            case 3:
                result = celsiusToKelvin(temp);
                fromUnit = "Celsius";
                toUnit = "Kelvin";
                break;
            case 4:
                result = kelvinToCelsius(temp);
                fromUnit = "Kelvin";
                toUnit = "Celsius";
                break;
            case 5:
                result = fahrenheitToKelvin(temp);
                fromUnit = "Fahrenheit";
                toUnit = "Kelvin";
                break;
            case 6:
                result = kelvinToFahrenheit(temp);
                fromUnit = "Kelvin";
                toUnit = "Fahrenheit";
                break;
            default:
                System.out.println("Invalid choice!");
                scanner.close();
                return;
        }

        System.out.printf("%.2f %s = %.2f %s%n", temp, fromUnit, result, toUnit);
        scanner.close();
    }

    public static double celsiusToFahrenheit(double celsius) {
        return (celsius * 9.0 / 5.0) + 32;
    }

    public static double fahrenheitToCelsius(double fahrenheit) {
        return (fahrenheit - 32) * 5.0 / 9.0;
    }

    public static double celsiusToKelvin(double celsius) {
        return celsius + 273.15;
    }

    public static double kelvinToCelsius(double kelvin) {
        return kelvin - 273.15;
    }

    public static double fahrenheitToKelvin(double fahrenheit) {
        return celsiusToKelvin(fahrenheitToCelsius(fahrenheit));
    }

    public static double kelvinToFahrenheit(double kelvin) {
        return celsiusToFahrenheit(kelvinToCelsius(kelvin));
    }
}
