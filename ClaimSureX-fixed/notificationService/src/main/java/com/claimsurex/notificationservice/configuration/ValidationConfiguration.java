package com.claimsurex.notificationservice.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Validation configuration for the Notification Service.
 *
 * <p>Wires the {@code error.properties} file as the message source
 * for all Bean Validation constraint messages.</p>
 */
@Configuration
@PropertySource({"classpath:error.properties"})
public class ValidationConfiguration implements WebMvcConfigurer {

    /**
     * Registers the custom validator factory that uses our message source.
     * Overrides Spring Boot's default validator so only one is registered.
     *
     * @return configured {@link LocalValidatorFactoryBean}
     */
    @Bean
    public LocalValidatorFactoryBean getLocalValidatorFactoryBean() {
        LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
        localValidatorFactoryBean.setValidationMessageSource(getMessageSource());
        return localValidatorFactoryBean;
    }

    /**
     * Registers the message source that reads from {@code error.properties}.
     *
     * @return configured {@link ReloadableResourceBundleMessageSource}
     */
    @Bean
    public ReloadableResourceBundleMessageSource getMessageSource() {
        ReloadableResourceBundleMessageSource messageSource =
                new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames(new String[]{"classpath:error"});
        messageSource.setUseCodeAsDefaultMessage(true);
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }

    /**
     * Tells Spring MVC to use our custom validator instead of the default one.
     * This is the key override that ensures error.properties messages are used.
     */
    @Override
    public org.springframework.validation.Validator getValidator() {
        return getLocalValidatorFactoryBean();
    }
}