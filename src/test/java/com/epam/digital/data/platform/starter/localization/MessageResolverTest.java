/*
 * Copyright 2021 EPAM Systems.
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.epam.digital.data.platform.starter.localization.enums.TestEnum;
import com.epam.digital.data.platform.starter.localization.message.MessageResolver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

@ExtendWith(SpringExtension.class)
@Import(LocalizationAutoConfiguration.class)
public class MessageResolverTest {

  @Autowired
  private MessageResolver messageResolver;

  @Autowired
  private WebMvcConfigurer webMvcConfigurer;

  @Test
  void testMessageResolver() {
    var result = messageResolver.getMessage(TestEnum.TEST_ENUM);

    assertThat(result).isEqualTo("Test message value");
  }

  @Test
  void testMessageResolverWithParams() {
    var param = "param1";

    var result = messageResolver.getMessage(TestEnum.TEST_ENUM_WITH_PARAM, param);

    assertThat(result).isEqualTo("Test message value with param param1");
  }

  @Test
  public void testAddInterceptorsThrowsExceptionWhenRegistryIsNull() {
    assertThrows(NullPointerException.class,
        () -> webMvcConfigurer.addInterceptors(null));
  }

  @Test
  void testAddInterceptorsRegistersLocaleChangeInterceptorWithLangParam() {
    var registry = mock(InterceptorRegistry.class);

    webMvcConfigurer.addInterceptors(registry);

    var captor = ArgumentCaptor.forClass(LocaleChangeInterceptor.class);
    verify(registry).addInterceptor(captor.capture());

    assertThat(captor.getValue().getParamName()).isEqualTo("lang");
  }
}
