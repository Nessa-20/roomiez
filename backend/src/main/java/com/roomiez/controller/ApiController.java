package com.roomiez.controller;

import com.roomiez.entity.Location;
import com.roomiez.entity.MatchRecord;
import com.roomiez.entity.Profile;
import com.roomiez.entity.Swipe;
import com.roomiez.entity.User;
import com.roomiez.repository.LocationRepository;
import com.roomiez.repository.MatchRepository;
import com.roomiez.repository.ProfileRepository;
import com.roomiez.repository.SwipeRepository;
import com.roomiez.repository.UserRepository;
import com.roomiez.service.CompatibilityService;
import com.roomiez.service.SocialService;
import java.util.*;
import java.time.Instant;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.transaction.annotation.Transactional;
import java.security.Principal;
@RestController
@RequestMapping("/api")
public class ApiController {
    private final UserRepository users;
    private final ProfileRepository profiles;
    private final LocationRepository locations;
    private final SwipeRepository swipes;
    private final MatchRepository matches;
    private final CompatibilityService compatibility;
    private final BCryptPasswordEncoder encoder;
    private final JwtEncoder jwt;
    private final SocialService social;
    public ApiController(UserRepository u,ProfileRepository p,LocationRepository l,SwipeRepository s,MatchRepository m,CompatibilityService c,BCryptPasswordEncoder e,JwtEncoder j, SocialService social) {
        this.social=social;
        users=u;
        profiles=p;
        locations=l;
        swipes=s;
        matches=m;
        compatibility=c;
        encoder=e;
        jwt=j;
    }
    record Register(@NotBlank @Email @Size(max=200) String email,@NotBlank @Pattern(regexp="[0-9]{10}") String phone,@NotBlank @Size(min=8,max=72) String password) {
    }
    record Login(@NotBlank @Email String email,@NotBlank String password) {
    }
    record SwipeInput(@NotNull Long targetId,@NotNull Swipe.Action action) {
    }
    record Suggestion(Long userId,Profile profile,double score,List<CompatibilityService.Breakdown> breakdown) {
    }
    record MatchView(Long matchId,Long userId,Profile profile,String email,String phone,double score,List<CompatibilityService.Breakdown> breakdown) {
    }
    private ResponseStatusException bad(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,msg);
    }
    private Long id(Principal p) {
        return Long.valueOf(p.getName());
    }
    private Profile profile(Long id) {
        return profiles.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Complete your profile first"));
    }
    private Map<String,Object> token(User u) {
        Instant now=Instant.now();
        var claims=JwtClaimsSet.builder().subject(u.id.toString()).issuedAt(now).expiresAt(now.plusSeconds(86400)).build();
        return Map.of("token",jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue(),"userId",u.id);
    }
    @PostMapping("/auth/register")
    public Map<String,Object> register(@Valid @RequestBody Register r) {
        String email=r.email().trim().toLowerCase(Locale.ROOT);
        if(users.findByEmail(email).isPresent())throw bad("Email already registered");
        User u=new User();
        u.email=email;
        u.phone=r.phone();
        u.password=encoder.encode(r.password());
        return token(users.save(u));
    }
    @PostMapping("/auth/login")
    public Map<String,Object> login(@Valid @RequestBody Login r) {
        User u=users.findByEmail(r.email().trim().toLowerCase(Locale.ROOT)).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
        if(!encoder.matches(r.password(),u.password))throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
        return token(u);
    }
    @GetMapping("/locations")
    public List<Location> locations() {
        return locations.findAll().stream().sorted(Comparator.comparing((Location l)->l.city).thenComparing(l->l.zone).thenComparing(l->l.area)).toList();
    }
    @GetMapping("/profile/me")
    public Profile me(Principal p) {
        return profile(id(p));
    }
    @PutMapping("/profile/me")
    public Profile update(Principal p,@Valid @RequestBody Profile body) {
        body.id=id(p);
        if(body.location.id==null)throw bad("Location ID required");
        body.location=locations.findById(body.location.id).orElseThrow(()->bad("Unknown location"));
        return profiles.save(body);
    }
    @GetMapping("/discover")
    public List<Suggestion> discover(Principal p) {
        Long me=id(p);
        Profile a=profile(me);
        Set<Long> seen=new HashSet<>();
        swipes.findByActorId(me).forEach(s->seen.add(s.targetId));
        List<Suggestion> out=new ArrayList<>();
        for(Profile b:profiles.findAll()) {
            if(b.id.equals(me)||seen.contains(b.id))continue;
            var r=compatibility.calculate(a,b);
            if(r.compatible())out.add(new Suggestion(b.id,b,r.score(),r.breakdown()));
        }
        out.sort(Comparator.comparingDouble(Suggestion::score).reversed());
        return out;
    }
    // Lock the lower user ID until commit so reciprocal likes cannot race.
    @PostMapping("/swipes")
    @Transactional
    public Map<String,Object> swipe(Principal p,@Valid @RequestBody SwipeInput input) {
        Long me=id(p),other=input.targetId();
        users.lockById(Math.min(me,other)).orElseThrow(()->bad("Unknown user"));
        if(me.equals(other)||!compatibility.calculate(profile(me),profile(other)).compatible())throw bad("Incompatible target");
        if(swipes.findByActorIdAndTargetId(me,other).isPresent())throw bad("Already swiped");
        Swipe s=new Swipe();
        s.actorId=me;
        s.targetId=other;
        s.action=input.action();
        swipes.save(s);
        boolean mutual=s.action==Swipe.Action.LIKE&&swipes.findByActorIdAndTargetId(other,me).map(v->v.action==Swipe.Action.LIKE).orElse(false);
        if(mutual) {
            MatchRecord m=new MatchRecord();
            m.firstId=Math.min(me,other);
            m.secondId=Math.max(me,other);
            matches.save(m);
            social.notify(me,other,"MATCH"); social.notify(other,me,"MATCH");
        }
        if(s.action==Swipe.Action.LIKE && !mutual) social.notify(other,me,"LIKE");
        social.push(me);
        return Map.of("matched",mutual);
    }
    @DeleteMapping("/likes/{targetId}") @Transactional
    public Map<String,Object> withdraw(Principal p,@PathVariable Long targetId){
        Long me=id(p); social.lock(me,targetId);
        Swipe s=swipes.findByActorIdAndTargetId(me,targetId).orElseThrow(()->bad("Like not found"));
        if(s.action!=Swipe.Action.LIKE)throw bad("Not a like");
        boolean mutual=social.mutual(me,targetId);
        swipes.delete(s);
        matches.findByFirstIdOrSecondId(me,me).stream().filter(m->m.firstId.equals(targetId)||m.secondId.equals(targetId)).forEach(matches::delete);
        if(mutual) social.closeDiscussion(me,targetId);
        social.clearLikeNotifications(targetId,me);
        social.push(me);social.push(targetId);return Map.of("withdrawn",true);
    }
    @GetMapping("/matches")
    public List<MatchView> matches(Principal p) {
        Long me=id(p);
        return matches.findByFirstIdOrSecondId(me,me).stream().map(m->{Long other=m.firstId.equals(me)?m.secondId:m.firstId;User u=users.findById(other).orElseThrow();var r=compatibility.calculate(profile(me),profile(other));return new MatchView(m.id,other,profile(other),u.email,u.phone,r.score(),r.breakdown());}).toList();
    }

    @GetMapping("/swipes/skipped")
    public List<Suggestion> skippedProfiles(Principal p) {
        Long me = id(p);
        Profile a = profile(me);
        List<Suggestion> out = new ArrayList<>();
        for (Swipe s : swipes.findByActorId(me)) {
            if (s.action != Swipe.Action.SKIP) continue;
            profiles.findById(s.targetId).ifPresent(b -> {
                var r = compatibility.calculate(a, b);
                if (r.compatible()) out.add(new Suggestion(b.id, b, r.score(), r.breakdown()));
            });
        }
        out.sort(Comparator.comparingDouble(Suggestion::score).reversed());
        return out;
    }

    @DeleteMapping("/swipes/skipped/{targetId}")
    @Transactional
    public Map<String, Object> restoreSkipped(Principal p, @PathVariable Long targetId) {
        Long me = id(p);
        users.lockById(Math.min(me, targetId)).orElseThrow(() -> bad("Unknown user"));
        Swipe s = swipes.findByActorIdAndTargetId(me, targetId)
                .orElseThrow(() -> bad("Swipe not found"));
        if (s.action != Swipe.Action.SKIP) throw bad("Only skipped profiles can be restored");
        if (!compatibility.calculate(profile(me), profile(targetId)).compatible())
            throw bad("Profile is no longer compatible");
        swipes.delete(s);
        return Map.of("restored", true);
    }

    record LikeView(Long userId, Profile profile, double score,
                    List<CompatibilityService.Breakdown> breakdown,
                    boolean mutual, boolean canLikeBack) {}

    private List<LikeView> likeViews(Long me, boolean received) {
        Profile a = profile(me);
        List<Swipe> rows = received
                ? swipes.findByTargetIdAndAction(me, Swipe.Action.LIKE)
                : swipes.findByActorIdAndAction(me, Swipe.Action.LIKE);
        List<LikeView> out = new ArrayList<>();
        for (Swipe s : rows) {
            Long other = received ? s.actorId : s.targetId;
            profiles.findById(other).ifPresent(b -> {
                var r = compatibility.calculate(a, b);
                if (!r.compatible() && received) return;
                var own = swipes.findByActorIdAndTargetId(me, other);
                boolean mutual = swipes.findByActorIdAndTargetId(other, me)
                        .map(v -> v.action == Swipe.Action.LIKE).orElse(false)
                        && own.map(v -> v.action == Swipe.Action.LIKE).orElse(false);
                out.add(new LikeView(other, b, r.score(), r.breakdown(), mutual,
                        received && own.isEmpty()));
            });
        }
        out.sort(Comparator.comparingDouble(LikeView::score).reversed());
        return out;
    }

    @GetMapping("/likes/sent")
    public List<LikeView> likesSent(Principal p) {
        return likeViews(id(p), false);
    }

    @GetMapping("/likes/received")
    public List<LikeView> likesReceived(Principal p) {
        return likeViews(id(p), true);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(Principal p) {
        Long me = id(p);
        return Map.of(
                "fullName", profile(me).fullName,
                "discoverCount", discover(p).size(),
                "likesSentCount", likesSent(p).size(),
                "likesReceivedCount", likesReceived(p).size(),
                "matchesCount", matches.findByFirstIdOrSecondId(me, me).size(),
                "skippedCount", skippedProfiles(p).size()
        );
    }
}
