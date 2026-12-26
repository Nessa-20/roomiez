package com.roomiez.entity;



import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

@Entity
public class Profile {
    @Id
    public Long id;

    public enum Type {HAVE_ROOM, NEED_ROOM}

    public enum Occupation {STUDENT, PROFESSIONAL, FRESHER}

    public enum Sleep {EARLY, NORMAL, NIGHT_OWL}

    public enum Food {VEG, NON_VEG, ANY}

    public enum YesNo {YES, NO}

    public enum Guests {RARELY, SOMETIMES, OFTEN}

    public enum Importance {DEALBREAKER, PREFERENCE}

    @NotBlank
    @Size(max = 100)
    public String fullName;
    @NotNull
    @Min(18)
    @Max(100)
    public Integer age;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Type type;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Occupation occupation;
    @NotNull
    @ManyToOne
    public Location location;
    @NotNull
    @Min(0)
    public Integer budgetMin;
    @NotNull
    @Min(1)
    public Integer budgetMax;
    @NotNull
    public LocalDate moveInDate;
    @NotBlank
    @Size(max = 500)
    @Column(length = 500)
    public String bio;
    @NotNull
    @Min(1)
    @Max(5)
    public Integer cleanliness;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Sleep sleep;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Food food;
    @NotNull
    @Enumerated(EnumType.STRING)
    public YesNo smoking;
    @NotNull
    @Enumerated(EnumType.STRING)
    public YesNo drinking;
    @NotNull
    @Enumerated(EnumType.STRING)
    public YesNo workFromHome;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Guests guests;
    @NotNull
    @Enumerated(EnumType.STRING)
    public YesNo pets;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Importance cleanlinessImportance;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Importance sleepImportance;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Importance foodImportance;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Importance smokingImportance;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Importance drinkingImportance;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Importance workFromHomeImportance;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Importance guestsImportance;
    @NotNull
    @Enumerated(EnumType.STRING)
    public Importance petsImportance;

    @AssertTrue(message = "Maximum budget must be at least minimum budget")
    public boolean isBudgetValid() {
        return budgetMin == null || budgetMax == null || budgetMax >= budgetMin;
    }
}