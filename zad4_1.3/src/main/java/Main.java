import java.io.IOException;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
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
      System.out.println("6 - Wyswietl posortowana liste studentow");
      System.out.println("7 - Filtruj studentow");
      System.out.println("8 - Generuj raport");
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

          case "6":
            System.out.println("\nWybierz kryterium sortowania:");
            System.out.println("1 - Alfabetycznie wedlug imienia i nazwiska");
            System.out.println("2 - Wedlug wieku (rosnaco)");
            System.out.println("3 - Wedlug wieku (malejaco)");
            System.out.println("4 - Wedlug numeru albumu");
            System.out.print("Wybor: ");

            String sortChoice = scanner.nextLine().trim();
            Comparator<Student> comparator = null;

            switch (sortChoice) {
              case "1":
                Collator plCollator = Collator.getInstance(Locale.forLanguageTag("pl-PL"));
                plCollator.setStrength(Collator.SECONDARY);
                comparator = Comparator.comparing(Student::GetName, plCollator)
                    .thenComparing(Student::GetSurname, plCollator);
                break;
              case "2":
                comparator = Comparator.comparingInt(Student::GetAge);
                break;
              case "3":
                comparator = Comparator.comparingInt(Student::GetAge).reversed();
                break;
              case "4":
                comparator = (s1, s2) -> {
                  boolean n1 = s1.GetAlbumNumber().matches("\\d{1,18}");
                  boolean n2 = s2.GetAlbumNumber().matches("\\d{1,18}");
                  if (n1 && n2) {
                    return Long.compare(
                        Long.parseLong(s1.GetAlbumNumber()),
                        Long.parseLong(s2.GetAlbumNumber())
                    );
                  }
                  if (n1) return -1;
                  if (n2) return 1;
                  return s1.GetAlbumNumber().compareToIgnoreCase(s2.GetAlbumNumber());
                };
                break;
              default:
                System.out.println("Nieznane kryterium sortowania.");
            }

            if (comparator != null) {
              ArrayList<Student> sorted = s.getSortedStudents(comparator);
              if (sorted.isEmpty()) {
                System.out.println("Baza danych jest pusta.");
              } else {
                System.out.println("\nPosortowana lista studentow:");
                for (Student current : sorted) {
                  System.out.println(current.ToString());
                }
              }
            }
            break;

          case "7":
            int minAge;
            int maxAge;
            while (true) {
              minAge = readInt(scanner, "Podaj minimalny wiek: ");
              maxAge = readInt(scanner, "Podaj maksymalny wiek: ");
              if (minAge > maxAge) {
                System.out.println("Blad: Minimalny wiek nie moze byc wiekszy od maksymalnego. Sprobuj ponownie.");
              } else {
                break;
              }
            }

            ArrayList<Student> filtered = s.filterStudentsByAgeRange(minAge, maxAge);
            if (filtered.isEmpty()) {
              System.out.println("Brak studentow w przedziale wieku od " + minAge + " do " + maxAge + " lat.");
            } else {
              System.out.println("\nStudenci w wieku od " + minAge + " do " + maxAge + " lat:");
              for (Student current : filtered) {
                System.out.println(current.ToString());
              }
            }
            break;

          case "8":
            String report = s.generateReport();
            System.out.println("\n" + report);
            System.out.println("Raport zostal zapisany do pliku report.txt.");
            break;

          default:
            System.out.println("Nieznana opcja.");
        }
      } catch (IOException e) {
        System.out.println("Blad obslugi pliku: " + e.getMessage());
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

  private static int readInt(Scanner scanner, String prompt) {
    while (true) {
      System.out.print(prompt);
      String input = scanner.nextLine().trim();
      try {
        return Integer.parseInt(input);
      } catch (NumberFormatException e) {
        System.out.println("Blad: Podaj poprawna liczbe calkowita.");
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