package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.model.enums.Role;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    public void initialize() {
        seedEmployees();
        seedClients();
        seedBooks();
        encodePasswords();
    }

    private void seedEmployees() {
        seedAdminIfAbsent();
        if (employeeRepository.count() > 1) return;
        employeeRepository.saveAll(List.of(
            employee("john.doe@email.com", "John Doe", "$2a$10$4jM9NErAlzVkNt9T6Rd6xez6jKUoiMmRp9UtCAXlooF/h39ZKtZra", "555-123-4567", LocalDate.of(1990, 5, 15)),
            employee("jane.smith@email.com", "Jane Smith", "$2a$10$qNVq/WqLvHIhJ2R7jwreReyv5eIm95/btEaQbzH3dWgUPJ554Q9zW", "555-987-6543", LocalDate.of(1985, 9, 20)),
            employee("bob.jones@email.com", "Bob Jones", "$2a$10$c7AUttnJtGXiNbqlAGCgkOZXfTF9ORZGoWXTbmtovZjh5Ul.7lwMm", "555-321-6789", LocalDate.of(1978, 3, 8)),
            employee("alice.white@email.com", "Alice White", "$2a$10$swaYuUf43mKDn8tOMw4kKOzanNLO0CM5zC4hgn6qenvFhCMVcJuoK", "555-876-5432", LocalDate.of(1982, 11, 25)),
            employee("mike.wilson@email.com", "Mike Wilson", "$2a$10$vfeOdxSGgTVGEgg5tCnDxeVrdk.xvrmziRbEjjQrGk1XClgLC0Bxa", "555-234-5678", LocalDate.of(1995, 7, 12)),
            employee("sara.brown@email.com", "Sara Brown", "$2a$10$FdhC2sG2JJ5NruyhgYrHlei9OCmQNtD8R3z3cUXtUGr29CZC989nC", "555-876-5433", LocalDate.of(1989, 1, 30)),
            employee("tom.jenkins@email.com", "Tom Jenkins", "$2a$10$Lmdwi0SUjsN3mQ6FzLCIveKphCEkdYLpPr0QwwwOMHLmOaTfQcgAu", "555-345-6789", LocalDate.of(1975, 6, 18)),
            employee("lisa.taylor@email.com", "Lisa Taylor", "$2a$10$xBwpUjIh4IjhmuTrt9fYv.IegcsyMYf0dN.aie3P2kHmM2xhTAwce", "555-789-0123", LocalDate.of(1987, 12, 4)),
            employee("david.wright@email.com", "David Wright", "$2a$10$/bq2Pi798ED9NLevG0PPsuPGFO50TBqItSVvT3kGo/iZ9JN4s7tLe", "555-456-7890", LocalDate.of(1992, 8, 22)),
            employee("emily.harris@email.com", "Emily Harris", "$2a$10$5eev0P0jgLQ.VFX91dkqUOic7.gHMlZmFD7ULcZRGVgWBvTNEWFd6", "555-098-7654", LocalDate.of(1980, 4, 10))
        ));
    }

    private void seedAdminIfAbsent() {
        if (employeeRepository.getEmployeeByEmail("admin@bookstore.com").isPresent()) return;
        employeeRepository.save(new Employee(null, "admin@bookstore.com",
                passwordEncoder.encode("Admin1234!"), "Admin",
                "000-000-0000", LocalDate.of(1990, 1, 1), Role.ADMIN));
    }

    private void seedClients() {
        if (clientRepository.count() > 0) return;
        clientRepository.saveAll(List.of(
            client("client1@example.com", "Medelyn Wright", "$2a$10$WZh5id4Z1pvSd6.GF5zvMuQCkrJ7fxRecnhu3Wjzrka6mmvnOyeoq", new BigDecimal("1000.00")),
            client("client2@example.com", "Landon Phillips", "$2a$10$nFHYYll7A2ENHa.MzicDOuREvPmU4FpWyxVEp5kHNNveKeZxwlkE2", new BigDecimal("1500.50")),
            client("client3@example.com", "Harmony Mason", "$2a$10$opLJSL10m1MRbEOwAidlxuGwdTX8wtqwqtV0ksyOUYelQaZ1NQ0iu", new BigDecimal("800.75")),
            client("client4@example.com", "Archer Harper", "$2a$10$f6CkbTYtpCb83p35Y7bbHe1hAxxRsnqzR5HMNCfif6G.JnFdyIVba", new BigDecimal("1200.25")),
            client("client5@example.com", "Kira Jacobs", "$2a$10$AaZCSsm7QMiMYfNYXsW7W.NozKRF6ORcTkafpph2/tJnYZkffvIAS", new BigDecimal("900.80")),
            client("client6@example.com", "Maximus Kelly", "$2a$10$1OPFW72HjcyZ95G7MBXyzehzQ2ZsQFJzPo7BGVF86q1ZrKbfSdi6q", new BigDecimal("1100.60")),
            client("client7@example.com", "Sierra Mitchell", "$2a$10$vfeOdxSGgTVGEgg5tCnDxeVrdk.xvrmziRbEjjQrGk1XClgLC0Bxa", new BigDecimal("1300.45")),
            client("client8@example.com", "Quinton Saunders", "$2a$10$nZARwsJx6vnH7lT55/fXc.J/1F1oPXLP.VCvsVZuUG0pdB6Nxtxmq", new BigDecimal("950.30")),
            client("client9@example.com", "Amina Clarke", "$2a$10$kYUvcdtr6rFFPpDTeBCZG.y6MPqrglUdrBTwq1GZxrNk0Ti0X3gIK", new BigDecimal("1050.90")),
            client("client10@example.com", "Bryson Chavez", "$2a$10$zjeXDzavaV5LT4A/63FNgeFtDVJuOYEyejNrwpDvopvmd/KOcy/8W", new BigDecimal("880.20"))
        ));
    }

    private void seedBooks() {
        if (bookRepository.count() > 0) return;
        bookRepository.saveAll(List.of(
            book("The Hidden Treasure", "Adventure", AgeGroup.ADULT, new BigDecimal("24.99"), LocalDate.of(2018, 5, 15), "Emily White", 400, "Mysterious journey", "An enthralling adventure of discovery"),
            book("Echoes of Eternity", "Fantasy", AgeGroup.TEEN, new BigDecimal("16.50"), LocalDate.of(2011, 1, 15), "Daniel Black", 350, "Magical realms", "A spellbinding tale of magic and destiny"),
            book("Whispers in the Shadows", "Mystery", AgeGroup.ADULT, new BigDecimal("29.95"), LocalDate.of(2018, 8, 11), "Sophia Green", 450, "Intriguing suspense", "A gripping mystery that keeps you guessing"),
            book("The Starlight Sonata", "Romance", AgeGroup.ADULT, new BigDecimal("21.75"), LocalDate.of(2011, 5, 15), "Michael Rose", 320, "Heartwarming love story", "A beautiful journey of love and passion"),
            book("Beyond the Horizon", "Science Fiction", AgeGroup.CHILD, new BigDecimal("18.99"), LocalDate.of(2004, 5, 15), "Alex Carter", 280, "Interstellar adventure", "An epic sci-fi adventure beyond the stars"),
            book("Dancing with Shadows", "Thriller", AgeGroup.ADULT, new BigDecimal("26.50"), LocalDate.of(2015, 5, 15), "Olivia Smith", 380, "Suspenseful twists", "A thrilling tale of danger and intrigue"),
            book("Voices in the Wind", "Historical Fiction", AgeGroup.ADULT, new BigDecimal("32.00"), LocalDate.of(2017, 5, 15), "William Turner", 500, "Rich historical setting", "A compelling journey through time"),
            book("Serenade of Souls", "Fantasy", AgeGroup.TEEN, new BigDecimal("15.99"), LocalDate.of(2013, 5, 15), "Isabella Reed", 330, "Enchanting realms", "A magical fantasy filled with wonder"),
            book("Silent Whispers", "Mystery", AgeGroup.ADULT, new BigDecimal("27.50"), LocalDate.of(2021, 5, 15), "Benjamin Hall", 420, "Intricate detective work", "A mystery that keeps you on the edge"),
            book("Whirlwind Romance", "Romance", AgeGroup.OTHER, new BigDecimal("23.25"), LocalDate.of(2022, 5, 15), "Emma Turner", 360, "Passionate love affair", "A romance that sweeps you off your feet")
        ));
    }

    private void encodePasswords() {
        employeeRepository.findAll().forEach(emp -> {
            if (!emp.getPassword().startsWith("$2a$")) {
                emp.setPassword(passwordEncoder.encode(emp.getPassword()));
                employeeRepository.save(emp);
            }
        });

        clientRepository.findAll().forEach(client -> {
            if (!client.getPassword().startsWith("$2a$")) {
                client.setPassword(passwordEncoder.encode(client.getPassword()));
                clientRepository.save(client);
            }
        });
    }

    private Employee employee(String email, String name, String password, String phone, LocalDate birthDate) {
        return new Employee(null, email, password, name, phone, birthDate, Role.EMPLOYEE);
    }

    private Client client(String email, String name, String password, BigDecimal balance) {
        Client c = new Client(null, email, password, name, balance, Role.CUSTOMER);
        c.setBlocked(false);
        return c;
    }

    private Book book(String name, String genre, AgeGroup ageGroup, BigDecimal price,
                      LocalDate pubDate, String author, int pages, String characteristics, String description) {
        Book b = new Book();
        b.setName(name);
        b.setGenre(genre);
        b.setAgeGroup(ageGroup);
        b.setPrice(price);
        b.setPublicationDate(pubDate);
        b.setAuthor(author);
        b.setPages(pages);
        b.setCharacteristics(characteristics);
        b.setDescription(description);
        b.setLanguage(Language.ENGLISH);
        return b;
    }
}
