package com.fabbid.auction.common.config;

import com.fabbid.auction.common.security.Actor;
import com.fabbid.auction.common.security.CompanyAccessPolicy;
import com.fabbid.auction.lifecycle.service.AuctionService;
import java.security.Principal;
import java.util.*;
import org.springframework.context.annotation.*;
import org.springframework.http.server.*;
import org.springframework.messaging.*;
import org.springframework.messaging.simp.*;
import org.springframework.messaging.simp.config.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.*;
import org.springframework.web.socket.*;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.server.support.DefaultHandshakeHandler;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {
  private final org.springframework.beans.factory.ObjectProvider<AuctionService> auction;
  private final CompanyAccessPolicy companyAccess;
  @org.springframework.beans.factory.annotation.Value("${fabbid.frontend-origin}") private String frontendOrigin;
  @org.springframework.beans.factory.annotation.Value("${fabbid.public-gateway}") private String gatewayOrigin;
  private final java.util.concurrent.ConcurrentMap<String, Actor> sessions =
      new java.util.concurrent.ConcurrentHashMap<>();

  public WebSocketConfig(
      org.springframework.beans.factory.ObjectProvider<AuctionService> auction,
      CompanyAccessPolicy companyAccess) {
    this.auction = auction;
    this.companyAccess = companyAccess;
  }

  public void configureMessageBroker(MessageBrokerRegistry r) {
    r.enableSimpleBroker("/topic", "/queue");
    r.setApplicationDestinationPrefixes("/app");
    r.setUserDestinationPrefix("/user");
  }

  public void registerStompEndpoints(StompEndpointRegistry r) {
    r.addEndpoint("/ws/auctions")
        .setAllowedOrigins(
            frontendOrigin, gatewayOrigin)
        .setHandshakeHandler(
            new DefaultHandshakeHandler() {
              protected Principal determineUser(
                  ServerHttpRequest req, WebSocketHandler ws, Map<String, Object> attrs) {
                Actor a = Actor.current();
                companyAccess.active(a, true, "BUYER", "SUPPLIER", "ADMIN");
                return a;
              }
            });
  }

  public void configureWebSocketTransport(WebSocketTransportRegistration r) {
    r.setMessageSizeLimit(8192).setSendBufferSizeLimit(65536).setSendTimeLimit(10000);
  }

  public void configureClientInboundChannel(ChannelRegistration r) {
    r.interceptors(
        new ChannelInterceptor() {
          public Message<?> preSend(Message<?> message, MessageChannel channel) {
            StompHeaderAccessor h =
                MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
            if (h == null || h.getCommand() == null) return message;
            var cmd = h.getCommand();
            if (cmd == StompCommand.DISCONNECT) {
              if (h.getSessionId() != null) sessions.remove(h.getSessionId());
              return message;
            }
            if (cmd == StompCommand.UNSUBSCRIBE) return message;
            if (!(h.getUser() instanceof Actor actor)
                || actor.expiresAt() <= System.currentTimeMillis() / 1000)
              throw new MessagingException("Authentication expired");
            if (cmd == StompCommand.CONNECT) {
              companyAccess.active(actor, true, "BUYER", "SUPPLIER", "ADMIN");
              if (h.getSessionId() != null) sessions.put(h.getSessionId(), actor);
              return message;
            }
            String d = h.getDestination();
            if (cmd == StompCommand.SUBSCRIBE) {
              if (Set.of("/user/queue/auction-acks", "/user/queue/auction-errors").contains(d))
                return message;
              if (d != null && d.matches("/topic/auctions/[a-fA-F0-9-]{36}/updates")) {
                auction.getObject().checkRoom(actor, UUID.fromString(d.split("/")[3]));
                return message;
              }
            }
            if (cmd == StompCommand.SEND
                && actor.is("SUPPLIER")
                && d != null
                && d.matches("/app/auctions/[a-fA-F0-9-]{36}/bid")) {
              auction.getObject().checkRoom(actor, UUID.fromString(d.split("/")[3]));
              return message;
            }
            throw new MessagingException("Destination forbidden");
          }
        });
  }

  public void configureClientOutboundChannel(ChannelRegistration r) {
    r.interceptors(
        new ChannelInterceptor() {
          public Message<?> preSend(Message<?> msg, MessageChannel channel) {
            var h = SimpMessageHeaderAccessor.wrap(msg);
            String sid = h.getSessionId();
            Actor a = sid == null ? null : sessions.get(sid);
            if (h.getMessageType() == SimpMessageType.MESSAGE && a != null) {
              if (a.expiresAt() <= System.currentTimeMillis() / 1000) return null;
              try {
                companyAccess.active(a, true, "BUYER", "SUPPLIER", "ADMIN");
              } catch (RuntimeException e) {
                return null;
              }
            }
            return msg;
          }
        });
  }
}
