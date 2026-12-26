package com.roomiez.controller;

import com.roomiez.service.SocialService;
import java.util.*;import java.security.Principal;import org.springframework.web.bind.annotation.*;import org.springframework.transaction.annotation.Transactional;
@RestController @RequestMapping("/api/social") public class SocialController {
 final SocialService s; public SocialController(SocialService s){this.s=s;} long id(Principal p){return Long.parseLong(p.getName());}
 record MessageInput(String body){} record Decision(boolean accept){}
 @GetMapping("/notifications") Object notifications(Principal p){return s.notifications(id(p));}
 @PutMapping("/notifications/{n}/read") void read(Principal p,@PathVariable long n){s.markNotificationRead(id(p),n);}
 @GetMapping("/requests") Object requests(Principal p){return s.requests(id(p));}
 @PostMapping("/requests/{peer}") void request(Principal p,@PathVariable long peer){s.request(id(p),peer);}
 @PutMapping("/requests/{n}") void respond(Principal p,@PathVariable long n,@RequestBody Decision d){s.respond(id(p),n,d.accept());}
 @DeleteMapping("/discussion/{peer}") void end(Principal p,@PathVariable long peer){s.end(id(p),peer);}
 @GetMapping("/profile/{peer}") Object profile(Principal p,@PathVariable long peer){return s.peerProfile(id(p),peer);}
 @GetMapping("/conversations") Object conversations(Principal p){return s.conversations(id(p));}
 @GetMapping("/messages/{peer}/{mode}") Object history(Principal p,@PathVariable long peer,@PathVariable String mode){return Map.of("messages",s.history(id(p),peer,mode),"open",s.allowed(id(p),peer,mode),"me",id(p));}
 @PutMapping("/messages/{peer}/{mode}/read") void readMessages(Principal p,@PathVariable long peer,@PathVariable String mode){s.markMessagesRead(id(p),peer,mode);}
 @PostMapping("/messages/{peer}/{mode}") void send(Principal p,@PathVariable long peer,@PathVariable String mode,@RequestBody MessageInput m){s.send(id(p),peer,mode,m.body());}
}
