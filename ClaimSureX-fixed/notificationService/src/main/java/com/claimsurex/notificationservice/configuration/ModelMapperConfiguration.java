package com.claimsurex.notificationservice.configuration;

import com.claimsurex.notificationservice.dto.NotificationRequestDTO;
import com.claimsurex.notificationservice.entity.Notification;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Application configuration class.
 *
 * <p>Defines shared beans used across the notification service.</p>
 */
@Configuration
public class ModelMapperConfiguration {

    /**
     * Creates and registers a {@link ModelMapper} bean with TypeMap configuration.
     *
     * <p>A TypeMap is configured for {@code NotificationRequestDTO} to
     * {@code Notification} mapping to explicitly skip the {@code notificationId}
     * field, preventing ModelMapper from incorrectly mapping {@code userId}
     * into the primary key field.</p>
     *
     * @return a configured {@link ModelMapper} instance
     */
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        TypeMap<NotificationRequestDTO, Notification> typeMap =
                modelMapper.createTypeMap(NotificationRequestDTO.class, Notification.class);

        typeMap.addMappings(mapper -> mapper.skip(Notification::setNotificationId));

        return modelMapper;
    }
}