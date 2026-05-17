package com.example;

import java.util.ArrayList;
import java.util.Scanner;

public class App {

    private static final String SERVER_URL = "http://10.151.168.5:3106";

    private static ArrayList<Book>     books     = new ArrayList<>();
    private static ArrayList<Magazine> magazines = new ArrayList<>();

    private static final Scanner      scanner = new Scanner(System.in);
    private static final ServerClient client  = new ServerClient(SERVER_URL);

    public static void main(String[] args) {
        System.out.println("=== LibSys - Bibliotekshanteringssystem ===");

        boolean running = true;

        while (running) {
            printMenu();
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1": handleFetchBooks();     break;
                case "2": handleFetchMagazines(); break;
                case "3": handlePrintItems();     break;
                case "4": handleAddBook();        break;
                case "5": handleAddMagazine();    break;
                case "6":
                    running = false;
                    System.out.println("Avslutar LibSys. Hej då!");
                    break;
                default:
                    System.out.println("Ogiltigt val. Ange en siffra mellan 1 och 6.");
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n--- MENY ---");
        System.out.println("1. Hämta böcker från servern");
        System.out.println("2. Hämta tidningar från servern");
        System.out.println("3. Skriv ut hämtade böcker och tidningar");
        System.out.println("4. Lägg till bok");
        System.out.println("5. Lägg till tidning");
        System.out.println("6. Avsluta");
        System.out.print("Ditt val: ");
    }

    private static void handleFetchBooks() {
        System.out.println("\nHämtar böcker från servern...");
        ArrayList<Book> fetched = client.fetchBooks();
        if (fetched.isEmpty()) {
            System.out.println("Inga böcker hittades eller serverfel.");
        } else {
            books.addAll(fetched);
            System.out.println(fetched.size() + " böcker hämtades och sparades lokalt.");
        }
    }

    private static void handleFetchMagazines() {
        System.out.println("\nHämtar tidningar från servern...");
        ArrayList<Magazine> fetched = client.fetchMagazines();
        if (fetched.isEmpty()) {
            System.out.println("Inga tidningar hittades eller serverfel.");
        } else {
            magazines.addAll(fetched);
            System.out.println(fetched.size() + " tidningar hämtades och sparades lokalt.");
        }
    }

    private static void handlePrintItems() {
        System.out.println("\n=== BÖCKER ===");
        if (books.isEmpty()) {
            System.out.println("(inga böcker inlagda)");
        } else {
            for (Book b : books) b.display();
        }

        System.out.println("\n=== TIDNINGAR ===");
        if (magazines.isEmpty()) {
            System.out.println("(inga tidningar inlagda)");
        } else {
            for (Magazine m : magazines) m.display();
        }
    }

    private static void handleAddBook() {
        System.out.println("\n--- Lägg till ny bok ---");
        String id = "local-" + (books.size() + 1);

        System.out.print("Titel: ");
        String title = scanner.nextLine().trim();

        System.out.print("Författare: ");
        String author = scanner.nextLine().trim();

        System.out.print("Genre: ");
        String genre = scanner.nextLine().trim();

        System.out.print("Antal sidor: ");
        int pages = readInt();

        Book newBook = new Book(id, title, author, genre, pages, true);
        books.add(newBook);
        System.out.println("Bok tillagd: ");
        newBook.display();
    }

    private static void handleAddMagazine() {
        System.out.println("\n--- Lägg till ny tidning ---");
        String id = "local-" + (magazines.size() + 1);

        System.out.print("Titel: ");
        String title = scanner.nextLine().trim();

        System.out.print("Nummer: ");
        int issueNumber = readInt();

        System.out.print("Kategori: ");
        String category = scanner.nextLine().trim();

        System.out.print("Utgivningsår: ");
        int publishedYear = readInt();

        Magazine newMag = new Magazine(id, title, issueNumber, category, publishedYear, true);
        magazines.add(newMag);
        System.out.println("Tidning tillagd: ");
        newMag.display();
    }

    private static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Ange ett giltigt heltal: ");
            }
        }
    }
}
