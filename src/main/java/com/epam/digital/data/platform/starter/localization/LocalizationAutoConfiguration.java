/*
 * Copyright 2023 EPAM Systems.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.epam.digital.data.platform.starter.localization;

import com.epam.digital.data.platform.starter.localization.message.JsonMessageSource;
import java.util.Locale;

import lombok.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

/**
 * The class represents implementation of {@link WebMvcConfigurer} that is used for registering
 * custom {@link LocaleChangeInterceptor} bean. Also, the class contains a list of beans for web
 * configuration. Each method that produces a bean - must be annotated with @Bean annotation to be
 * managed by the Spring container. The method should create, set up and return an instance of a
 * bean.
 */
@Configuration
@ComponentScan
@AutoConfigureBefore(WebMvcAutoConfiguration.class)
public class LocalizationAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean(PropertySourcesPlaceholderConfigurer.class)
  public PropertySourcesPlaceholderConfigurer placeholderConfigurer() {
    return new PropertySourcesPlaceholderConfigurer();
  }

  @Bean
  public LocaleResolver localeResolver(@Value("${locale.language:uk}") String locale) {
    SessionLocaleResolver localeResolver = new SessionLocaleResolver();
    localeResolver.setDefaultLocale(Locale.of(locale));
    return localeResolver;
  }

  @Bean
  public JsonMessageSource messageSource(
      @Value("${locale.resource-basename:lang/messages}") String resourceBasename) {
    JsonMessageSource rs = new JsonMessageSource();
    rs.setUseCodeAsDefaultMessage(true);
    rs.setBaseName(resourceBasename);
    return rs;
  }

  @Bean
  public WebMvcConfigurer webMvcConfigurerInterceptors() {
    return new WebMvcConfigurer() {
      @Override
      public void addInterceptors(@NonNull InterceptorRegistry registry) {
        var lci = new LocaleChangeInterceptor();
        lci.setParamName("lang");
        registry.addInterceptor(lci);
      }
    };
  }
}
