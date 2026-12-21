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
            System.out.print("Podaj numer albumu: ");
            String album = scanner.nextLine().trim();

            System.out.print("Podaj imie: ");
            String name = scanner.nextLine().trim();

            System.out.print("Podaj nazwisko: ");
            String surname = scanner.nextLine().trim();

            System.out.print("Podaj wiek: ");
            int age = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Podaj date urodzenia (YYYY-MM-DD): ");
            String birthDate = scanner.nextLine().trim();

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

            System.out.print("Podaj nowe imie: ");
            String newName = scanner.nextLine().trim();

            System.out.print("Podaj nowe nazwisko: ");
            String newSurname = scanner.nextLine().trim();

            System.out.print("Podaj nowy wiek: ");
            int newAge = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Podaj nowa date urodzenia (YYYY-MM-DD): ");
            String newBirthDate = scanner.nextLine().trim();

            if (s.updateStudent(updAlbum, newName, newSurname, newAge, newBirthDate)) {
              System.out.println("Zaktualizowano dane studenta.");
            }
            break;

          default:
            System.out.println("Nieznana opcja.");
        }
      } catch (IOException e) {
        System.out.println("Blad obslugi pliku db.txt: " + e.getMessage());
      } catch (NumberFormatException e) {
        System.out.println("Wiek musi byc liczba calkowita.");
      } catch (IllegalArgumentException e) {
        System.out.println("Blad: " + e.getMessage());
      }
    }

    scanner.close();
  }
}