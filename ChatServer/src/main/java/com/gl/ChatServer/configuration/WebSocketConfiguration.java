package com.gl.ChatServer.configuration;

import com.gl.ChatServer.service.JWTService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.socket.EnableWebSocketSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.messaging.context.SecurityContextChannelInterceptor;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

import java.util.Collection;
import java.util.Collections;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfiguration implements WebSocketMessageBrokerConfigurer {

    @Autowired
    private JWTService jwtService;

    @Autowired
    private ApplicationContext context;

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.enableSimpleBroker("/topic");
        registry.setApplicationDestinationPrefixes("/ws");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/web-socket").setAllowedOriginPatterns("*").withSockJS();
    }


    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(new ChannelInterceptor() {
            @Override
            public Message<?> preSend(Message<?> message, MessageChannel channel) {
                try {
                    StompHeaderAccessor accessor =
                            MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

                    if (StompCommand.DISCONNECT.equals(accessor.getCommand())) return message;

                    String authorizationHeader = accessor.getFirstNativeHeader("Authorization");

                    if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                        String token = authorizationHeader.substring(7);

                        jwtService.validateToken(token, jwtService.extractUserAuthority(token));
                            String username = jwtService.extractUserName(token);
                            Collection<? extends GrantedAuthority> authorities =
                                    Collections.singleton(new SimpleGrantedAuthority(jwtService.extractUserAuthority(token)));

                            UsernamePasswordAuthenticationToken authToken =
                                    new UsernamePasswordAuthenticationToken(username, null, authorities);

                            // Set in SecurityContext
                            SecurityContextHolder.getContext().setAuthentication(authToken);

                            // Set the user on the accessor so it's available to WebSocket
                            accessor.setUser(authToken);
                            return message;

                    } else {
                        throw new RuntimeException("Missing or malformed Authorization header");
                    }

                } catch (Exception ex) {
                    System.out.println("WebSocket Auth Error: " + ex.getMessage());
                    StompHeaderAccessor accessor = StompHeaderAccessor.create(StompCommand.ERROR);
                    accessor.setMessage(ex.getMessage());
                    return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
                }
            }
        }, new SecurityContextChannelInterceptor()); // important for SecurityContext propagation
    }



}
