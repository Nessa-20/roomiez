package com.roomiez.service;

import com.roomiez.entity.Location;
import com.roomiez.entity.Profile;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static com.roomiez.entity.Profile.*;

class CompatibilityServiceTest {
    CompatibilityService service = new CompatibilityService();

    Profile sample() {
        Profile p = new Profile();
        p.type = Type.NEED_ROOM;
        p.budgetMin = 8000;
        p.budgetMax = 12000;
        p.location = new Location();
        p.location.id = 1L;
        p.location.city = "Mumbai";
        p.location.zone = "Western";
        p.location.area = "Andheri";
        p.cleanliness = 5;
        p.sleep = Sleep.NORMAL;
        p.food = Food.VEG;
        p.smoking = p.drinking = p.workFromHome = p.pets = YesNo.NO;
        p.guests = Guests.RARELY;
        p.cleanlinessImportance = p.sleepImportance = p.foodImportance = p.smokingImportance = p.drinkingImportance = p.workFromHomeImportance = p.guestsImportance = p.petsImportance = Importance.PREFERENCE;
        return p;
    }

    @Test
    void perfect() {
        assertEquals(100.0, service.calculate(sample(), sample()).score());
    }

    @Test
    void dealbreaker() {
        Profile a = sample(), b = sample();
        b.smoking = YesNo.YES;
        b.smokingImportance = Importance.DEALBREAKER;
        assertFalse(service.calculate(a, b).compatible());
    }

    @Test
    void noBudgetOverlap() {
        Profile b = sample();
        b.budgetMin = 15000;
        b.budgetMax = 20000;
        assertEquals(80.0, service.calculate(sample(), b).score());
    }

    @Test
    void partial() {
        Profile b = sample();
        b.sleep = Sleep.EARLY;
        b.cleanliness = 3;
        assertEquals(90.0, service.calculate(sample(), b).score());
    }
}
