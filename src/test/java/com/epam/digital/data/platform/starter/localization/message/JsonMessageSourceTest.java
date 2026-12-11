/*
 * Copyright 2026 EPAM Systems.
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

package com.epam.digital.data.platform.starter.localization.message;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.text.MessageFormat;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class JsonMessageSourceTest {

  @Test
  void shouldThrowExceptionWhenCodeIsNull() {
    var messageSource = new JsonMessageSource();
    messageSource.setBaseName("lang/messages");

    assertThrows(NullPointerException.class,
        () -> messageSource.resolveCode(null, Locale.of("en")));
  }

  @Test
  void shouldThrowExceptionWhenLocaleIsNull() {
    var messageSource = new JsonMessageSource();
    messageSource.setBaseName("lang/messages");

    assertThrows(NullPointerException.class,
        () -> messageSource.resolveCode("test.message.key", null));
  }

  @Test
  void shouldSetAndGetBaseName() {
    var messageSource = new JsonMessageSource();
    messageSource.setBaseName("lang/custom-messages");

    assertThat(messageSource.getBaseName()).isEqualTo("lang/custom-messages");
  }

  @Test
  void shouldResolveExistingCode() {
    var messageSource = new JsonMessageSource();
    messageSource.setBaseName("lang/messages");

    MessageFormat result = messageSource.resolveCode("test.message.key", Locale.of("en"));

    assertThat(result).isNotNull();
    assertThat(result.format(null)).isEqualTo("Test message value");
  }

  @Test
  void shouldReturnNullForNonExistingCode() {
    var messageSource = new JsonMessageSource();
    messageSource.setBaseName("lang/messages");

    MessageFormat result = messageSource.resolveCode("non.existing.code", Locale.of("en"));

    assertThat(result).isNull();
  }

  @Test
  void shouldReturnNullWhenResourceFileNotFound() {
    var messageSource = new JsonMessageSource();
    messageSource.setBaseName("lang/non-existing-basename");

    MessageFormat result = messageSource.resolveCode("any.code", Locale.of("en"));

    assertThat(result).isNull();
  }
}