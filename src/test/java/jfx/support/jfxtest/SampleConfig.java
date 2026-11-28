package jfx.support.jfxtest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SampleConfig {

  @Bean
  public SampleView testView() {
    return new SampleView();
  }

  @Bean
  public SampleIncorrectView erroredView() {
    return new SampleIncorrectView();
  }
}