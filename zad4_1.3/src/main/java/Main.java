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
      System.out.println("3 - Wyszukaj studenta po imieniu");
      System.out.println("4 - Usun studenta");
      System.out.println("5 - Zaktualizuj dane studenta");
      System.out.println("0 - Wyjscie");
      System.out.print("Wybor: ");

      String choice = scanner.nextLine();

      if (choice.equals("0")) {
        break;
      }

      try {
        switch (choice) {
          case "1":
            System.out.print("Podaj imie: ");
            String name = scanner.nextLine();

            System.out.print("Podaj nazwisko: ");
            String surname = scanner.nextLine();

            System.out.print("Podaj wiek: ");
            int age = Integer.parseInt(scanner.nextLine());

            System.out.print("Podaj date urodzenia (np. 2004-05-12): ");
            String birthDate = scanner.nextLine();

            s.addStudent(new Student(name, surname, age, birthDate));
            System.out.println("Dodano studenta do bazy.");
            break;

          case "2":
            var students = s.getStudents();
            System.out.println("\nLista studentow:");
            for (Student current : students) {
              System.out.println(current.ToString());
            }
            break;

          case "3":
            System.out.print("Podaj imie szukanego studenta: ");
            String searchName = scanner.nextLine();
            Student found = s.findStudentByName(searchName);

            if (found != null) {
              System.out.println("Znaleziono: " + found.ToString());
            } else {
              System.out.println("Nie znaleziono studenta o imieniu: " + searchName);
            }
            break;

          case "4":
            System.out.print("Podaj imie studenta do usuniecia: ");
            String delName = scanner.nextLine();

            System.out.print("Podaj nazwisko studenta do usuniecia: ");
            String delSurname = scanner.nextLine();

            if (s.removeStudent(delName, delSurname)) {
              System.out.println("Usunieto studenta z bazy.");
            } else {
              System.out.println("Nie znaleziono studenta o podanym imieniu i nazwisku.");
            }
            break;

          case "5":
            System.out.print("Podaj imie studenta do aktualizacji: ");
            String updName = scanner.nextLine();

            System.out.print("Podaj nazwisko studenta do aktualizacji: ");
            String updSurname = scanner.nextLine();

            Student toUpdate = s.findStudent(updName, updSurname);
            if (toUpdate == null) {
              System.out.println("Nie znaleziono studenta o podanym imieniu i nazwisku.");
              break;
            }

            System.out.println("Obecny wiek: " + toUpdate.GetAge());
            System.out.print("Podaj nowy wiek: ");
            int newAge = Integer.parseInt(scanner.nextLine());

            if (s.updateStudentAge(updName, updSurname, newAge)) {
              System.out.println("Zaktualizowano wiek studenta.");
            }
            break;

          default:
            System.out.println("Nieznana opcja.");
        }
      } catch (IOException e) {
        System.out.println("Blad obslugi pliku db.txt: " + e.getMessage());
      } catch (NumberFormatException e) {
        System.out.println("Wiek musi byc liczba calkowita.");
      }
    }

    scanner.close();
  }
}