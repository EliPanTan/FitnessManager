package bg.fitness;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Модел на клиент и неговия абонамент. */
public class Client {
    private final int id;
    private final String firstName;
    private final String lastName;
    private final String phone;
    private final String email;
    private final String membershipType;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final BigDecimal fee;

    public Client(int id, String firstName, String lastName, String phone, String email,
                  String membershipType, LocalDate startDate, LocalDate endDate,
                  BigDecimal fee) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.membershipType = membershipType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.fee = fee;
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getMembershipType() { return membershipType; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public BigDecimal getFee() { return fee; }
}
