package com.roomiez.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.config.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.socket.config.annotation.*;
@Configuration @EnableWebSocketMessageBroker
public class LiveConfig implements WebSocketMessageBrokerConfigurer {
 private final JwtDecoder decoder;
 public LiveConfig(JwtDecoder decoder){this.decoder=decoder;}
 public void registerStompEndpoints(StompEndpointRegistry r){r.addEndpoint("/ws").setAllowedOrigins("http://localhost:5173");}
 public void configureMessageBroker(MessageBrokerRegistry r){r.enableSimpleBroker("/queue");r.setUserDestinationPrefix("/user");}
 public void configureClientInboundChannel(ChannelRegistration r){r.interceptors(new ChannelInterceptor(){
 public Message<?> preSend(Message<?> m, MessageChannel c){var a=MessageHeaderAccessor.getAccessor(m,StompHeaderAccessor.class); if(a==null)return m;
 if(a.getCommand()==StompCommand.CONNECT){String t=a.getFirstNativeHeader("Authorization");if(t==null||!t.startsWith("Bearer "))throw new IllegalArgumentException("Token required");a.setUser(new JwtAuthenticationToken(decoder.decode(t.substring(7))));}
 if(a.getCommand()==StompCommand.SUBSCRIBE && (a.getUser()==null||!"/user/queue/updates".equals(a.getDestination())))throw new IllegalArgumentException("Forbidden subscription");
 if(a.getCommand()==StompCommand.SEND)throw new IllegalArgumentException("Use authenticated REST API");return m;}
 });}
}
