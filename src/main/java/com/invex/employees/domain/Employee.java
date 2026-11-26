package com.invex.employees.domain;

import java.time.Instant;
import java.time.LocalDate;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "employees")
@EntityListeners(AuditingEntityListener.class)
public class Employee {
    @Id
    @GeneratedValue(generator = "uuid")
    @GenericGenerator(name = "uuid", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(nullable = false, updatable = false, length = 36)
    private String id;

    @Column(nullable = false, length = EmployeeConstraints.MAX_NAME_LENGTH)
    private String firstName;
    @Column(length = EmployeeConstraints.MAX_NAME_LENGTH)
    private String middleName;
    @Column(nullable = false, length = EmployeeConstraints.MAX_NAME_LENGTH)
    private String paternalSurname;
    @Column(length = EmployeeConstraints.MAX_NAME_LENGTH)
    private String maternalSurname;
    @Column(nullable = false)
    private Integer age;
    @Column(nullable = false, length = EmployeeConstraints.MAX_SEX_LENGTH)
    private String sex;
    @Column(nullable = false)
    private LocalDate birthDate;
    @Column(nullable = false, length = EmployeeConstraints.MAX_POSITION_LENGTH)
    private String position;
    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @Column(nullable = false)
    private Boolean active;

    protected Employee() { }

    private Employee(String firstName, String middleName, String paternalSurname, String maternalSurname,
                    Integer age, String sex, LocalDate birthDate, String position, Boolean active) {
        this.firstName = firstName;
        this.middleName = middleName;
        this.paternalSurname = paternalSurname;
        this.maternalSurname = maternalSurname;
        this.age = age;
        this.sex = sex;
        this.birthDate = birthDate;
        this.position = position;
        this.active = active;
    }

    public String getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getMiddleName() { return middleName; }
    public String getPaternalSurname() { return paternalSurname; }
    public String getMaternalSurname() { return maternalSurname; }
    public Integer getAge() { return age; }
    public String getSex() { return sex; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getPosition() { return position; }
    public Instant getCreatedAt() { return createdAt; }
    public Boolean getActive() { return active; }
    public void setFirstName(String value) { firstName = value; }
    public void setMiddleName(String value) { middleName = value; }
    public void setPaternalSurname(String value) { paternalSurname = value; }
    public void setMaternalSurname(String value) { maternalSurname = value; }
    public void setAge(Integer value) { age = value; }
    public void setSex(String value) { sex = value; }
    public void setBirthDate(LocalDate value) { birthDate = value; }
    public void setPosition(String value) { position = value; }
    public void setActive(Boolean value) { active = value; }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private String firstName;
        private String middleName;
        private String paternalSurname;
        private String maternalSurname;
        private Integer age;
        private String sex;
        private LocalDate birthDate;
        private String position;
        private Boolean active;

        private Builder() { }
        public Builder firstName(String value) { firstName = value; return this; }
        public Builder middleName(String value) { middleName = value; return this; }
        public Builder paternalSurname(String value) { paternalSurname = value; return this; }
        public Builder maternalSurname(String value) { maternalSurname = value; return this; }
        public Builder age(Integer value) { age = value; return this; }
        public Builder sex(String value) { sex = value; return this; }
        public Builder birthDate(LocalDate value) { birthDate = value; return this; }
        public Builder position(String value) { position = value; return this; }
        public Builder active(Boolean value) { active = value; return this; }
        public Employee build() {
            return new Employee(firstName, middleName, paternalSurname, maternalSurname,
                    age, sex, birthDate, position, active);
        }
    }
}
