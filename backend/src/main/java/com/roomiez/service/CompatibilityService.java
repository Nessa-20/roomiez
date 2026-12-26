package com.roomiez.service;

import com.roomiez.entity.Location;
import com.roomiez.entity.Profile;

import java.util.*;

import org.springframework.stereotype.Service;

import static com.roomiez.entity.Profile.*;

@Service
public class CompatibilityService {
    public record Breakdown(String label, Object firstValue, Object secondValue, String status, double points) {
    }

    public record Result(boolean compatible, double score, List<Breakdown> breakdown) {
    }

    private void add(List<Breakdown> b, String label, Object a, Object c, double ratio, int weight, Importance x, Importance y) {
        boolean blocked = ratio == 0 && (x == Importance.DEALBREAKER || y == Importance.DEALBREAKER);
        b.add(new Breakdown(label, a, c, blocked ? "DEALBREAKER" : ratio == 1 ? "MATCH" : ratio == 0 ? "DIFFERENT" : "PARTIAL", ratio * weight));
    }

    private double equal(Object a, Object b) {
        return Objects.equals(a, b) ? 1 : 0;
    }

    public Result calculate(Profile a, Profile b) {
        List<Breakdown> d = new ArrayList<>();
        // Inclusive budget ranges: overlap relative to the smaller range.
        double overlap = Math.max(0L, (long) Math.min(a.budgetMax, b.budgetMax) - Math.max(a.budgetMin, b.budgetMin) + 1);
        double width = Math.min((long) a.budgetMax - a.budgetMin + 1, (long) b.budgetMax - b.budgetMin + 1);
        add(d, "Budget", a.budgetMin + "-" + a.budgetMax, b.budgetMin + "-" + b.budgetMax, overlap / width, 20, null, null);
        double loc = a.location.id.equals(b.location.id) ? 1 : (a.location.zone.equals(b.location.zone) || a.location.city.equals(b.location.city)) ? .5 : 0;
        add(d, "Location", a.location.area, b.location.area, loc, 20, null, null);
        add(d, "Cleanliness", a.cleanliness, b.cleanliness, 1 - Math.abs(a.cleanliness - b.cleanliness) / 4.0, 10, a.cleanlinessImportance, b.cleanlinessImportance);
        add(d, "Sleep", a.sleep, b.sleep, a.sleep == b.sleep ? 1 : Math.abs(a.sleep.ordinal() - b.sleep.ordinal()) == 1 ? .5 : 0, 10, a.sleepImportance, b.sleepImportance);
        add(d, "Food", a.food, b.food, a.food == b.food || a.food == Food.ANY || b.food == Food.ANY ? 1 : 0, 10, a.foodImportance, b.foodImportance);
        add(d, "Smoking", a.smoking, b.smoking, equal(a.smoking, b.smoking), 8, a.smokingImportance, b.smokingImportance);
        add(d, "Drinking", a.drinking, b.drinking, equal(a.drinking, b.drinking), 6, a.drinkingImportance, b.drinkingImportance);
        add(d, "Work from home", a.workFromHome, b.workFromHome, equal(a.workFromHome, b.workFromHome), 6, a.workFromHomeImportance, b.workFromHomeImportance);
        add(d, "Pets", a.pets, b.pets, equal(a.pets, b.pets), 5, a.petsImportance, b.petsImportance);
        add(d, "Guests", a.guests, b.guests, a.guests == b.guests ? 1 : Math.abs(a.guests.ordinal() - b.guests.ordinal()) == 1 ? .5 : 0, 5, a.guestsImportance, b.guestsImportance);
        boolean allowed = !(a.type == Type.HAVE_ROOM && b.type == Type.HAVE_ROOM) && d.stream().noneMatch(v -> v.status().equals("DEALBREAKER"));
        return new Result(allowed, Math.round(d.stream().mapToDouble(Breakdown::points).sum() * 100) / 100.0, d);
    }
}