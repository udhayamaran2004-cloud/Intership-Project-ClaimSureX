package com.claimsurex.policyservice.configuration;

import com.claimsurex.policyservice.dto.CoverageRequest;
import com.claimsurex.policyservice.dto.CoverageResponse;
import com.claimsurex.policyservice.entities.Coverage;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for ModelMapper.
 *
 * <p>Registers two custom TypeMap rules to handle field name
 * mismatches between our entities and DTOs:</p>
 *
 * <ul>
 *   <li><b>Rule 1:</b> {@code Coverage} → {@code CoverageResponse}
 *       — teaches ModelMapper to extract {@code policyId} from the
 *       nested {@code coverage.policy.policyId} path.</li>
 *   <li><b>Rule 2:</b> {@code CoverageRequest} → {@code Coverage}
 *       — skips the {@code policy} field because the service layer
 *       sets it manually after fetching the Policy from the DB.</li>
 * </ul>
 *
 * <p>All other entity ↔ DTO mappings work automatically because
 * field names match exactly.</p>
 */
@Configuration
public class ModelMapperConfiguration {

    /**
     * Creates and registers a {@link ModelMapper} bean with custom TypeMap rules.
     *
     * @return fully configured {@link ModelMapper} instance
     */
    @Bean
    public ModelMapper mapper() {
        ModelMapper mapper = new ModelMapper();

        // STRICT strategy — only map fields with exactly matching names
        // Prevents accidental mappings between similar but different fields
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT);

        // ── Rule 1: Coverage entity → CoverageResponse DTO ──────────────────
        //
        // Problem:  CoverageResponse has a flat 'policyId' (Long)
        //           Coverage entity has a nested 'policy' (Policy object)
        //           ModelMapper cannot resolve this automatically
        //
        // Solution: Tell ModelMapper explicitly:
        //           "navigate into coverage.getPolicy().getPolicyId()
        //            and put the result into CoverageResponse.setPolicyId()"
        mapper.typeMap(Coverage.class, CoverageResponse.class)
                .addMapping(
                        src -> src.getPolicy().getPolicyId(),  // source path
                        CoverageResponse::setPolicyId          // destination setter
                );

        // ── Rule 2: CoverageRequest DTO → Coverage entity ───────────────────
        //
        // Problem:  CoverageRequest has a flat 'policyId' (Long)
        //           Coverage entity needs a full 'policy' (Policy object)
        //           ModelMapper would try to map policyId → policy and fail
        //
        // Solution: Tell ModelMapper to skip the 'policy' field entirely.
        //           The service layer fetches the Policy from the repository
        //           and calls coverage.setPolicy(policy) manually after mapping.
        mapper.typeMap(CoverageRequest.class, Coverage.class)
                .addMappings(m -> m.skip(Coverage::setPolicy));

        return mapper;
    }
}
