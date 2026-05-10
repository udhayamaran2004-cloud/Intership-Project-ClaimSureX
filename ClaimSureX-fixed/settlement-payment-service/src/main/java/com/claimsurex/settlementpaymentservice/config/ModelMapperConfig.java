package com.claimsurex.settlementpaymentservice.config;

import com.claimsurex.settlementpaymentservice.dto.*;
import com.claimsurex.settlementpaymentservice.entity.*;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);

        mapper.typeMap(Settlement.class, SettlementResponseDTO.class);
        mapper.typeMap(SettlementRequestDTO.class, Settlement.class);

        mapper.typeMap(Payment.class, PaymentResponseDTO.class);
        mapper.typeMap(PaymentRequestDTO.class, Payment.class);

        mapper.typeMap(Recovery.class, RecoveryResponseDTO.class);
        mapper.typeMap(RecoveryRequestDTO.class, Recovery.class);

        return mapper;
    }
}
