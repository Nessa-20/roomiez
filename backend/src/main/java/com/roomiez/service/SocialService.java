package com.roomiez.service;

import com.roomiez.entity.Profile;
import com.roomiez.entity.Swipe;
import com.roomiez.repository.ProfileRepository;
import com.roomiez.repository.SwipeRepository;
import com.roomiez.repository.UserRepository;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
@Service public class SocialService {
 final JdbcTemplate db; final SimpMessagingTemplate live; final UserRepository users; final ProfileRepository profiles; final SwipeRepository swipes; final CompatibilityService compatibility;
 public SocialService(JdbcTemplate db,SimpMessagingTemplate live,UserRepository users,ProfileRepository profiles,SwipeRepository swipes,CompatibilityService compatibility){this.db=db;this.live=live;this.users=users;this.profiles=profiles;this.swipes=swipes;this.compatibility=compatibility;}
 @EventListener(ApplicationReadyEvent.class) public void schema(){
 db.execute("create table if not exists social_notification(id bigserial primary key, recipient bigint not null, actor bigint not null, kind varchar(40) not null, read_flag boolean not null default false, created_at timestamptz not null default now())");
 db.execute("create table if not exists social_discussion(id bigserial primary key, requester bigint not null, recipient bigint not null, status varchar(20) not null, unique(requester,recipient))");
 db.execute("create table if not exists social_message(id bigserial primary key, sender bigint not null, recipient bigint not null, mode varchar(20) not null, body varchar(2000) not null, read_flag boolean not null default false, created_at timestamptz not null default now())");
 }
 public void clearLikeNotifications(long recipient,long actor){db.update("update social_notification set read_flag=true where recipient=? and actor=? and kind in ('LIKE','MATCH')",recipient,actor);}
 public void markNotificationRead(long user,long notification){db.update("update social_notification set read_flag=true where id=? and recipient=?",notification,user);push(user);}
 public void markMessagesRead(long user,long peer,String mode){if(!Set.of("MATCH","DISCUSSION").contains(mode))fail("Invalid mode");db.update("update social_message set read_flag=true where sender=? and recipient=? and mode=? and read_flag=false",peer,user,mode);}
 public Object peerProfile(long me,long peer){if(!mutual(me,peer)&&!discussion(me,peer)&&history(me,peer,"MATCH").isEmpty()&&history(me,peer,"DISCUSSION").isEmpty())throw new ResponseStatusException(HttpStatus.FORBIDDEN);var a=profiles.findById(me).orElseThrow();var b=profiles.findById(peer).orElseThrow();var r=compatibility.calculate(a,b);return Map.of("profile",b,"score",r.score(),"breakdown",r.breakdown(),"liked",liked(me,peer),"mutual",mutual(me,peer),"canLike",r.compatible()&&swipes.findByActorIdAndTargetId(me,peer).isEmpty());}
 public void fail(String s){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,s);}
 public void lock(long a,long b){if(a==b)fail("Cannot contact yourself");users.lockById(Math.min(a,b)).orElseThrow();if(!profiles.existsById(b)||!profiles.existsById(a))fail("Profile required");}
 public void push(long user){Runnable r=()->live.convertAndSendToUser(Long.toString(user),"/queue/updates",Map.of("changed",true));if(TransactionSynchronizationManager.isSynchronizationActive())TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization(){public void afterCommit(){r.run();}});else r.run();}
 public void notify(long recipient,long actor,String kind){db.update("insert into social_notification(recipient,actor,kind) values(?,?,?)",recipient,actor,kind);push(recipient);}
 public boolean mutual(long a,long b){return liked(a,b)&&liked(b,a);}
 public boolean liked(long a,long b){return swipes.findByActorIdAndTargetId(a,b).map(s->s.action==Swipe.Action.LIKE).orElse(false);}
 public boolean discussion(long a,long b){return db.queryForObject("select count(*) from social_discussion where status='ACCEPTED' and ((requester=? and recipient=?) or (requester=? and recipient=?))",Long.class,a,b,b,a)>0;}
 @Transactional public void request(long a,long b){lock(a,b);if(mutual(a,b)||!compatibility.calculate(profiles.findById(a).orElseThrow(),profiles.findById(b).orElseThrow()).compatible())fail("Discussion unavailable");if(db.queryForObject("select count(*) from social_discussion where (requester=? and recipient=?) or (requester=? and recipient=?)",Long.class,a,b,b,a)>0)fail("A discussion request already exists");db.update("insert into social_discussion(requester,recipient,status) values(?,?,'PENDING')",a,b);notify(b,a,"DISCUSSION_REQUEST");push(a);}
 @Transactional public void respond(long a,long id,boolean accept){var rows=db.queryForList("select * from social_discussion where id=? and recipient=?",id,a);if(rows.isEmpty())fail("Request not found");long b=((Number)rows.get(0).get("requester")).longValue();lock(a,b);if(db.update("update social_discussion set status=? where id=? and recipient=? and status='PENDING'",accept?"ACCEPTED":"DECLINED",id,a)!=1)fail("Request already answered");notify(b,a,accept?"DISCUSSION_ACCEPTED":"DISCUSSION_DECLINED");push(a);}
 @Transactional public void end(long a,long b){lock(a,b);closeDiscussion(a,b);push(a);push(b);}
 public void closeDiscussion(long a,long b){db.update("update social_discussion set status='CLOSED' where status in ('PENDING','ACCEPTED') and ((requester=? and recipient=?) or (requester=? and recipient=?))",a,b,b,a);}
 @Transactional public void send(long a,long b,String mode,String body){lock(a,b);if(body==null||body.isBlank()||body.length()>2000)fail("Message must contain 1–2000 characters");if(!allowed(a,b,mode))fail("Conversation is closed or not accepted");db.update("insert into social_message(sender,recipient,mode,body) values(?,?,?,?)",a,b,mode,body.trim());notify(b,a,"MESSAGE_"+mode);push(a);}
 public boolean allowed(long a,long b,String mode){return "MATCH".equals(mode)?mutual(a,b):"DISCUSSION".equals(mode)&&discussion(a,b);}
 public List<Map<String,Object>> history(long a,long b,String mode){if(!Set.of("MATCH","DISCUSSION").contains(mode))fail("Invalid mode");return db.queryForList("select * from social_message where mode=? and ((sender=? and recipient=?) or (sender=? and recipient=?)) order by id",mode,a,b,b,a);}
 public List<Map<String,Object>> notifications(long a){return db.queryForList("select n.*,p.full_name as name from social_notification n left join profile p on p.id=n.actor where recipient=? order by n.id desc limit 100",a);}
 public List<Map<String,Object>> requests(long a){return db.queryForList("select d.*, (d.recipient=?) as incoming,p.full_name as name from social_discussion d left join profile p on p.id=case when requester=? then recipient else requester end where requester=? or recipient=? order by d.id desc",a,a,a,a);}
 public List<Map<String,Object>> conversations(long a){var out=new ArrayList<Map<String,Object>>();var peers=new HashSet<Long>();for(var s:swipes.findByActorIdAndAction(a,Swipe.Action.LIKE))if(mutual(a,s.targetId))peers.add(s.targetId);for(var r:requests(a))if("ACCEPTED".equals(r.get("status")))peers.add(((Number)(Objects.equals(((Number)r.get("requester")).longValue(),a)?r.get("recipient"):r.get("requester"))).longValue());for(var r:db.queryForList("select distinct case when sender=? then recipient else sender end as peer from social_message where sender=? or recipient=?",a,a,a))peers.add(((Number)r.get("peer")).longValue());for(long b:peers)for(String mode:List.of("MATCH","DISCUSSION")){var h=history(a,b,mode);boolean open=allowed(a,b,mode);if(!open&&h.isEmpty())continue;var row=new LinkedHashMap<String,Object>();row.put("peer",b);row.put("mode",mode);row.put("open",open);row.put("name",profiles.findById(b).map(p->p.fullName).orElse("Former user"));row.put("last",h.isEmpty()?"":h.get(h.size()-1).get("body"));row.put("lastAt",h.isEmpty()?null:h.get(h.size()-1).get("created_at"));row.put("unread",h.stream().filter(m->((Number)m.get("recipient")).longValue()==a&&!Boolean.TRUE.equals(m.get("read_flag"))).count());out.add(row);}return out;}
}
