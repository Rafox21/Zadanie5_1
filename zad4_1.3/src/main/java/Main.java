import java.io.IOException;
import java.util.Scanner;

class Main {
  public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    Service s = new Service();

    while (true) {
      System.out.println("\nWybierz opcje:");
      System.out.println("1 - Dodaj nowego studenta");
      System.out.println("2 - Wypisz wszystkich studentow");
      System.out.println("3 - Wyszukaj studenta po numerze albumu");
      System.out.println("4 - Usun studenta po numerze albumu");
      System.out.println("5 - Zaktualizuj dane studenta");
      System.out.println("0 - Wyjscie");
      System.out.print("Wybor: ");

      String choice = scanner.nextLine().trim();

      if (choice.equals("0")) {
        break;
      }

      try {
        switch (choice) {
          case "1":
            String album = readUniqueAlbumNumber(scanner, s);
            String name = readNonEmptyField(scanner, "Podaj imie: ", "Imie");
            String surname = readNonEmptyField(scanner, "Podaj nazwisko: ", "Nazwisko");
            int age = readValidAge(scanner, "Podaj wiek (16-100): ");
            String birthDate = readValidBirthDate(scanner, s, "Podaj date urodzenia (YYYY-MM-DD): ");

            s.addStudent(new Student(album, name, surname, age, birthDate));
            System.out.println("Dodano studenta do bazy.");
            break;

          case "2":
            var students = s.getStudents();
            if (students.isEmpty()) {
              System.out.println("Baza danych jest pusta.");
            } else {
              System.out.println("\nLista studentow:");
              for (Student current : students) {
                System.out.println(current.ToString());
              }
            }
            break;

          case "3":
            System.out.print("Podaj numer albumu szukanego studenta: ");
            String searchAlbum = scanner.nextLine().trim();
            Student found = s.findStudentByAlbumNumber(searchAlbum);

            if (found != null) {
              System.out.println("Znaleziono: " + found.ToString());
            } else {
              System.out.println("Nie znaleziono studenta o numerze albumu: " + searchAlbum);
            }
            break;

          case "4":
            System.out.print("Podaj numer albumu studenta do usuniecia: ");
            String delAlbum = scanner.nextLine().trim();

            if (s.removeStudentByAlbumNumber(delAlbum)) {
              System.out.println("Usunieto studenta z bazy.");
            } else {
              System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
            }
            break;

          case "5":
            System.out.print("Podaj numer albumu studenta do aktualizacji: ");
            String updAlbum = scanner.nextLine().trim();

            Student toUpdate = s.findStudentByAlbumNumber(updAlbum);
            if (toUpdate == null) {
              System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
              break;
            }

            System.out.println("Obecne dane: " + toUpdate.ToString());

            String newName = readNonEmptyField(scanner, "Podaj nowe imie: ", "Imie");
            String newSurname = readNonEmptyField(scanner, "Podaj nowe nazwisko: ", "Nazwisko");
            int newAge = readValidAge(scanner, "Podaj nowy wiek (16-100): ");
            String newBirthDate = readValidBirthDate(scanner, s, "Podaj nowa date urodzenia (YYYY-MM-DD): ");

            if (s.updateStudent(updAlbum, newName, newSurname, newAge, newBirthDate)) {
              System.out.println("Zaktualizowano dane studenta.");
            }
            break;

          default:
            System.out.println("Nieznana opcja.");
        }
      } catch (IOException e) {
        System.out.println("Blad obslugi pliku db.txt: " + e.getMessage());
      } catch (IllegalArgumentException e) {
        System.out.println("Blad: " + e.getMessage());
      }
    }

    scanner.close();
  }

  private static String readNonEmptyField(Scanner scanner, String prompt, String fieldName) {
    while (true) {
      System.out.print(prompt);
      String value = scanner.nextLine().trim();
      if (value.isEmpty()) {
        System.out.println("Blad: " + fieldName + " nie moze byc puste. Sprobuj ponownie.");
      } else if (value.contains(" ")) {
        System.out.println("Blad: " + fieldName + " nie moze zawierac spacji. Sprobuj ponownie.");
      } else {
        return value;
      }
    }
  }

  private static String readUniqueAlbumNumber(Scanner scanner, Service service) throws IOException {
    while (true) {
      String album = readNonEmptyField(scanner, "Podaj numer albumu: ", "Numer albumu");
      if (service.findStudentByAlbumNumber(album) != null) {
        System.out.println("Blad: Student o tym numerze albumu juz istnieje. Sprobuj ponownie.");
      } else {
        return album;
      }
    }
  }

  private static int readValidAge(Scanner scanner, String prompt) {
    while (true) {
      System.out.print(prompt);
      String input = scanner.nextLine().trim();
      try {
        int age = Integer.parseInt(input);
        if (age < 16 || age > 100) {
          System.out.println("Blad: Wiek musi byc liczba z przedzialu od 16 do 100.");
        } else {
          return age;
        }
      } catch (NumberFormatException e) {
        System.out.println("Blad: Wiek musi byc liczba calkowita.");
      }
    }
  }

  private static String readValidBirthDate(Scanner scanner, Service service, String prompt) {
    while (true) {
      System.out.print(prompt);
      String date = scanner.nextLine().trim();
      if (!service.isValidBirthDate(date)) {
        System.out.println("Blad: Podaj poprawna date w formacie YYYY-MM-DD (np. 2004-05-12).");
      } else {
        return date;
      }
    }
  }
}